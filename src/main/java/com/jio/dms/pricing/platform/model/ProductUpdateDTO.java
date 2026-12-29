package com.jio.dms.pricing.platform.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class ProductUpdateDTO {
  private String brand;
  private String name;
  private String command;

  @JsonProperty("item_code")
  private String itemCode;

  private List<Integer> departments;

  @JsonProperty("_custom_json")
  private Object customJson;
  @JsonProperty("fnlmrp")
  private String fnlmrp;
}
