package com.jio.dms.pricing.ajio.model;

import java.util.List;
import java.util.Map;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class ErrorExcelFileDTO {

  private String fileName;
  private List<String> columns;
  private List<Map<String, String>> data;
}
