package com.jio.dms.pricing.platform.webhook.productsize.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@RequiredArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Identifier {
  @JsonProperty("gtin_type")
  private String gtinType;
  @JsonProperty("gtin_value")
  private String gtinValue;
  private Boolean primary;
}