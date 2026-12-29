package com.jio.dms.pricing.platform.repository.dto;

import com.jio.dms.pricing.platform.enums.ValueType;
import lombok.*;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DistSellingPriceRespDTO implements Cloneable, Serializable {
  public String jioCode;
  private ValueType retailerMarginType;
  private Double retailerMargin;
  private Double retailerMarginValue;
  private ValueType addSchemeType;
  private Double addScheme;
  private ValueType finalDistMarginType;
  private Double finalDistMargin;
  private Double finalDistMarginValue;
  private ValueType taxType;
  private Double tax;
  private Double rlp;
  private Double landingPrice;
  private Double distMarginPrice;
  private Double mrp;
  private Double ptdWithScaledGST;
  private Double ptdWithCorrectGST;
  private Double retailerSchemeAmt;
  private Double absolutePrice;
  private Double strikeOutPrice;
  private Double gstScaledDownValue;
  private Double taxGstPercentage;
  private Double mrpWithoutGst;

  @Override
  public DistSellingPriceRespDTO clone() {
    try {
      return (DistSellingPriceRespDTO) super.clone();
    } catch (CloneNotSupportedException e) {
      throw new AssertionError();
    }
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    DistSellingPriceRespDTO that = (DistSellingPriceRespDTO) o;
    return Objects.equals(jioCode, that.jioCode)
      && taxType == that.taxType && Objects.equals(tax, that.tax) && Objects.equals(mrp, that.mrp);
  }

  @Override
  public int hashCode() {
    return Objects.hash(jioCode,
      taxType, tax, mrp);
  }

}
