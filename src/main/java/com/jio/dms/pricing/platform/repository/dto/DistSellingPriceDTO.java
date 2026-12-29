package com.jio.dms.pricing.platform.repository.dto;

import com.jio.dms.pricing.platform.enums.PriceStatus;
import com.jio.dms.pricing.platform.enums.ServiceabilityLevel;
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
public class DistSellingPriceDTO implements Cloneable, Serializable {
  public String jioCode;
  public Set<String> state;
  public Set<String> pincode;
  public Set<String> region;
  public String merchantCohort;
  public Long ruleUploadedAt;
  public String userGroup;
  private ServiceabilityLevel servLevel;
  private Set<String> appliedRules;
  private PriceStatus status;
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
  private Double priceWoGst;
  private Double rlpWoGst;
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

  private String packJioCode;
  private String brand;


  @Override
  public DistSellingPriceDTO clone() {
    try {
      return (DistSellingPriceDTO) super.clone();
    } catch (CloneNotSupportedException e) {
      throw new AssertionError();
    }
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    DistSellingPriceDTO that = (DistSellingPriceDTO) o;
    return Objects.equals(jioCode, that.jioCode)
      && Objects.equals(state, that.state) && Objects.equals(pincode, that.pincode) && Objects.equals(ruleUploadedAt, that.ruleUploadedAt)
      && Objects.equals(userGroup, that.userGroup)
      && taxType == that.taxType && Objects.equals(tax, that.tax) && Objects.equals(appliedRules, that.appliedRules)
      && status == that.status && Objects.equals(mrp, that.mrp) && Objects.equals(packJioCode, that.packJioCode);
  }

  @Override
  public int hashCode() {
    return Objects.hash(jioCode, state, pincode, ruleUploadedAt, userGroup,
      taxType, tax, appliedRules, status, mrp, packJioCode);
  }

}
