package com.jio.dms.pricing.platform.handler.metadata;

import com.fynd.dms.config.FyndClientConfig;
import com.jio.dms.pricing.platform.controller.MetadataController;
import com.jio.dms.pricing.platform.enums.PriceStatus;
import com.jio.dms.pricing.platform.handler.BaseHandler;
import com.jio.dms.pricing.platform.repository.BrandMappingRedisRepository;
import com.jio.dms.pricing.platform.repository.DepartmentMappingRepository;
import com.jio.dms.pricing.platform.repository.model.BrandMapping;
import com.jio.dms.pricing.platform.repository.model.DepartmentMapping;
import com.sdk.common.model.FDKException;
import com.sdk.common.model.FDKServerResponseError;
import com.sdk.platform.PlatformClient;
import com.sdk.platform.catalog.CatalogPlatformModels;
import java.util.HashSet;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component("updateBrandMappingHandler")
@RequiredArgsConstructor
@Slf4j
public class UpdateBrandMappingHandler implements BaseHandler<String, Boolean> {

  private final FyndClientConfig fyndClientConfig;
  private final BrandMappingRedisRepository brandMappingRepository;
  private final DepartmentMappingRepository departmentMappingRepository;
  private static final Logger logger = LoggerFactory.getLogger(UpdateBrandMappingHandler.class.getName());

  @Override
  public Boolean handle(String tenant) {
    try {
      PlatformClient.ApplicationClient applicationClient =
          fyndClientConfig.getAjioCompanyFyndClient().getApplicationClient();
      Iterable<DepartmentMapping> departments = departmentMappingRepository.findAll();
      Set<BrandMapping> brandMappings = new HashSet<>();
      for (DepartmentMapping department : departments) {
        mapBrandsForDepartment(tenant, applicationClient, brandMappings, department);
      }
//      brandMappingRepository.deleteAll();
//      brandMappingRepository.saveAll(brandMappings);
    } catch (FDKServerResponseError | FDKException e) {
      logger.atError()
          .log("Exception while getting brand details from fynd", e);
      throw new RuntimeException(e);
    }
    return true;
  }

  private static void mapBrandsForDepartment(
      String tenant,
      PlatformClient.ApplicationClient applicationClient,
      Set<BrandMapping> brandMappings,
      DepartmentMapping department)
      throws FDKServerResponseError, FDKException {
    CatalogPlatformModels.BrandListingResponse brandListingResponse =
        applicationClient.catalog.getApplicationBrands(
            department.getDepartmentSlug(), null, null, null, null);

    brandListingResponse
        .getItems()
        .forEach(
            item -> {
              String brand = item.getAction().getPage().getQuery().get("brand").get(0);
              logger.atInfo()
                  .addKeyValue("brand", brand)
                  .log("GotBrandFromFynd");
              brandMappings.add(
                  BrandMapping.builder()
                      .brandUID(String.valueOf(item.getUid()))
                      .brandName(brand)
                      .slug(item.getSlug())
                      .tenantName(tenant)
                      .status(PriceStatus.ACTIVE)
                      .createdAt(System.currentTimeMillis())
                      .build());
            });
  }
}
