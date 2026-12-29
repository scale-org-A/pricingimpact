package com.jio.dms.pricing.platform.ingestor;

import com.jio.dms.pricing.platform.ingestor.dto.HybrisAckDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class HybrisAckProducer implements Producer<String, HybrisAckDTO>{

	private static final Logger logger = LoggerFactory.getLogger(HybrisAckProducer.class.getName());

	@Autowired
	@Qualifier("hybrisPriceAckFactoryTemplate")
	private KafkaTemplate<String, HybrisAckDTO> kafkaTemplate;
	@Value(value = "${pricing.hybris_price_ack_topic}")
	private String topic;
	@Override
	public void sendMessage(HybrisAckDTO data, String coRelationId) {
		logger.atInfo()
				.addKeyValue("topic", topic)
				.addKeyValue("data", data)
				.log("Sending message to kafka for sending hybris ack");
		Message<HybrisAckDTO> message =
			MessageBuilder.withPayload(data)
				.setHeader(KafkaHeaders.TOPIC, topic)
				.build();
		ProducerRecord<String, HybrisAckDTO > record = new ProducerRecord<>(topic,data.getBody().getJioCode(), message.getPayload());
		record.headers().add(KafkaHeaders.CORRELATION_ID, coRelationId.getBytes());
		kafkaTemplate.send(record);
	}
}
