package com.jio.dms.pricing.platform.handler.external.taxengine.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TaxEngineHsnResponse{
  private String responseCode;
  private String responseMessage;
  private String hsnCode;
  private String articleId;
  private Double sgstPercentage;
  private Double cgstPercentage;
  private Double igstPercentage;
  private Double cessPercentage;
  private Double cessFlat;
  private String orderLineNumber;
  private String reportingHSNCode;
}
