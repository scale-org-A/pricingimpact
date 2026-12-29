package com.jio.dms.pricing.platform.repository.dto;

import com.jio.dms.pricing.platform.enums.ValueType;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Builder
public class PriceForJioCodeDTO implements Cloneable, Serializable {
  public String jioCode;
  public String userGroup;
  public Set<SellingPriceDTO> sellingPrices;
  public List<DistSellingPriceDTO> distPrices;
  public String packJioCode;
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

  @Override
  public PriceForJioCodeDTO clone() {
    try {
      return (PriceForJioCodeDTO) super.clone();
    } catch (CloneNotSupportedException e) {
      throw new AssertionError();
    }
  }
}
