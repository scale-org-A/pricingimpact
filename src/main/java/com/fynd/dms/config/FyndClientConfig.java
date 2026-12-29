package com.fynd.dms.config;

import com.fynd.dms.config.factory.FactoryInterface;
import com.fynd.dms.config.factory.FactoryRegistry;
import com.fynd.extension.service.ExtensionService;
import com.sdk.platform.PlatformClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Configuration
public class FyndClientConfig {
  @Autowired
  ExtensionService extensionService;

  private @Autowired FactoryRegistry factoryRegistry;

//  private @Autowired RequestScopedData requestScopedData;

  @Value("${ext.ajio_company_id}")
  private String ajioCompanyId;
  @Value("${ext.netmeds_company_id:}")
  private String netmedsCompanyId;

  @Value("${ext.ajio_application_id}")
  private String ajioApplicationId;
  @Value("${ext.netmeds_application_id:}")
  private String netmedsApplicationId;


//  @Value("${ext.ajio_application_token}")
//  private String ajioApplicationToken;

  @Value("${ext.ajio_dist_company_id}")
  private String ajioDistCompanyId;

  public FyndClient getFyndClient(String tenantId) {
    try {
      FactoryInterface factory = factoryRegistry.getFactory(tenantId);
      return factory.getFyndClient();
    } catch (Exception err) {
      log.atError()
        .addKeyValue("tenantId", tenantId)
        .log("error while getting fynd client", err);
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "PlatformClient Error");
    }
  }

  public FyndClient getAjioFyndClient() {
    try {
      PlatformClient platformClient = extensionService.getPlatformClient(ajioCompanyId);
      PlatformClient.ApplicationClient applicationClient =
        platformClient.application(ajioApplicationId);
      return new FyndClient(platformClient, applicationClient);
    } catch (Exception err) {
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "PlatformClient Error");
    }
  }

  public FyndClient getAjioCompanyFyndClient() {
    try {
      PlatformClient platformClient = extensionService.getPlatformClient(ajioCompanyId);
      PlatformClient.ApplicationClient applicationClient =
        platformClient.application(ajioApplicationId);
      return new FyndClient(platformClient, applicationClient);
    } catch (Exception err) {
      err.printStackTrace();
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "PlatformClient Error");
    }
  }

  public FyndClient getNetmedsCompanyFyndClient() {
    try {
      PlatformClient platformClient = extensionService.getPlatformClient(netmedsCompanyId);
      PlatformClient.ApplicationClient applicationClient =
        platformClient.application(netmedsApplicationId);
      return new FyndClient(platformClient, applicationClient);
    } catch (Exception err) {
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "PlatformClient Error");
    }
  }

  public FyndClient getAjioDistCompanyFyndClient() {
    try {
      PlatformClient platformClient = extensionService.getPlatformClient(ajioDistCompanyId);
      PlatformClient.ApplicationClient applicationClient =
        platformClient.application(ajioDistCompanyId);
      return new FyndClient(platformClient, applicationClient);
    } catch (Exception err) {
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "PlatformClient Error");
    }
  }

}
