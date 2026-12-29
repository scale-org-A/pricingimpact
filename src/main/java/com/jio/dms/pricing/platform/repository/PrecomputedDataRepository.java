package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.repository.model.PrecomputedData;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data MongoDB repository for the PromotionRules entity.
 */
@Repository
public interface PrecomputedDataRepository extends MongoRepository<PrecomputedData, String> {

  List<PrecomputedData> findByJioCodeIn(List<String> jioCodes);

  Optional<PrecomputedData> findFirstByJioCodeAndTenant(String jio, Tenant tenant);

  Optional<PrecomputedData> findFirstByJioCode(String jio);

  List<PrecomputedData> findByJioCode(String jio);
}
