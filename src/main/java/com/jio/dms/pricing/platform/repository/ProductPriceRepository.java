package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.ProductPrice;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductPriceRepository extends MongoRepository<ProductPrice, String> {
  Optional<ProductPrice> findByJioCode(String jioCode);

  List<ProductPrice> findAllByJioCodeIn(List<String> jioCode);
}
