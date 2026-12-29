package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.AdditionalDiscount;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AddDiscountRepository extends MongoRepository<AdditionalDiscount, String> {


}
