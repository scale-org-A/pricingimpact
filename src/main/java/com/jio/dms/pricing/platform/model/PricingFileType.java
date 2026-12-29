package com.jio.dms.pricing.platform.model;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class PricingFileType {

  private String id;
  private String value;
  private String fileUploadId;
}
