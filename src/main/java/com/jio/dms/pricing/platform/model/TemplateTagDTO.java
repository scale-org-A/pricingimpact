package com.jio.dms.pricing.platform.model;

import com.poiji.annotation.ExcelCellName;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TemplateTagDTO {

  @ExcelCellName("templateTag")
  private String templateTag;

  @ExcelCellName("l3CategorySlug")
  private String categorySlug;
}
