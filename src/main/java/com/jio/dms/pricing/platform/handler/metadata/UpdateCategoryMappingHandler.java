package com.jio.dms.pricing.platform.handler.metadata;

import com.fynd.dms.config.FyndClientConfig;
import com.jio.dms.pricing.platform.enums.PriceStatus;
import com.jio.dms.pricing.platform.handler.BaseHandler;
import com.jio.dms.pricing.platform.repository.CustomCategoryMappingRepository;
import com.jio.dms.pricing.platform.repository.DepartmentMappingRepository;
import com.jio.dms.pricing.platform.repository.model.CategoryMapping;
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

@Component("updateCategoryMappingHandler")
@RequiredArgsConstructor
@Slf4j
public class UpdateCategoryMappingHandler implements BaseHandler<String, Boolean> {

  private final FyndClientConfig fyndClientConfig;
  private final CustomCategoryMappingRepository categoryMappingRepository;
  private final DepartmentMappingRepository departmentMappingRepository;

  private static final Logger logger = LoggerFactory.getLogger(UpdateCategoryMappingHandler.class.getName());


  @Override
  public Boolean handle(String tenant) {
    PlatformClient.ApplicationClient applicationClient =
        fyndClientConfig.getAjioCompanyFyndClient().getApplicationClient();
    Iterable<DepartmentMapping> departments = departmentMappingRepository.findAll();
    Set<CategoryMapping> categoryMappings = new HashSet<>();
    for (DepartmentMapping department : departments) {
      try {
        CatalogPlatformModels.CategoryListingResponse catalogCategories =
            applicationClient.catalog.getCategories(department.getDepartmentSlug());
        processEachCategoryForDepartment(
            department.getDepartmentName(), categoryMappings, catalogCategories, tenant);

      } catch (FDKServerResponseError | FDKException e) {
        logger.atError()
          .addKeyValue("department", department)
          .log("Categories not found for the department");
      }
    }
    categoryMappingRepository.deleteAll();
    categoryMappingRepository.saveAll(categoryMappings);
    return true;
  }

  private void processEachCategoryForDepartment(
      String department,
      Set<CategoryMapping> categoryMappings,
      CatalogPlatformModels.CategoryListingResponse catalogCategories,
      String tenant) {
    catalogCategories
        .getData()
        .forEach(
            entry ->
                entry
                    .getItems()
                    .forEach(
                        item -> processEachL1Category(department, categoryMappings, item, tenant)));
  }

  private static void processEachL1Category(
      String department,
      Set<CategoryMapping> categoryMappings,
      CatalogPlatformModels.CategoryItems item,
      String tenant) {
    String l1Category = item.getAction().getPage().getQuery().get("category").get(0);
    item.getChilds()
        .forEach(
            child ->
                processEachL2Category(department, categoryMappings, l1Category, child, tenant));
  }

  private static void processEachL2Category(
      String department,
      Set<CategoryMapping> categoryMappings,
      String l1Category,
      CatalogPlatformModels.Child child,
      String tenant) {

    String l2Category = child.getAction().getPage().getQuery().get("category").get(0);
    child
        .getChilds()
        .forEach(
            secondLevelChild ->
                processEachL3Category(
                    department,
                    categoryMappings,
                    l1Category,
                    secondLevelChild,
                    l2Category,
                    tenant));
  }

  private static void processEachL3Category(
      String department,
      Set<CategoryMapping> categoryMappings,
      String l1Category,
      CatalogPlatformModels.SecondLevelChild child,
      String l2Category,
      String tenant) {
    String l3Category = child.getAction().getPage().getQuery().get("category").get(0);
    categoryMappings.add(
        CategoryMapping.builder()
            .l1CategorySlug(l1Category)
            .l2CategorySlug(l2Category)
            .l3CategorySlug(l3Category)
            .tenantName(tenant)
            .status(PriceStatus.ACTIVE)
            .department(department)
            .build());
  }
}
