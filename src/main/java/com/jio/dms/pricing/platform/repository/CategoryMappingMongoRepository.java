package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.CategoryMapping;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryMappingMongoRepository extends MongoRepository<CategoryMapping, String> {

  List<CategoryMapping> findByL3CategorySlug(String l3Category);

  List<CategoryMapping> findByL2CategorySlug(String l2);

  List<CategoryMapping> findByL1CategorySlug(String l1);
  Optional<CategoryMapping> findByDepartmentAndL1CategorySlugAndL2CategorySlugAndL3CategorySlug(String dept, String l1, String l2, String l3);

  Optional<CategoryMapping> findByL3CategorySlugAndDepartment(String l3Slug, String department);
}
