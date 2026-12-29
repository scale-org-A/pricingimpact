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
public class DistSellingPriceProcessDTO implements Cloneable, Serializable {
  public String jioCode;
  public Set<String> state;
  public Set<String> pincode;
  public Set<String> region;
  public String merchantCohort;
  public Long updatedTime;
  public String userGroup;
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
  private Double retailerSchemeAmt;
  private Double landingPrice; //dlp
  private Double distMarginPrice;
  private Double mrp;
  private Double ptdWithScaledGST;
  private Double ptdWithCorrectGST;
  private Double taxGstPercentage;
  private Double gstScaledDownValue;
  private Double absolutePrice;
  private Double strikeOutPrice;
  private ServiceabilityLevel servLevel;

  private String l1;
  private String l2;
  private String l3;
  private String brand;
  private String style;
  private String articleId;

  private String packJioCode;

  @Override
  public DistSellingPriceProcessDTO clone() {
    try {
      return (DistSellingPriceProcessDTO) super.clone();
    } catch (CloneNotSupportedException e) {
      throw new AssertionError();
    }
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    DistSellingPriceProcessDTO that = (DistSellingPriceProcessDTO) o;
    return Objects.equals(jioCode, that.jioCode) && Objects.equals(merchantCohort, that.merchantCohort)
      && Objects.equals(state, that.state) && Objects.equals(pincode, that.pincode) && Objects.equals(updatedTime, that.updatedTime)
      && Objects.equals(userGroup, that.userGroup)
      && taxType == that.taxType && Objects.equals(tax, that.tax) && Objects.equals(appliedRules, that.appliedRules)
      && status == that.status && Objects.equals(mrp, that.mrp) && Objects.equals(packJioCode, that.packJioCode) &&
      Objects.equals(absolutePrice, that.absolutePrice);
  }

  @Override
  public int hashCode() {
    return Objects.hash(jioCode, merchantCohort, state, pincode, updatedTime, userGroup,
      taxType, tax, appliedRules, status, mrp, packJioCode, absolutePrice);
  }

}
