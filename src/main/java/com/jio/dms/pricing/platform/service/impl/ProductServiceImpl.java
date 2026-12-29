package com.jio.dms.pricing.platform.service.impl;

import com.jio.dms.pricing.ajio.constant.CommonConstant;
import com.jio.dms.pricing.platform.enums.ProductType;
import com.jio.dms.pricing.platform.repository.ProductPriceRepository;
import com.jio.dms.pricing.platform.repository.ProductsRepository;
import com.jio.dms.pricing.platform.repository.model.ProductPrice;
import com.jio.dms.pricing.platform.repository.model.Products;
import com.jio.dms.pricing.platform.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductServiceImpl implements ProductService {
  @Autowired
  private ProductPriceRepository productPriceRepository;
  @Autowired
  private ProductsRepository productsRepository;

  @Override
  public boolean isRRLEntity(String jioCode) {
    ProductPrice productPrice = productPriceRepository.findByJioCode(jioCode).orElse(null);
    if (productPrice == null) {
      return false;
    } else {
      return productPrice.isRrlEntity();
    }
  }

  @Override
  public boolean isVirtual(String jiocode) {
    Optional<Products> products = productsRepository.findByJioCodeAndTenant_TenantName(jiocode, com.jio.dms.pricing.platform.constant.CommonConstant.AJIO_DIST);
    if (products.isPresent()) {
      return (CommonConstant.VIRTUAL).equals(products.get().getPackCategory());
    }

    return false;
  }

  @Override
  public boolean isPack(String jiocode, String tenant) {
    Optional<Products> product = productsRepository.findByJioCodeAndTenant_TenantName(jiocode, tenant);
    Optional<ProductPrice> productPrice = productPriceRepository.findByJioCode(jiocode);

    if(product.isEmpty() || productPrice.isEmpty()) {
      return false;
    }

    return ProductType.PACK == productPrice.get().getProductType();
  }

  @Override
  public boolean isVirtualByPackJioCode(String packJioCode) {
    List<Products> products = productsRepository.findByPackJioCode(packJioCode);
    if (!products.isEmpty()) {
      return (CommonConstant.VIRTUAL).equals(products.get(0).getPackCategory());
    }

    return false;
  }

  @Override
  public boolean isPackByPackJioCode(String packJioCode) {
    List<Products> product = productsRepository.findByPackJioCode(packJioCode);
    Optional<ProductPrice> productPrice = productPriceRepository.findByJioCode(packJioCode);

    if(product.isEmpty() || productPrice.isEmpty()) {
      return false;
    }

    return ProductType.PACK == productPrice.get().getProductType();
  }

}
