package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.BrandMapping;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BrandMappingMongoRepository extends MongoRepository<BrandMapping, String> {
	Optional<BrandMapping> findByBrandUID(String brandUID);
	Optional<BrandMapping> findByBrandName(String brandName);
	@Query("{ 'brandName': { $regex: ?0, $options: 'i' } }")
	Optional<BrandMapping> findByBrandNameIgnoreCase(String brandName);
}
