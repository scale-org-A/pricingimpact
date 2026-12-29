package com.jio.dms.pricing.platform.handler.external.packExtension.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public class VariantDetailsRequest {
  private int statusCode;
  private String statusMessage;
}
