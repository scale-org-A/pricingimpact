package com.jio.dms.pricing.platform.ingestor;

import com.jio.dms.pricing.netmeds.consumer.KafkaConsumer;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.ingestor.dto.ProcessPriceDTO;
import com.jio.dms.pricing.platform.orchestrator.OrchestratorFactory;
import com.jio.dms.pricing.platform.repository.DLTRecordRepository;
import com.jio.dms.pricing.platform.repository.model.DLTRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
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
@RequiredArgsConstructor
public class ProcessImpactPriceConsumer implements KafkaConsumer<Message> {
  private static final Logger logger = LoggerFactory.getLogger(ProcessImpactPriceConsumer.class.getName());

  private final OrchestratorFactory orchestratorFactory;
  private final KafkaListenerEndpointRegistry registry;
  private final DLTRecordRepository dltRecordRepository;

  @Value(value = "${pricing.price_impact_processor_topic}")
  private String priceImpactProcessorTopic;

  @Override
  @RetryableTopic(
    attempts = "3",
    numPartitions = "${pricing.price_impact_processor_topic_partitions}",
    backoff = @Backoff(value = 3000L),
    kafkaTemplate = "processPriceImpactFactoryTemplate",
    include = {OperationFailedException.class}
  )
  @KafkaListener(
    id = Constants.PROCESS_IMPACT_PRICE_CONSUMER,
    topics = "${pricing.price_impact_processor_topic}",
    groupId = "${pricing.price_impact_processor_group}",
    containerFactory = "processPriceImpactContainerFactory"
  )

  public void consume(Message message) throws OperationFailedException {
    Object requestID = message.getHeaders().get(CommonConstant.REQUEST_ID);
    if (requestID == null) {
      MDC.put(CommonConstant.REQUEST_ID, UUID.randomUUID().toString());
    } else {
      MDC.put(CommonConstant.REQUEST_ID, requestID.toString());
    }
    logger.atInfo()
        .addKeyValue("payload", message)
        .log("Consuming data for processing price with message");
    ProcessPriceDTO data = (ProcessPriceDTO) message.getPayload();
    try {
      String tenant = data.getTenant();
      if (Tenant.AJIO_B2B.toString().equals(tenant)) {
        orchestratorFactory.getOrchestratorInstance("AjioRetailerProcessImpactPriceOrchestrator").mediate(data);
      } else if (Tenant.AJIO_DIST.toString().equals(tenant)) {
        orchestratorFactory.getOrchestratorInstance("AjioDistProcessImpactPriceOrchestrator").mediate(data);
      }

      logger.atInfo()
          .addKeyValue("payload", message)
          .log("Acknowledgement given: price computed for jiocode");
    } catch (Exception e) {
      e.printStackTrace();
      logger.atInfo()
          .addKeyValue("jiocode", data.getJioCode())
          .log("Error while consuming data to process price for jiocode", e);
      throw new OperationFailedException("Error while consuming data to process price for jiocode: " + data.getJioCode());
    }
  }

  public void run() {
    this.registry.getListenerContainer(Constants.PROCESS_IMPACT_PRICE_CONSUMER).start();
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
        .sourceTopic(priceImpactProcessorTopic)
        .build()
    );
  }
}
