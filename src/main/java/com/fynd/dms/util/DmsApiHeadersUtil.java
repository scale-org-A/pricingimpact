package com.fynd.dms.util;

import com.fynd.dms.common.DMSApisHeaderProperties;
import com.fynd.dms.constants.CommonConstants;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Objects;

import static com.fynd.dms.constants.CommonConstants.API_HEADER_ORIGIN;
import static com.fynd.dms.constants.CommonConstants.API_HEADER_REFERER;

@Component
@Slf4j
public class DmsApiHeadersUtil {

  @Autowired private DMSApisHeaderProperties dmsApisHeaderProperties;

  private static final Logger logger = LoggerFactory.getLogger(DmsApiHeadersUtil.class.getName());


  public String getApplicationIdFromRequest(HttpServletRequest request) {
    return request.getHeader(CommonConstants.API_HEADER_APPLICATION_ID);
  }

  public String getDomainForRequest(HttpServletRequest request) {
    String origin = request.getHeader(API_HEADER_ORIGIN);
    String referer = request.getHeader(API_HEADER_REFERER);

    origin = extractHost(origin);
    referer = extractHost(referer);
    return origin != null ? origin : referer;
  }

  private String extractHost(String url) {
    if (StringUtils.isBlank(url)) {
      return null;
    }
    try {
      URI uri = new URI(url);
      return uri.getHost();
    } catch (URISyntaxException e) {
      logger.atInfo().log("Exception while getting Hostname from URL", e);
      return null;
    }
  }

  public String getTenantNameFromRequest(HttpServletRequest request) {
    String applicationId = getApplicationIdFromRequest(request);
    if (StringUtils.isNotBlank(applicationId)) {
      return dmsApisHeaderProperties.getTenantNameFromApplicationId(applicationId);
    }
    String domain = getDomainForRequest(request);
    if (StringUtils.isNotBlank(domain)) {
      return dmsApisHeaderProperties.getTenantNameFromDomain(domain);
    }
    return null;
  }

  public String getTenantIdFromRequest(HttpServletRequest request) {
    Object tenantId = request.getAttribute(CommonConstants.TENANT_ID);
    if (Objects.nonNull(tenantId)) {
      logger.atInfo()
          .addKeyValue("tenantId", tenantId)
          .addKeyValue("pathInfo", request.getPathInfo())
          .log();
      return tenantId.toString();
    }

    tenantId = request.getParameter(CommonConstants.API_HEADER_TENANT_ID);
    if (Objects.nonNull(tenantId)) {
      logger.atInfo()
          .addKeyValue("tenantId", tenantId)
          .addKeyValue("pathInfo", request.getPathInfo())
          .log();
      return tenantId.toString();
    }

    logger.atInfo()
      .addKeyValue("request", request)
      .log("couldn't find tenant id in request");
    return null;
  }
}
