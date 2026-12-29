package com.jio.dms.pricing.platform.enums;

public enum FileProcessingStatus {
  ALL,
  UPLOADED,
  PROCESSING,
  COMPLETED,
  ERROR,
  IMPACT_PROCESSING,
  IMPACT_PROCESSING_COMPLETE, // throw error if any other status
  IMPACT_SHEET_APPLIED, // move to applied
  IMPACT_SHEET_EXPIRED,
}
