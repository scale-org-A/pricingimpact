package com.jio.dms.pricing.netmeds.service.dto;

import com.poiji.annotation.ExcelCellName;
import com.poiji.annotation.ExcelSheet;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ExcelSheet("Base Discount")
public class BaseDiscountNetmedsDTO {

  @ExcelCellName("User Type")
  private String userType;

  @ExcelCellName("Assignment")
  private String assignment;

  @ExcelCellName("Assignment Values")
  private String assignmentValues;

  @ExcelCellName("DPCO")
  private String dpco;

  @ExcelCellName("Schedule H")
  private String scheduleH;

  @ExcelCellName("Schedule H1")
  private String scheduleH1;

  @ExcelCellName("Schedule NP")
  private String scheduleNP;

  @ExcelCellName("Schedule C")
  private String scheduleC;

  @ExcelCellName("Schedule C1")
  private String scheduleC1;

  @ExcelCellName("Schedule F")
  private String scheduleF;

  @ExcelCellName("Schedule M")
  private String scheduleM;

  @ExcelCellName("Schedule O")
  private String scheduleO;

  @ExcelCellName("Schedule X")
  private String scheduleX;

  @ExcelCellName("Schedule OTX:")
  private String scheduleOTX;

  @ExcelCellName("Start Date")
  private String startDate;

  @ExcelCellName("Start Time")
  private String startTime;

  @ExcelCellName("End Date")
  private String endDate;

  @ExcelCellName("End Time")
  private String endTime;
}
