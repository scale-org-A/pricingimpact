package com.jio.dms.pricing.platform.ingestor;

import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.repository.model.PrecomputedData;
import com.jio.dms.pricing.platform.util.CommonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
public class AjioDistPriceUpdateProducer implements Producer<String, PrecomputedData> {

  private static final Logger logger = LoggerFactory.getLogger(AjioDistPriceUpdateProducer.class.getName());


  @Autowired
  @Qualifier("ajioDistPriceUpdateFactoryTemplate")
  private KafkaTemplate<String, PrecomputedData> kafkaTemplate;
  @Value(value = "${pricing.ajio_dist_price_update_topic}")
  private String topic;

  @Override
  public void sendMessage(PrecomputedData data, String coRelationId) {
    logger.atInfo()
      .addKeyValue("topic", topic)
      .addKeyValue("data", data)
      .log("Sending message to push to ajio dist for jiocode ", data.getJioCode());
    Message<PrecomputedData> message =
      MessageBuilder.withPayload(data)
        .setHeader(KafkaHeaders.TOPIC, topic)
        .setHeader(KafkaHeaders.CORRELATION_ID, coRelationId)
        .build();

    ProducerRecord<String, PrecomputedData> record = new ProducerRecord<String, PrecomputedData>(topic, message.getPayload().getJioCode(), message.getPayload());
    record.headers().add(KafkaHeaders.CORRELATION_ID, coRelationId.getBytes());

    String requestIDfromMDC = MDC.get(CommonConstant.REQUEST_ID);

    String requestID = CommonUtil.isNullOrBlank(requestIDfromMDC) ? UUID.randomUUID().toString() : requestIDfromMDC;

    record.headers().add(CommonConstant.REQUEST_ID, requestID.getBytes());
    kafkaTemplate.send(record);
  }
}
