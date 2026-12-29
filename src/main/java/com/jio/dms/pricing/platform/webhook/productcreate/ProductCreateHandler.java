package com.jio.dms.pricing.platform.webhook.productcreate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fynd.extension.middleware.EventHandler;
import com.jio.dms.pricing.ajio.ingestor.webhook.AjioDistProductDataConsumer;
import com.jio.dms.pricing.ajio.ingestor.webhook.AjioProductDataConsumer;
import com.jio.dms.pricing.netmeds.ingestor.webhook.NetmedsProductDataConsumer;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.repository.FyndAndVMSFeedRepository;
import com.jio.dms.pricing.platform.repository.model.FyndAndVMSFeed;
import com.jio.dms.pricing.platform.util.CommonUtil;
import com.jio.dms.pricing.platform.webhook.productcreate.model.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service("productCreateHandler")
@RequiredArgsConstructor
@Slf4j
public class ProductCreateHandler implements EventHandler {
  private static final Logger logger = LoggerFactory.getLogger(ProductCreateHandler.class.getName());
  private final Environment env;
  private final AjioProductDataConsumer ajioProductDataConsumer;
  private final AjioDistProductDataConsumer ajioDistProductDataConsumer;
  private final NetmedsProductDataConsumer netmedsProductDataConsumer;
  private final FyndAndVMSFeedRepository fyndAndVMSFeedRepository;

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
        Object productUpdate = ((JSONObject) payload).get("product");
        if (productUpdate != null) {
          Product product =
            CommonUtil.getObjectMapper().readValue(productUpdate.toString(), Product.class);
          persistInDB(tenantName, product, body);
          switch (tenantName) {
            case "AJIO" -> ajioProductDataConsumer.process(product, eventName);
            case "AJIO_B2B" -> ajioProductDataConsumer.process(product, eventName);
            case "AJIO_DIST" -> ajioDistProductDataConsumer.process(product, eventName);
            case "NETMEDS" -> netmedsProductDataConsumer.process(product, eventName);
            default -> logger.atDebug().addKeyValue("tenant", tenantName)
              .log("Invalid tenant for productCreateHandler");
          }
        }
      }
    } catch (JsonProcessingException e) {
      logger.atError()
        .log("Error while creating product", e);
      throw new RuntimeException(e);
    }
  }

  private void persistInDB(String tenantName, Product product, Object body) {
    FyndAndVMSFeed fyndAndVMSFeed = FyndAndVMSFeed.builder().tenant(tenantName).jioCode(product.getJioocode()).data(body).event(CommonConstant.FYND_PRODUCT_CREATION_FEED).build();
    fyndAndVMSFeedRepository.save(fyndAndVMSFeed);
  }
}
