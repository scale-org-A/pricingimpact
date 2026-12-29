package com.jio.dms.pricing.ajio.service.dto;

import java.util.List;
import java.util.Map;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class ExcelErrors {
  public List<String> errorMessage;
  private boolean error;
  private List<Map<String, String>> totalRows;
}
