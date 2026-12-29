package com.jio.dms.pricing.platform.service.impl;

import com.jio.dms.pricing.platform.repository.CustomBrandMappingRepository;
import com.jio.dms.pricing.platform.repository.model.BrandMapping;
import com.jio.dms.pricing.platform.service.BrandService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BrandServiceImpl implements BrandService {
    private final CustomBrandMappingRepository brandMappingRepository;

    @Override
    public String getBrandUidFromName(String brandName) {
        String brandUid = null;
        Optional<BrandMapping> brand = brandMappingRepository.findByBrandName(brandName);
        if (brand.isPresent()) brandUid = brand.get().getBrandUID();
        return brandUid;
    }
}
