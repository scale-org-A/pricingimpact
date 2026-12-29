package com.fynd.dms.enums;

public enum ErrorCode {
  INTERNAL_SERVER_ERROR(500, "We are experiencing some issues on our end"),
  BAD_REQUEST(400, "Bad Request"),
  FORBIDDEN(403, "Bad Request"),
  EXPECTATION_FAILED(417, "Expectation Failed"),
  DATA_NOT_FOUND(404, "Data Not Found"),
  UNAUTHORIZED(401, "Token Expired");

  private int code;
  private String message;

  ErrorCode(int code, String message) {
    this.code = code;
    this.message = message;
  }

  public int getCode() {
    return code;
  }

  public void setCode(int code) {
    this.code = code;
  }

  public String getMessage() {
    return message;
  }

  public void setMessage(String message) {
    this.message = message;
  }
}
