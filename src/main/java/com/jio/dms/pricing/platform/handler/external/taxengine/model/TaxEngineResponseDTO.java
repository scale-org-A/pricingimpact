package com.jio.dms.pricing.platform.handler.external.taxengine.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TaxEngineResponseDTO {
  private Boolean success;
  private String message;
  private int statusCode;
  private List<TaxEngineHsnResponse> result;
}
