package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.Products;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Set;

public interface CustomProductsRepository {

  List<Products> filterByCategoriesBrandStyle(String l1, String l2, String l3, String brand, String style);
  Page<Products> getProductsByStyleCodeBrandL1L2L3Pageable(String l1, String l2, String l3, String brand, String style, Pageable pageable);
  Set<Products> getJioCodesByStyleCodeBrandL1L2L3(String l1, String l2, String l3, String brand, String style);
}
