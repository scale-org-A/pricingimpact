package com.fynd.dms.common;

import com.jio.dms.pricing.platform.controller.MetadataController;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@ConfigurationProperties(prefix = "dms-apis-header-properties")
@Getter
@Setter
@Slf4j
public class DMSApisHeaderProperties {
  private Map<String, String> domainTenantNameMap;
  private Map<String, String> applicationIdTenantNameMap;

  private static final Logger logger = LoggerFactory.getLogger(DMSApisHeaderProperties.class.getName());


  public String getTenantNameFromDomain(String domain) {
    if (domainTenantNameMap == null || StringUtils.isBlank(domain)) {
      return null;
    }
    return domainTenantNameMap.get(domain);
  }

  public String getTenantNameFromApplicationId(String applicationId) {
    if (applicationIdTenantNameMap == null || StringUtils.isBlank(applicationId)) {
      return null;
    }
    return applicationIdTenantNameMap.get(applicationId);
  }
}
