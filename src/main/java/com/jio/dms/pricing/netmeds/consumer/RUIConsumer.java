package com.jio.dms.pricing.netmeds.consumer;

import com.jio.dms.pricing.netmeds.dto.RUIDataDTO;
import com.jio.dms.pricing.netmeds.processor.RUIPriceDataProcessor;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.util.CommonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

import java.util.logging.Level;
import java.util.logging.Logger;

//@Component
public class RUIConsumer implements KafkaConsumer<Message> {
	private static final Logger logger = Logger.getLogger(RUIConsumer.class.getName());
//	private KafkaTemplate<String, String> kafkaTemplate;
	@Autowired
	private RUIPriceDataProcessor priceDataProcessor;

	@Autowired
	private KafkaListenerEndpointRegistry registry;


//	@Autowired
//	RUIConsumer(KafkaTemplate<String, String> kafkaTemplate) {
//		this.kafkaTemplate = kafkaTemplate;
//	}


	@Override
//	@KafkaListener(
//		topics = "netmeds_rwos", groupId = "netmeds_inventory")
	public void consume(Message message) throws OperationFailedException {
		try {
			logger.log(Level.INFO, "Consuming eventhub data with message: " + message);
				RUIDataDTO data = CommonUtil.getObjectMapper().readValue((String) message.getPayload(), RUIDataDTO.class);
				priceDataProcessor.process(data);
				logger.log(Level.INFO, "Acknowledgement given: Data processed for NM pricing: "+ message);
		} catch (Exception e) {
			logger.log(Level.SEVERE, "Error while consuming and saving data from event hub for request: " + message);
			throw new OperationFailedException("Error while consuming and saving data from event hub");
		}
	}

	@Override
	public void run() {
		this.registry.getListenerContainer("RUIConsumer").start();
	}
}
