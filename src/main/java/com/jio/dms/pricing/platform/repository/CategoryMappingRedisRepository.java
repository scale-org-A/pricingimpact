package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.CategoryMappingRedis;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Component;

@Component
public interface CategoryMappingRedisRepository extends CrudRepository<CategoryMappingRedis,String> {
	CategoryMappingRedis findByL3CategorySlug(String l3Category);

	CategoryMappingRedis findByL2CategorySlug(String l2);

	CategoryMappingRedis findByL1CategorySlug(String l1);
	CategoryMappingRedis findByDepartmentAndL1CategorySlugAndL2CategorySlugAndL3CategorySlug(String dept, String l1, String l2, String l3);

	CategoryMappingRedis findByL3CategorySlugAndDepartment(String l3Slug, String department);
}
