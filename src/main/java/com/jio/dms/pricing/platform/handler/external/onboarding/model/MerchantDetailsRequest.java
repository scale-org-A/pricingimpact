package com.jio.dms.pricing.platform.handler.external.onboarding.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class MerchantDetailsRequest {
  private int merchantId;
}
