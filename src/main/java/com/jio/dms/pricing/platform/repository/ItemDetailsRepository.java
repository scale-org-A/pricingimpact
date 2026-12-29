package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.ItemDetails;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ItemDetailsRepository extends MongoRepository<ItemDetails, String> {

  Optional<ItemDetails> findByItemCode(String itemCode);

  Optional<ItemDetails> findFirstByItemCode(String itemCode);
  List<ItemDetails> findByBrandId(String brandId);
}
