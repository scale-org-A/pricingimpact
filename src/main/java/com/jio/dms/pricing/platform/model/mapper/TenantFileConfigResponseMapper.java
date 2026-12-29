package com.jio.dms.pricing.platform.model.mapper;

import com.jio.dms.pricing.platform.model.TenantConfigResponseDTO;
import com.jio.dms.pricing.platform.model.PricingFileType;
import com.jio.dms.pricing.platform.repository.model.TenantFileConfigurations;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class TenantFileConfigResponseMapper {
  public TenantConfigResponseDTO mapTo(List<TenantFileConfigurations> data) {
    if(data == null || data.isEmpty())
      return null;

    List<PricingFileType> pricingFileTypes = data.stream()
      .map(config -> PricingFileType.builder()
        .id(config.getFileUploadType().toString())
        .value(config.getFileLabel())
        .fileUploadId(config.fileUploadID.toString())
        .build()
      )
      .collect(Collectors.toList());

    return TenantConfigResponseDTO.builder()
      .pricingFileType(pricingFileTypes)
      .build();
  }
}
