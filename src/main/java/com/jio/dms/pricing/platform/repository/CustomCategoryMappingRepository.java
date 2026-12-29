package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.CategoryMapping;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface CustomCategoryMappingRepository<T> extends CustomDataRepository<T>{
	Optional<T> findByL3CategorySlug(String l3Category);

	Optional<T> findByL2CategorySlug(String l2);

	Optional<T> findByL1CategorySlug(String l1);
	Optional<T> findByDepartmentAndL1CategorySlugAndL2CategorySlugAndL3CategorySlug(String dept, String l1, String l2, String l3);

	Optional<T> findByL3CategorySlugAndDepartment(String l3Slug, String department);
	void saveAll(Set<T> list);
}
