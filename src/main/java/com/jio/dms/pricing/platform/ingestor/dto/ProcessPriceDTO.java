package com.jio.dms.pricing.platform.ingestor.dto;

import lombok.*;
import lombok.extern.jackson.Jacksonized;

@Getter
@Setter
@Builder
@Jacksonized
@Data
@ToString
public class ProcessPriceDTO implements BaseDTO {
  private String jioCode;
  private String tenant;
  private String coRelationId;
  // true in case of AJIO_DIST where we've to put the MRP in custom_json
  private boolean priceUpdate;
  private Boolean isPorticoRule;
  // present in case of impact computation
  private String sheetId;
  private String ruleId;
}
