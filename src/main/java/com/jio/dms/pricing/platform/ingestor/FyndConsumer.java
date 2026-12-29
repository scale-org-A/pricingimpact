package com.jio.dms.pricing.platform.ingestor;

import com.jio.dms.pricing.netmeds.consumer.KafkaConsumer;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.dispatcher.BaseDispatcher;
import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.ingestor.dto.ProcessPriceDTO;
import com.jio.dms.pricing.platform.model.SearchDTO;
import com.jio.dms.pricing.platform.orchestrator.OrchestratorFactory;
import com.jio.dms.pricing.platform.repository.DLTRecordRepository;
import com.jio.dms.pricing.platform.repository.model.DLTRecord;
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
public class FyndConsumer implements KafkaConsumer<Message> {

  private static final Logger logger = LoggerFactory.getLogger(FyndConsumer.class.getName());
  @Autowired
  private BaseDispatcher<SearchDTO, Boolean> ajioFyndSearchDispatcher;
  @Autowired
  private KafkaListenerEndpointRegistry registry;
  @Autowired
  private DLTRecordRepository dltRecordRepository;
  @Value(value = "${pricing.fynd_topic}")
  private String fyndTopic;
  @Autowired
  private OrchestratorFactory orchestratorFactory;

  @Override
  @KafkaListener(
    id = Constants.FYND_CONSUMER,
    topics = "${pricing.fynd_topic}",
    groupId = "${pricing.fynd_group}",
    containerFactory = "fyndContainerFactory"
  )
  @RetryableTopic(
    attempts = "3",
    numPartitions = "${pricing.fynd_topic_partitions}",
    backoff = @Backoff(value = 3000L),
    kafkaTemplate = "fyndProducerFactoryTemplate",
    include = {OperationFailedException.class}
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
      .log("Consuming fynd data with message");
    ProcessPriceDTO data = (ProcessPriceDTO) message.getPayload();

    boolean ack = true;
    if (Tenant.AJIO_B2B.toString().equals(data.getTenant())) {
      ack = (boolean) orchestratorFactory.getOrchestratorInstance("AjioRetailerFyndUpdateOrchestrator").mediate(data);
    } else if (Tenant.AJIO_DIST.toString().equals(data.getTenant())) {
      ack = (boolean) orchestratorFactory.getOrchestratorInstance("AjioDistFyndUpdateOrchestrator").mediate(data);
    }
    System.out.println("************************" + ack);
    if (!ack) {
      throw new OperationFailedException("Error while consuming data for fynd push for data: " + data);
    }
  }

  @DltHandler
  public void dlt(Message message, @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
    logger.atError()
      .addKeyValue("data", message)
      .addKeyValue("topic", topic)
      .log("Event from topic is dead lettered - event");
    dltRecordRepository.save(
      DLTRecord.builder()
        .message(message.getPayload())
        .createdAt(System.currentTimeMillis())
        .redrove(false)
        .sourceTopic(fyndTopic)
        .build()
    );
  }

  @Override
  public void run() {
    this.registry.getListenerContainer(Constants.FYND_CONSUMER).start();
  }
}
