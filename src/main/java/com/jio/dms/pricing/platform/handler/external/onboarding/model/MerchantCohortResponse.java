package com.jio.dms.pricing.platform.handler.external.onboarding.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public class MerchantCohortResponse {
  private int statusCode;
  private String statusMessage;
  private CohortDetails data;
}
