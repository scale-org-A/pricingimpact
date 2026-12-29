package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.PromotionalTradeDiscount;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PromotionalTradeDiscountRepository
    extends MongoRepository<PromotionalTradeDiscount, String> {
  Optional<PromotionalTradeDiscount> findByJioCode(String jioocode);
}
