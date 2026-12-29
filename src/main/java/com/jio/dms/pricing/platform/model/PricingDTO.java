package com.jio.dms.pricing.platform.model;

import com.jio.dms.pricing.platform.ingestor.dto.BaseDTO;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
public class PricingDTO implements BaseDTO {
  private SearchDTO searchDTO;
  private String jioCode;
  private String variantPackJioCode;
  private Boolean isPorticoRule;
  private String sheetId;
  private String ruleId;
}
