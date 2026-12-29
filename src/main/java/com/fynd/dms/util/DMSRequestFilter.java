package com.fynd.dms.util;

import com.google.gson.Gson;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;

import static com.fynd.dms.constants.CommonConstants.API_HEADER_TENANT_ID;

@Service
@Slf4j
public class DMSRequestFilter extends OncePerRequestFilter {

  @Autowired Gson gson;

  private static final Logger logger = LoggerFactory.getLogger(DMSRequestFilter.class.getName());

  @Override
  protected void doFilterInternal(
      HttpServletRequest httpServletRequest, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    printHeaders(httpServletRequest);

    logger.atInfo()
      .addKeyValue("requestUri", httpServletRequest.getRequestURI())
      .log("filtering request with path");

    String applicationId = JsonUtil.getApplicationId(httpServletRequest);
    logger.atInfo()
        .addKeyValue("applicationId", applicationId)
        .addKeyValue("requestUri", httpServletRequest.getRequestURI())
        .log();

    DmsHttpServletRequest request = new DmsHttpServletRequest(httpServletRequest);
    if (StringUtils.isNotBlank(applicationId)) {
      request.addHeader(API_HEADER_TENANT_ID, applicationId);
    } else {
      logger.atError()
          .addKeyValue("requestUri", httpServletRequest.getRequestURI())
          .log("application id not found in request with path");
    }

    filterChain.doFilter(request, response); // New Request Object is passed
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    String path = request.getServletPath();
    return !path.startsWith("/otp");
  }

  void printHeaders(HttpServletRequest request) {
    Map<String, Serializable> headers =
        Collections.list(request.getHeaderNames()).stream()
            .collect(
                Collectors.toMap(
                    h -> h,
                    h -> {
                      ArrayList<String> headerValues = Collections.list(request.getHeaders(h));
                      return headerValues.size() == 1 ? headerValues.get(0) : headerValues;
                    }));

    logger.atInfo()
        .addKeyValue("headers", gson.toJson(headers));
  }
}
