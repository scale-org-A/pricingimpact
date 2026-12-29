package com.jio.dms.pricing.platform.model.file;

import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
public class FileDTO {

  private String fileName;
  private List<String> columns;
  private Map<String, Map<String, Object>> data;
}
