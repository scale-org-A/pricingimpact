package com.jio.dms.pricing.platform.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public class ResponseDTO {

  private int statusCode;
  private String requestId;
  private String message;

  private String statusMessage;
  private Object data;
}
