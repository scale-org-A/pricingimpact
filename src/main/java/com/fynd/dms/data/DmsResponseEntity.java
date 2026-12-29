package com.fynd.dms.data;

import com.fynd.dms.constants.CommonConstants;
import com.fynd.dms.data.response.wrapper.ResponseWrapper;
import com.fynd.dms.enums.ErrorCode;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public class DmsResponseEntity extends ResponseEntity<ResponseWrapper> {
  public DmsResponseEntity(ResponseWrapper body, HttpStatus httpStatus) {
    super(body, httpStatus);
  }

  public static DmsResponseEntity buildSuccessResponse(Object object) {
    ResponseWrapper responseWrapper = new ResponseWrapper();
    responseWrapper.setData(object);
    responseWrapper.setTimestamp(new Date().getTime());
    responseWrapper.setVersion(CommonConstants.API_VERSION);
    responseWrapper.setStatus(ResponseWrapper.Status.SUCCESS);
    return new DmsResponseEntity(responseWrapper, HttpStatus.OK);
  }

  public static DmsResponseEntity buildPartiallyFailedResponse(Object object) {
    ResponseWrapper responseWrapper = new ResponseWrapper();
    responseWrapper.setData(object);
    responseWrapper.setTimestamp(new Date().getTime());
    responseWrapper.setVersion(CommonConstants.API_VERSION);
    responseWrapper.setStatus(ResponseWrapper.Status.PARTIALLY_FAILED);
    return new DmsResponseEntity(responseWrapper, HttpStatus.OK);
  }

  public static DmsResponseEntity buildFailedResponse(Object object) {
    ResponseWrapper responseWrapper = new ResponseWrapper();
    responseWrapper.setData(object);
    responseWrapper.setTimestamp(new Date().getTime());
    responseWrapper.setVersion(CommonConstants.API_VERSION);
    responseWrapper.setStatus(ResponseWrapper.Status.FAILED);
    return new DmsResponseEntity(responseWrapper, HttpStatus.OK);
  }

  public static DmsResponseEntity buildErrorResponse(String message, HttpStatus httpStatus) {
    Map<String, String> map = new LinkedHashMap<>();
    map.put(CommonConstants.ERROR_MESSAGE, message);

    ResponseWrapper responseWrapper = new ResponseWrapper();
    responseWrapper.setData(map);
    responseWrapper.setTimestamp(new Date().getTime());
    responseWrapper.setVersion(CommonConstants.API_VERSION);
    responseWrapper.setStatus(ResponseWrapper.Status.ERROR);
    return new DmsResponseEntity(responseWrapper, httpStatus);
  }

  public static DmsResponseEntity buildErrorResponse(
      String message, ErrorCode errorCode, HttpStatus httpStatus) {
    Map<String, String> map = new LinkedHashMap<>();
    map.put(CommonConstants.ERROR_MESSAGE, message);
    map.put(CommonConstants.ERROR_CODE, String.valueOf(errorCode.getCode()));
    ResponseWrapper responseWrapper = new ResponseWrapper();
    responseWrapper.setData(map);
    responseWrapper.setTimestamp(new Date().getTime());
    responseWrapper.setVersion(CommonConstants.API_VERSION);
    responseWrapper.setStatus(ResponseWrapper.Status.ERROR);
    return new DmsResponseEntity(responseWrapper, httpStatus);
  }
}
