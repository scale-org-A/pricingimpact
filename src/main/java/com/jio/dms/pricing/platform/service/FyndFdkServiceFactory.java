package com.jio.dms.pricing.platform.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
@Component
public class FyndFdkServiceFactory {
	@Autowired
	private List<FyndFdkService> fyndFdkServices;

	private final Map<String, FyndFdkService> fyndFdkServicesMap = new HashMap<>();

	@PostConstruct
	public void initUploaderCache() {
		for (FyndFdkService service : fyndFdkServices) {
			fyndFdkServicesMap.put(service.getType(), service);
		}
	}

	public FyndFdkService getFdkServiceInstance(String type) {
		return Optional.ofNullable(fyndFdkServicesMap.get(type))
			.orElseThrow(() -> new NoSuchElementException("Unknown fynd fdk tenant type: " + type));
	}
}
