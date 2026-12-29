package com.jio.dms.pricing.platform.ingestor;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jio.dms.pricing.netmeds.consumer.KafkaConsumer;
import com.jio.dms.pricing.netmeds.service.processor.NetmedsAddDiscountProcessor;
import com.jio.dms.pricing.netmeds.service.processor.NetmedsBaseDiscountProcessor;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.ingestor.dto.ProcessPriceDTO;
import com.jio.dms.pricing.platform.model.PricingDTO;
import com.jio.dms.pricing.platform.orchestrator.OrchestratorFactory;
import com.jio.dms.pricing.platform.processor.Processor;
import com.jio.dms.pricing.platform.repository.DLTRecordRepository;
import com.jio.dms.pricing.platform.repository.PrecomputedDataRepository;
import com.jio.dms.pricing.platform.repository.model.DLTRecord;
import com.jio.dms.pricing.platform.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
@ConditionalOnProperty(value = "pricing.kafka.enable", havingValue = "true")
public class ProcessPriceConsumer implements KafkaConsumer<Message> {

  private static final Logger logger = LoggerFactory.getLogger(ProcessPriceConsumer.class.getName());
  @Autowired
  private PrecomputedDataRepository precomputedDataRepository;
  @Autowired
  private Processor<PricingDTO> ajioPriceCalculationProcessor;
  @Autowired
  private Processor<PricingDTO> ajioDistPriceCalculationProcessor;
  @Autowired
  private NetmedsAddDiscountProcessor netmedsAddDiscountProcessor;
  @Autowired
  private NetmedsBaseDiscountProcessor netmedsBaseDiscountProcessor;
  @Autowired
  private FyndProducer fyndProducer;
  @Autowired
  private RulesMetaProducer rulesMetaProducer;
  @Autowired
  private KafkaListenerEndpointRegistry registry;
  @Autowired
  private DLTRecordRepository dltRecordRepository;
  @Autowired
  private ProductService productService;
  @Autowired
  private OrchestratorFactory orchestratorFactory;

  @Value(value = "${pricing.price_processor_topic}")
  private String priceProcessorTopic;

  @Override
  @RetryableTopic(
    attempts = "3",
    numPartitions = "${pricing.price_processor_topic_partitions}",
    backoff = @Backoff(value = 3000L),
    kafkaTemplate = "processPriceFactoryTemplate",
    include = {OperationFailedException.class}
  )
  @KafkaListener(
    id = Constants.PROCESS_PRICE_CONSUMER,
    topics = "${pricing.price_processor_topic}",
    groupId = "${pricing.price_processor_group}",
    containerFactory = "processPriceContainerFactory"
  )
  public void consume(Message message) throws OperationFailedException, JsonProcessingException {
    logger.atInfo().log("Price processing listener started.");
    Object requestID = message.getHeaders().get(CommonConstant.REQUEST_ID);
    if (requestID == null) {
      MDC.put(CommonConstant.REQUEST_ID, UUID.randomUUID().toString());
    } else {
      MDC.put(CommonConstant.REQUEST_ID, requestID.toString());
    }
    String payloadStr = new ObjectMapper().writeValueAsString(message.getPayload());
    logger.atInfo().log("Consuming data for processing price with message: {}", payloadStr);
    ProcessPriceDTO data = (ProcessPriceDTO) message.getPayload();
    try {
      String tenant = data.getTenant();
      if (Tenant.AJIO_B2B.toString().equals(tenant)) {
        orchestratorFactory.getOrchestratorInstance("AjioRetailerProcessPriceOrchestrator").mediate(data);
      } else if (Tenant.AJIO_DIST.toString().equals(tenant)) {
        orchestratorFactory.getOrchestratorInstance("AjioDistProcessPriceOrchestrator").mediate(data);
      }

      logger.atInfo().log("Acknowledgement given: price computed for jiocode: {}", data.getJioCode());
      logger.atInfo().log("Sending message to fynd kafka: {}", payloadStr);
      fyndProducer.sendMessage(data, String.valueOf(System.currentTimeMillis()));
      rulesMetaProducer.sendMessage(data, String.valueOf(System.currentTimeMillis()));

    } catch (Exception e) {
      logger.atInfo().log("Error while consuming data to process price for jiocode: {}. Exception is: {}", data.getJioCode(), e.getMessage());
      throw new OperationFailedException("Error while consuming data to process price for jiocode: " + data.getJioCode());
    }
  }

  public void run() {
    this.registry.getListenerContainer(Constants.PROCESS_PRICE_CONSUMER).start();
  }

  @DltHandler
  public void dlt(Message message, @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
    logger.atInfo()
      .addKeyValue("topic", topic)
      .addKeyValue("payload", message)
      .log("Message handled by dlq topic");
    dltRecordRepository.save(
      DLTRecord.builder()
        .message(message.getPayload())
        .createdAt(System.currentTimeMillis())
        .redrove(false)
        .sourceTopic(priceProcessorTopic)
        .build()
    );
  }
}
