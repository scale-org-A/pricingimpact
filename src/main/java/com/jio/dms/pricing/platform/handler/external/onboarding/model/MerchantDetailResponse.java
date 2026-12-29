package com.jio.dms.pricing.platform.handler.external.onboarding.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public class MerchantDetailResponse {
  private int statusCode;
  private String statusMessage;
  private MerchantDetail data;
}
