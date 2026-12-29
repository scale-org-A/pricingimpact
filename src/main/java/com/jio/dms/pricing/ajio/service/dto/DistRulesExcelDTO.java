package com.jio.dms.pricing.ajio.service.dto;

import com.poiji.annotation.ExcelCellName;
import com.poiji.annotation.ExcelSheet;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ExcelSheet("Rules")
public class DistRulesExcelDTO {
  @ExcelCellName("Merchant Type")
  private String merchantType;

  @ExcelCellName("Serviceability Level")
  private String serviceabilityLevel;

  @ExcelCellName("Serviceability Value")
  private String serviceabilityValue;

  @ExcelCellName("L1(Family)")
  private String l1;

  @ExcelCellName("L2(Class)")
  private String l2;

  @ExcelCellName("L3(Brick)")
  private String l3;

  @ExcelCellName("Brand ID")
  private String brand;

  @ExcelCellName("Style ID")
  private String style;

  @ExcelCellName("Article ID")
  private String articleId;

  @ExcelCellName("Retailer Margin %")
  private String retailerMargin;

  @ExcelCellName("Absolute Price")
  private String absolutePrice;

  @ExcelCellName("Additional Scheme %")
  private String additionalScheme;

  @ExcelCellName("Distributor Margin %")
  private String distributorMargin;

  @ExcelCellName("startdate")
  private String startDate;

  @ExcelCellName("enddate")
  private String endDate;
}
