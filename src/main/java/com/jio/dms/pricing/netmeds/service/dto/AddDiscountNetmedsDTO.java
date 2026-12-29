package com.jio.dms.pricing.netmeds.service.dto;

import com.poiji.annotation.ExcelCellName;
import com.poiji.annotation.ExcelSheet;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ExcelSheet("Additional Discount")
public class AddDiscountNetmedsDTO {

  @ExcelCellName("User Type")
  private String userType;

  @ExcelCellName("Assignment")
  private String assignment;

  @ExcelCellName("Assignment Values")
  private String assignmentValues;

  @ExcelCellName("Item Code")
  private String itemCode;

  @ExcelCellName("Brand ID")
  private String brandId;

  @ExcelCellName("L1")
  private String l1;

  @ExcelCellName("L2")
  private String l2;

  @ExcelCellName("L3")
  private String l3;

  @ExcelCellName("Discount %age")
  private String discount;

  @ExcelCellName("Start Date")
  private String startDate;

  @ExcelCellName("Start Time")
  private String startTime;

  @ExcelCellName("End Date")
  private String endDate;

  @ExcelCellName("End Time")
  private String endTime;
}
