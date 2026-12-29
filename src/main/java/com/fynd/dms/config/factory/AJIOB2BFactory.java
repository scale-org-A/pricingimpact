package com.fynd.dms.config.factory;

import com.fynd.dms.config.FyndClient;
import com.fynd.extension.service.ExtensionService;
import com.sdk.application.ApplicationClient;
import com.sdk.platform.PlatformClient;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class AJIOB2BFactory implements FactoryInterface {

  private static final Logger logger = LoggerFactory.getLogger(AJIOB2BFactory.class.getName());
  @Autowired
  ExtensionService extensionService;
  @Value("${ext.ajio_application_id}")
  private String applicationId;
  @Value("${ext.ajio_company_id}")
  private String companyId;
  //    @Value("${ext.ajio_application_token}")
  private final String applicationToken = "";

  @Override
  public ApplicationClient getApplicationClient() {
    try {
      return extensionService.getApplicationClient(applicationId, applicationToken);
    } catch (Exception e) {
      logger.atError().log("Error while getting application client", e);
      throw new ResponseStatusException(
        HttpStatus.INTERNAL_SERVER_ERROR, "Application Client Error");
    }
  }

  public FyndClient getFyndClient() {
    try {
      PlatformClient platformClient = extensionService.getPlatformClient(companyId);
      PlatformClient.ApplicationClient applicationClient =
        platformClient.application(applicationId);
      return new FyndClient(platformClient, applicationClient);
    } catch (Exception err) {
      logger.atError()
        .log("Error while getting fynd client", err);
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "PlatformClient Error");
    }
  }

  public Map<String, String> getFyndCredentials() {
    try {
      Map<String, String> credMap = new HashMap<>();
      credMap.put("applicationId", applicationId);
      credMap.put("applicationToken", applicationToken);
      credMap.put("companyId", companyId);
      return credMap;
    } catch (Exception err) {
      logger.atError()
        .log("in getFyndCredentials, Error while getting Fynd cred", err);
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "PlatformClient Error");
    }
  }
}
