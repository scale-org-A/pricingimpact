package com.jio.dms.pricing.platform.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.jio.dms.pricing.platform.enums.ValueType;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
@Getter
@Setter
public class PriceInfoDTO {

  private String jiocode;
  private Double wsp;
  private Double revisedWsp;
  private Double sellingPrice;
  private ValueType markUpMarkDownType;
  private Double markUpMarkDown;
  private ValueType tradeDiscountType;
  private Double tradeDiscount;
  private ValueType cashDiscountType;
  private Double cashDiscount;
  private ValueType taxType;
  private Double tax;
  private Double mrp;
  private String packJioCode;
}
