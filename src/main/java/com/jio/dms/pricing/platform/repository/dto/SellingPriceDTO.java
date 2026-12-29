package com.jio.dms.pricing.platform.repository.dto;

import com.jio.dms.pricing.platform.enums.PriceStatus;
import com.jio.dms.pricing.platform.enums.ValueType;
import lombok.*;

import java.io.Serializable;
import java.util.Objects;
import java.util.Set;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SellingPriceDTO implements Cloneable, Serializable {
  public String jioCode;
  public Set<String> state;

  public Set<String> pincode;
  public Long updatedTime;

  public String userGroup;
  public Set<String> region;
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
  private Set<String> appliedRules;
  private PriceStatus status;
  private Double mrp;
  private String packJioCode;

  @Override
  public SellingPriceDTO clone() {
    try {
      return (SellingPriceDTO) super.clone();
    } catch (CloneNotSupportedException e) {
      throw new AssertionError();
    }
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    SellingPriceDTO that = (SellingPriceDTO) o;
    return Objects.equals(jioCode, that.jioCode) && Objects.equals(state, that.state) && Objects.equals(pincode, that.pincode) && Objects.equals(updatedTime, that.updatedTime) && Objects.equals(userGroup, that.userGroup) && Objects.equals(wsp, that.wsp) && Objects.equals(revisedWsp, that.revisedWsp) && Objects.equals(sellingPrice, that.sellingPrice) && markUpMarkDownType == that.markUpMarkDownType && Objects.equals(markUpMarkDown, that.markUpMarkDown) && tradeDiscountType == that.tradeDiscountType && Objects.equals(tradeDiscount, that.tradeDiscount) && cashDiscountType == that.cashDiscountType && Objects.equals(cashDiscount, that.cashDiscount) && taxType == that.taxType && Objects.equals(tax, that.tax) && Objects.equals(appliedRules, that.appliedRules) && status == that.status && Objects.equals(mrp, that.mrp) && Objects.equals(packJioCode, that.packJioCode);
  }

  @Override
  public int hashCode() {
    return Objects.hash(jioCode, state, pincode, updatedTime, userGroup, wsp, revisedWsp, sellingPrice, markUpMarkDownType, markUpMarkDown, tradeDiscountType, tradeDiscount, cashDiscountType, cashDiscount, taxType, tax, appliedRules, status, mrp, packJioCode);
  }
}
