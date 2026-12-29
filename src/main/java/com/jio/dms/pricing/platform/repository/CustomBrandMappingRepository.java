package com.jio.dms.pricing.platform.repository;

import java.util.Optional;

public interface CustomBrandMappingRepository<T> extends CustomDataRepository<T>{

	Optional<T> findByBrandName(String brandName);
	Optional<T> findByBrandUID(String brandUID);
}