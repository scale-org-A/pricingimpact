package com.jio.dms.pricing.netmeds.service.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@Builder
public class ErrorExcelFileDTO {

  private String fileName;
  private List<String> adColumns;
  private List<String> bdColumns;
  private List<Map<String, String>> bdErrors;
  private List<Map<String, String>> adErrors;
}
