package com.jio.dms.pricing.platform.enums;

public enum PricingType {
  LIST_PRICE("ListPrice"),
  MRP_PRICE("MRP"),
  PROMOTION_PRICE("PromotionPrice");

  private String priceType;

  PricingType(String priceType) {
    this.priceType = priceType;
  }

  public static String getPromotionType(PricingType priceType) {
    return priceType.priceType;
  }
}
