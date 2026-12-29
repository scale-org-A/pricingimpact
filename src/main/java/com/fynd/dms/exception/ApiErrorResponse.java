package com.fynd.dms.exception;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import org.springframework.http.HttpStatus;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiErrorResponse extends RuntimeException {

  private HttpStatus status;
  private String service;
  private String message;
}
