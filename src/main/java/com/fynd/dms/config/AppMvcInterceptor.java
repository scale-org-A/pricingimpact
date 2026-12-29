package com.fynd.dms.config;

import com.fynd.dms.util.CommonUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Objects;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

//@Component
//@Slf4j
public class AppMvcInterceptor implements HandlerInterceptor {

  @Autowired CommonUtils commonUtils;

  private final String traceHeader = "X-Trace-Id";
  private final String userHeader = "username";

  public AppMvcInterceptor() {
    MDC.put("traceId", UUID.randomUUID().toString());
  }

  @Override
  public boolean preHandle(
      HttpServletRequest request, HttpServletResponse response, Object handler) {
    String prmId = null;
    String traceID = UUID.randomUUID().toString();
    if (Objects.nonNull(request.getHeader(traceHeader))
        && !request.getHeader(traceHeader).isEmpty()) {
      traceID = request.getHeader(traceHeader);
    }

    try {
      if (Objects.nonNull(request.getAttribute(userHeader))
          && request.getAttribute(userHeader).toString() != null) {
        prmId = request.getAttribute("username").toString();
      }
    } catch (Exception e) {
      // do nothing
    }
    request.setAttribute("start", System.currentTimeMillis());
    request.setAttribute(traceHeader, traceID);
//    log.debug("{} - calling {}", traceID + " " + prmId, request.getRequestURI());
    MDC.put("traceId", traceID);
    MDC.put("prmId", prmId);
    return true;
  }
}
