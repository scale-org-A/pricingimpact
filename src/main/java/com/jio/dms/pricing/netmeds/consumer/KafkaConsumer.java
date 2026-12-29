package com.jio.dms.pricing.netmeds.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.jio.dms.pricing.platform.exception.OperationFailedException;

public interface KafkaConsumer<T>  {
	void consume(T data) throws OperationFailedException, JsonProcessingException;
	void run();
}

