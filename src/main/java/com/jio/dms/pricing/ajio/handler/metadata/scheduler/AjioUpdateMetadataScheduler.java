package com.jio.dms.pricing.ajio.handler.metadata.scheduler;

import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.handler.BaseHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AjioUpdateMetadataScheduler {

  private static final Logger logger = LoggerFactory.getLogger(AjioUpdateMetadataScheduler.class.getName());
  private final BaseHandler<String, Boolean> updateCategoryMappingHandler;
  private final BaseHandler<String, Boolean> updateBrandMappingHandler;
  private final BaseHandler<String, Boolean> updateDepartmentMappingHandler;

  //  @Scheduled(cron = "${metadata.update.ajio.cron.schedule}")
  public void updateMetadata() {
    try {

      updateDepartmentMappingHandler.handle(CommonConstant.AJIO_B2B);
//      updateCategoryMappingHandler.handle(CommonConstant.AJIO);
//      updateBrandMappingHandler.handle(CommonConstant.AJIO);
    } catch (Exception e) {
      logger.atError()
        .log("Error while updating category and brand info", e);
    }
  }
}
