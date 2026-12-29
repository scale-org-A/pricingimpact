package com.jio.dms.pricing.platform.ingestor;

import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.ingestor.dto.ProcessPriceDTO;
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
public class RulesMetaProducer implements Producer<String, ProcessPriceDTO> {

  private static final Logger logger = LoggerFactory.getLogger(RulesMetaProducer.class.getName());
  @Autowired
  @Qualifier("rulesMetaFactoryTemplate")
  private KafkaTemplate<String, ProcessPriceDTO> kafkaTemplate;
  @Value(value = "${pricing.rules_meta_topic}")
  private String topic;

  @Override
  public void sendMessage(ProcessPriceDTO data, String coRelationId) {
    logger.atInfo()
      .addKeyValue("topic", topic)
      .addKeyValue("payload", data)
      .log("Sending message to push to rules meta");
    Message<ProcessPriceDTO> message =
      MessageBuilder.withPayload(data)
        .setHeader(KafkaHeaders.TOPIC, topic)
        .setHeader(KafkaHeaders.CORRELATION_ID, coRelationId)
        .build();
    ProducerRecord<String, ProcessPriceDTO> record = new ProducerRecord<String, ProcessPriceDTO>(topic, message.getPayload().getJioCode(), message.getPayload());
    record.headers().add(KafkaHeaders.CORRELATION_ID, coRelationId.getBytes());

    String requestIDfromMDC = MDC.get(CommonConstant.REQUEST_ID);
    
    String requestID = CommonUtil.isNullOrBlank(requestIDfromMDC) ? UUID.randomUUID().toString() : requestIDfromMDC;

    record.headers().add(CommonConstant.REQUEST_ID, requestID.getBytes());

    kafkaTemplate.send(record);
  }
}


