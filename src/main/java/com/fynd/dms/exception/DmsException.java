package com.fynd.dms.exception;

import com.fynd.dms.enums.ErrorCode;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.http.HttpStatusCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class DmsException extends RuntimeException {
  private HttpStatusCode httpStatusCode;
  private ErrorCode errorCode;
  private String message;

  private String user;
  private String exception;

  public DmsException(String message, ErrorCode errorCode) {
    this.message = message;
    this.errorCode = errorCode;
  }

  public DmsException(String message) {
    this.message = message;
  }
}
