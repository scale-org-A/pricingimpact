package com.jio.dms.pricing.ajio.repository;

import com.jio.dms.pricing.ajio.repository.model.PackVariant;

import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface PackVariantRepository extends MongoRepository<PackVariant, String> {
  Optional<PackVariant> findByPackJioCode(String packJioCode);

  @Query("{ 'variantJioCode': ?0 }")
  List<PackVariant> findByVariantJioCode(String variantJioCode);
}
