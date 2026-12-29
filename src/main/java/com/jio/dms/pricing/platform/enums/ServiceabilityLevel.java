package com.jio.dms.pricing.platform.enums;

public enum ServiceabilityLevel {
  NATIONAL("National"),
  STATE("State"),
  PINCODE("Pincode"),
  REGION("Region"),
  MERCHANTCOHORT("Merchant Cohort");

  public String serviceability;

  ServiceabilityLevel(String serviceability) {
    this.serviceability = serviceability;
  }
}
