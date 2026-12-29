package com.jio.dms.pricing.platform.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CashDiscountDTO {
  private String tenant;
  private Double discount;
}
