package com.jio.dms.pricing.platform.webhook.brandcreate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fynd.extension.middleware.EventHandler;
import com.jio.dms.pricing.ajio.ingestor.webhook.AjioBrandDataConsumer;
import com.jio.dms.pricing.platform.util.CommonUtil;
import com.jio.dms.pricing.platform.webhook.brandcreate.model.Brand;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service("brandCreateHandler")
@RequiredArgsConstructor
@Slf4j
public class BrandCreateHandler implements EventHandler {
  private static final Logger logger = LoggerFactory.getLogger(BrandCreateHandler.class.getName());
  private final Environment env;
  private final AjioBrandDataConsumer ajioBrandDataConsumer;

  @Override
  public void handle(String eventName, Object body, String companyId, String applicationId) {
    String tenantName =
      env.getProperty("dms-apis-header-properties" + ".company_id_tenant_name_map." + companyId);
    if (!StringUtils.hasText(tenantName)) {
      return;
    }
    Object payload = ((JSONObject) body).get("payload");
    try {
      if (payload != null) {
        Object brandUpdate = ((JSONObject) payload).get("brand");
        if (brandUpdate != null) {
          Brand brand =
            CommonUtil.getObjectMapper().readValue(brandUpdate.toString(), Brand.class);
          switch (tenantName) {
            case "AJIO" -> ajioBrandDataConsumer.process(brand, eventName);
            case "AJIO_B2B" -> ajioBrandDataConsumer.process(brand, eventName);
            default -> logger.atDebug().addKeyValue("tenant", tenantName)
              .log("Invalid tenant for brandCreateHandler");
          }
        }
      }
    } catch (JsonProcessingException e) {
      logger.atError()
        .log("Error while creating / updating brand", e);
      throw new RuntimeException(e);
    }
  }
}
