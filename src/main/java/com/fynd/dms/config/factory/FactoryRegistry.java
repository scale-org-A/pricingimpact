package com.fynd.dms.config.factory;

import com.fynd.dms.constants.CommonConstants;
import com.fynd.dms.data.request.TenantDTO;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.*;

@Component
@DependsOn({"redisConnectionFactory"})
@Slf4j
public class FactoryRegistry {

  private final Map<String, Object> factoriesApplicationClient = new HashMap<>();

  private static final Logger logger = LoggerFactory.getLogger(FactoryRegistry.class.getName());


  @Autowired
  public FactoryRegistry(
          AJIOB2BFactory ajiob2BFactory) {
    try {

      List<TenantDTO> tenantDTOS = new ArrayList<TenantDTO>(
        Arrays.asList(
          TenantDTO.builder().name(CommonConstants.AJIO_B2B_TENANT_NAME).build()
        )
      );

      for (TenantDTO tenantDTO : tenantDTOS) {
        if (tenantDTO.getName().equals(CommonConstants.AJIO_B2B_TENANT_NAME)) {
          factoriesApplicationClient.put(tenantDTO.getTenantId(), ajiob2BFactory);
        }
        logger.atInfo().addKeyValue("tenantName", tenantDTO.getName().toUpperCase()).log("tenant initialized");
      }

    } catch (Exception e) {
      logger.atError()
          .log("failed to fetch tenant info from redis", e);
    }
  }

  public FactoryInterface getFactory(String tenantId) {
    return (FactoryInterface) factoriesApplicationClient.get(tenantId);
  }

  @PostConstruct
  public void init() {
    // Perform any additional initialization here if needed.
  }
}
