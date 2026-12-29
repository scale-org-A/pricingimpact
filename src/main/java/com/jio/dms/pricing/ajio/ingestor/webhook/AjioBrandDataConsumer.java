package com.jio.dms.pricing.ajio.ingestor.webhook;

import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.enums.PriceStatus;
import com.jio.dms.pricing.platform.repository.BrandMappingMongoRepository;
import com.jio.dms.pricing.platform.repository.model.BrandMapping;
import com.jio.dms.pricing.platform.webhook.brandcreate.model.Brand;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AjioBrandDataConsumer {
  private final BrandMappingMongoRepository brandMappingMongoRepository;

  private static final Logger logger = LoggerFactory.getLogger(AjioBrandDataConsumer.class.getName());


  public void process(Brand brand, String ignoredEventName) {
    Optional<BrandMapping> brandMapping = brandMappingMongoRepository.findByBrandUID(String.valueOf(brand.getUid()));

    brandMapping = brandMapping.map(mapping -> BrandMapping.builder()
            .brandName(brand.getName())
            .id(mapping.getId())
            .brandUID(String.valueOf(brand.getUid()))
            .tenantName(mapping.getTenantName())
            .status(PriceStatus.ACTIVE)
            .slug(mapping.getSlug())
            .createdAt(mapping.getCreatedAt())
            .build()).or(() -> Optional.ofNullable(BrandMapping.builder()
            .brandName(brand.getName())
            .brandUID(String.valueOf(brand.getUid()))
            .tenantName(CommonConstant.AJIO_B2B)
            .status(PriceStatus.ACTIVE)
            .createdAt(System.currentTimeMillis())
            .build()));

    brandMappingMongoRepository.save(brandMapping.get());
  }
}
