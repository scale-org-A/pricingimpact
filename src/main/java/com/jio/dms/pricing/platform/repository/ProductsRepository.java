package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.Products;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data MongoDB repository for the PromotionRules entity.
 */
@Repository
public interface ProductsRepository extends MongoRepository<Products, String> {

  Optional<Products> findByJioCode(String jc);

  //    List<Products> findByStyleCode(String style);

  @Query("{'l1': {$ne: null}}")
  List<Products> findAllByL1IsNotNull();

  @Query("{'l2': {$ne: null}}")
  List<Products> findAllByL2IsNotNull();

  @Query("{'l3': {$ne: null}}")
  List<Products> findAllByL3IsNotNull();

  List<Products> findByBrand(String brand);

  List<Products> findByL3(String l3);

  List<Products> findByL2(String l2);

  List<Products> findByL1(String l1);

  //  Optional<Products> findFirstByStyleCode(String style);

  @Query(value = "{ 'style_codes' : {$all : ?0 }}")
  List<Products> findAnyOfTheseStyles(String[] arrayValues);

  Optional<Products> findFirstByJioCode(String filter);

  Optional<Products> findFirstByItemUID(String itemUID);

  Optional<Products> findByPackJioCodeAndPackCategory(String packJioCode, String packCategory);

  List<Products> findByPackJioCode(String packJioCode);

  @Query("{$or: [{'pack_jio_code': ?0}, {'jio_code': ?0}]}")
  Optional<Products> findByPackJioCodeOrJioCode(String code);

  Optional<Products> findByJioCodeAndTenant_TenantName(String jioCode, String tenantName);
}
