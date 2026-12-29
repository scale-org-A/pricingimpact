package com.jio.dms.pricing.platform.webhook.productsize;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fynd.extension.middleware.EventHandler;
import com.jio.dms.pricing.ajio.ingestor.webhook.AjioDistProductSizeDataConsumer;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.repository.FyndAndVMSFeedRepository;
import com.jio.dms.pricing.platform.repository.model.FyndAndVMSFeed;
import com.jio.dms.pricing.platform.webhook.productsize.model.ProductSizeEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service("productSizeHandler")
@RequiredArgsConstructor
@Slf4j
public class ProductSizeHandler implements EventHandler {
  private static final Logger logger = LoggerFactory.getLogger(ProductSizeHandler.class.getName());
  private final Environment env;
  private final AjioDistProductSizeDataConsumer ajioDistProductSizeDataConsumer;
  private final FyndAndVMSFeedRepository fyndAndVMSFeedRepository;
  @Override
  public void handle(String eventName, Object body, String companyId, String applicationId) {
    logger.atInfo().log("Product Size Handler started for applicationId: {} and companyId: {}", applicationId, companyId);
    String tenantName =
        env.getProperty("dms-apis-header-properties" + ".company_id_tenant_name_map." + companyId);
    if (!StringUtils.hasText(tenantName)) { return; }

    if (body == null) {
      logger.atError().log("Received null body for product size event");
      return;
    }
    persistInDB(body, tenantName);
    try {
      ObjectMapper mapper = new ObjectMapper();
      ProductSizeEvent event = mapper.readValue(body.toString(), ProductSizeEvent.class);

      switch (tenantName) {
        case "AJIO_DIST" -> ajioDistProductSizeDataConsumer.process(event.getPayload().getProductSizes());
        default -> logger.atDebug().addKeyValue("tenant", tenantName)
            .log("Invalid tenant for productSizeHandler");
      }
    } catch (Exception e) {
      logger.atError()
          .log("Error while creating productSize", e);
      throw new RuntimeException(e);
    }
  }

  private void persistInDB(Object body, String tenantName) {
    FyndAndVMSFeed fyndAndVMSFeed = FyndAndVMSFeed.builder().tenant(tenantName).data(body).event(CommonConstant.FYND_SIZE_CREATION_FEED).build();
    logger.atInfo().log("Saving into fyndAndVMSFeed");
    fyndAndVMSFeedRepository.save(fyndAndVMSFeed);
  }
}
