package com.jio.dms.pricing.platform.handler.external.taxengine.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TaxBreakUpRequest {

  private String documentType;
  private String tenantName;
  private OrderLines orderLines;
}
