package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.CohortToSellingLocation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CohortToSellingLocationRepository extends MongoRepository<CohortToSellingLocation,Long> {
}
