package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.PrecomputedItemPrices;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PrecomputedItemPricesRepository extends MongoRepository<PrecomputedItemPrices, String> {

    Optional<PrecomputedItemPrices> findFirstByItemCode(String itemCode);
}
