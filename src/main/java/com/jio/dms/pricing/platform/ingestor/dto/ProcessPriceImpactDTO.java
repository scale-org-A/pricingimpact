package com.jio.dms.pricing.platform.ingestor.dto;

import lombok.Builder;
import lombok.Data;
import lombok.ToString;
import lombok.extern.jackson.Jacksonized;


@Builder
@Data
@ToString
@Jacksonized
public class ProcessPriceImpactDTO implements BaseDTO {
  private String jioCode;
  private String tenant;
  private String sheetId;
}
