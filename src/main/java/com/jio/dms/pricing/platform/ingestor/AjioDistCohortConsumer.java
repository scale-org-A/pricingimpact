package com.jio.dms.pricing.platform.ingestor;

import com.jio.dms.pricing.netmeds.consumer.KafkaConsumer;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.ingestor.dto.CohortToSellerLocDTO;
import com.jio.dms.pricing.platform.repository.DLTRecordRepository;
import com.jio.dms.pricing.platform.repository.model.DLTRecord;
import com.jio.dms.pricing.platform.service.CohortToSellingLocationService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.UUID;


@Component
@Slf4j
@ConditionalOnProperty(value = "pricing.kafka.enable", havingValue = "true")
public class AjioDistCohortConsumer implements KafkaConsumer<Message> {

  private static final Logger logger = LoggerFactory.getLogger(AjioDistCohortConsumer.class.getName());
  private KafkaListenerEndpointRegistry registry;
  @Autowired private DLTRecordRepository dltRecordRepository;
  @Autowired
  private CohortToSellingLocationService service;
  @Value(value = "${pricing.ajio_dist_cohort_topic}")
  private String ajioDistCohortTopic;

  @Override
  @KafkaListener(
    id = Constants.AJIO_DIST_COHORT_CONSUMER,
    topics = "${pricing.ajio_dist_cohort_topic}",
    groupId = "${pricing.ajio_dist_cohort_group}",
    containerFactory = "ajioDistCohortContainerFactory"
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
      .log("Consuming ajio dist cohort data with message");
    CohortToSellerLocDTO data = (CohortToSellerLocDTO) message.getPayload();
    try {
      service.save(data);
      logger.atInfo()
        .addKeyValue("data", data)
        .log("Acknowledgement given: ajio dist cohort data");
    } catch (Exception e) {
      logger.atError()
        .addKeyValue("data", data)
        .log("Error while consuming data from ajio dist cohort data", e);
      throw new OperationFailedException("Error while consuming data from ajio dist cohort for data: " + data);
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
        .sourceTopic(ajioDistCohortTopic)
        .build()
    );
  }

  @Override
  public void run() {
    this.registry.getListenerContainer(Constants.AJIO_DIST_COHORT_CONSUMER).start();
  }
}
