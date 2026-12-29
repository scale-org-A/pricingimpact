package com.jio.dms.pricing.netmeds.dispatcher;

import com.fynd.dms.config.FyndClientConfig;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.dispatcher.BaseDispatcher;
import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.model.ProductUpdateDTO;
import com.jio.dms.pricing.platform.model.SearchDTO;
import com.jio.dms.pricing.platform.repository.*;
import com.jio.dms.pricing.platform.repository.model.*;
import com.jio.dms.pricing.platform.util.CommonUtil;
import com.sdk.common.model.FDKException;
import com.sdk.common.model.FDKServerResponseError;
import com.sdk.platform.PlatformClient;
import com.sdk.platform.catalog.CatalogPlatformModels;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;

@Component("netmedsFyndSearchDispatcher")
@RequiredArgsConstructor
public class NetmedsFyndSearchDispatcher<A extends SearchDTO> implements BaseDispatcher<A, Boolean> {
  private static final Logger logger = Logger.getLogger(NetmedsFyndSearchDispatcher.class.getName());
  private final FyndClientConfig fyndClientConfig;
  private final ItemDetailsRepository itemDetailsRepository;
  private final TemplateTagRepository templateTagRepository;
  private final CustomBrandMappingRepository brandMappingRepository;
  private final DepartmentMappingRepository departmentMappingRepository;
  private final PrecomputedDataRepository precomputedDataRepository;
  @Value("${ext.netmeds_company_id:}")
  private String companyId;

  @Override
  public Boolean dispatch(SearchDTO data) {
    PlatformClient platformClient = fyndClientConfig.getNetmedsCompanyFyndClient().getPlatformClient();
    CatalogPlatformModels.BulkProductRequest productUpdateRequest =
      new CatalogPlatformModels.BulkProductRequest();
    productUpdateRequest.setCompanyId(Integer.valueOf(companyId));
    data.getData()
      .forEach(
        (key, value) -> {
          Optional<ItemDetails> optionalProduct = itemDetailsRepository.findFirstByItemCode(key);
          if (optionalProduct.isPresent()) {
            ItemDetails product = optionalProduct.get();
            logger.info("Pushing for product : " + product.getItemCode());
            updatePriceForJioCode(platformClient, productUpdateRequest, product);
            logger.info("Successfully processed pushing to Fynd Catalogue finctionality : " + product.getItemCode());
          }
        });
    return true;
  }

  private void updatePriceForJioCode(
    PlatformClient platformClient,
    CatalogPlatformModels.BulkProductRequest productUpdateRequest,
    ItemDetails product) {
    try {
      logger.info("PUSHING TO FYND CATALOGUE : begin processing " + product.getItemCode());
      Optional<TemplateTagMapping> templateTagMappingOptional =
        templateTagRepository.findByCategorySlug(product.getL3());
      logger.info("PUSHING TO FYND CATALOGUE : gettemplateTag " + product.getItemCode());
      if (!CommonUtil.isNullOrBlank(product.getBrandId())) {
        Optional<BrandMapping> optionalBrandMapping =
          brandMappingRepository.findByBrandUID(product.getBrandId());
        logger.info("PUSHING TO FYND CATALOGUE : getBrand " + product.getItemCode());
        CatalogPlatformModels.BulkJob bulkJob = new CatalogPlatformModels.BulkJob();
        logger.info("PUSHING TO FYND CATALOGUE : getBulk job " + product.getItemCode());
        bulkJob.setCompanyId(Integer.valueOf(companyId));
        bulkJob.setTotal(1);
        bulkJob.setModifiedOn(LocalDateTime.now().toString());
        logger.info("PUSHING TO FYND CATALOGUE : updated bulkjob " + product.getItemCode());
        if (templateTagMappingOptional.isPresent() && optionalBrandMapping.isPresent()) {
          logger.info("PUSHING TO FYND CATALOGUE : got template tag and brand " + product.getItemCode());
          String templateTag = templateTagMappingOptional.get().getTemplateTag();
          String brandName = optionalBrandMapping.get().getBrandName().toUpperCase();
          logger.info("Updating price information : " + productUpdateRequest);
          updateProductPriceInformation(
            platformClient, productUpdateRequest, product, bulkJob, templateTag, brandName);
        } else {
          logger.info("DID NOT PUSH TO FYND CATALOGUE : template tag and brand MISSING " + product.getItemCode());
        }
      } else {
        logger.severe("DID NOT PUSH TO FYND CATALOGUE : no brand for jiocode " + product.getItemCode());
      }
    } catch (FDKServerResponseError | FDKException e) {
      logger.severe("ERROR occured while pushing to FYND CATALOGUE" + e);
      throw new RuntimeException(e);
    } finally {
      logger.info("Pushing to fynd");
    }
  }

  private void updateProductPriceInformation(
    PlatformClient platformClient,
    CatalogPlatformModels.BulkProductRequest productUpdateRequest,
    ItemDetails product,
    CatalogPlatformModels.BulkJob bulkJob,
    String templateTag,
    String brandName)
    throws FDKServerResponseError, FDKException {
    bulkJob.setTemplateTag(templateTag);
    CatalogPlatformModels.BulkResponse uploadJobResponse =
      platformClient.catalog.createBulkProductUploadJob(bulkJob);
    String batchId = uploadJobResponse.getBatchId();
    productUpdateRequest.setBatchId(batchId);
    productUpdateRequest.setTemplateTag(templateTag);
    Optional<DepartmentMapping> departmentMapping =
      departmentMappingRepository.findByDepartmentName(product.getDepartment());
    ProductUpdateDTO productUpdateDTO =
      ProductUpdateDTO.builder()
        .brand(brandName)
        .command("update")
        .itemCode(product.getItemCode())
        .build();
    if (departmentMapping.isPresent()) {
      productUpdateDTO.setDepartments(List.of(departmentMapping.get().getDepartmentUID()));
    }
    Optional<PrecomputedData> precomputedDataOptional =
      precomputedDataRepository.findFirstByJioCodeAndTenant(product.getItemCode(), Tenant.NETMEDS);
    Optional<BrandMapping> brandDetails =
      brandMappingRepository.findByBrandUID(product.getBrandId());
    CatalogPlatformModels.SingleProductResponse currentProduct =
      platformClient.catalog.getProduct(
        Integer.valueOf(product.getItemUid()),
        Integer.valueOf(brandDetails.get().getBrandUID()),
        product.getItemCode());
    Map<String, Object> customJson = (Map<String, Object>) currentProduct.getData().getCustomJson();
    if (precomputedDataOptional.isPresent()) {
      customJson.put(CommonConstant.PRODUCT_PRICE, precomputedDataOptional.get().getData());
      productUpdateDTO.setCustomJson(customJson);
    }
    productUpdateRequest.setData(List.of(productUpdateDTO));
    logger.info("Pushing.....");
    platformClient.catalog.createProductsInBulk(batchId, productUpdateRequest);
  }
}
