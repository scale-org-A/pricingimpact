package com.jio.dms.pricing.ajio.dispatcher;

import com.fynd.dms.config.FyndClientConfig;
import com.fynd.dms.constants.CommonConstants;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.dispatcher.BaseDispatcher;
import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component("ajioDistFyndSearchDispatcher")
@RequiredArgsConstructor
public class AjioDistFyndSearchDispatcher<A extends SearchDTO> implements BaseDispatcher<A, Boolean> {
  private static final Logger logger = LoggerFactory.getLogger(AjioDistFyndSearchDispatcher.class.getName());
  private final FyndClientConfig fyndClientConfig;
  private final ProductsRepository productsRepository;
  private final TemplateTagRepository templateTagRepository;
  private final CustomBrandMappingRepository<BrandMapping> brandMappingRepository;
  private final DepartmentMappingRepository departmentMappingRepository;
  private final PrecomputedDataRepository precomputedDataRepository;
  private final ProductPriceRepository productPriceRepository;
  @Value("${ext.ajio_dist_company_id}")
  private String companyId;

  @Override
  public Boolean dispatch(SearchDTO data) throws OperationFailedException {
    try {

      PlatformClient platformClient = fyndClientConfig.getAjioDistCompanyFyndClient().getPlatformClient();
      CatalogPlatformModels.BulkProductRequest productUpdateRequest =
        new CatalogPlatformModels.BulkProductRequest();
      productUpdateRequest.setCompanyId(Integer.valueOf(companyId));
      data.getData()
        .forEach(
          (key, value) -> {
            Optional<Products> optionalProduct = productsRepository.findByJioCodeAndTenant_TenantName(key, CommonConstants.AJIO_DIST);
            if (optionalProduct.isPresent()) {
              Products product = optionalProduct.get();
              logger.atInfo()
                .addKeyValue("jiocode", product.getJioCode())
                .log("Pushing for product" + product.getJioCode());
              try {
                updatePriceForJioCode(platformClient, productUpdateRequest, product);
              } catch (Exception e) {
                throw new RuntimeException("Error while dispatch for jiocode" + product.getJioCode(), e);
              }
            }
          });
      return true;
    } catch (Exception e) {
      throw new OperationFailedException("Error while dispatch");
    }
  }

  private void updatePriceForJioCode(
    PlatformClient platformClient,
    CatalogPlatformModels.BulkProductRequest productUpdateRequest,
    Products product) throws OperationFailedException {
    try {
      Optional<TemplateTagMapping> templateTagMappingOptional =
        templateTagRepository.findByCategorySlug(product.getL3());
      if (!CommonUtil.isNullOrBlank(product.getBrand())) {
        Optional<BrandMapping> optionalBrandMapping =
          brandMappingRepository.findByBrandName(product.getBrand());
        CatalogPlatformModels.BulkJob bulkJob = new CatalogPlatformModels.BulkJob();
        bulkJob.setCompanyId(Integer.valueOf(companyId));
        bulkJob.setTotal(1);
        bulkJob.setModifiedOn(LocalDateTime.now().toString());
        if (templateTagMappingOptional.isPresent() && optionalBrandMapping.isPresent()) {
          String templateTag = templateTagMappingOptional.get().getTemplateTag();
          String brandName = optionalBrandMapping.get().getBrandName();
          updateProductPriceInformation(
            platformClient, productUpdateRequest, product, bulkJob, templateTag, brandName);
        } else {
          logger.atInfo()
            .addKeyValue("jiocode", product.getJioCode())
            .log("DID NOT PUSH TO FYND CATALOGUE : template tag and brand MISSING");
        }
      } else {
        logger.atError()
          .addKeyValue("jiocode", product.getJioCode());
      }
    } catch (Exception e) {
      logger.atError()
        .log("ERROR occurred while pushing to FYND CATALOGUE", e);
      throw new OperationFailedException("Error in fynd fdk", e);
    }
  }

  private void updateProductPriceInformation(
    PlatformClient platformClient,
    CatalogPlatformModels.BulkProductRequest productUpdateRequest,
    Products product,
    CatalogPlatformModels.BulkJob bulkJob,
    String templateTag,
    String brandName)
    throws FDKServerResponseError, FDKException, OperationFailedException {
    try {
      bulkJob.setTemplateTag(templateTag);
      CatalogPlatformModels.BulkResponse uploadJobResponse =
        platformClient.catalog.createBulkProductUploadJob(bulkJob);
      String batchId = uploadJobResponse.getBatchId();
      productUpdateRequest.setBatchId(batchId);
      productUpdateRequest.setTemplateTag(templateTag);
      Optional<DepartmentMapping> departmentMapping =
        departmentMappingRepository.findByDepartmentSlug(product.getDepartment());
      ProductUpdateDTO productUpdateDTO =
        ProductUpdateDTO.builder()
          .brand(brandName)
          .name(product.getName())
          .command("update")
          .itemCode(product.getJioCode())
          .build();
      if (departmentMapping.isPresent()) {
        productUpdateDTO.setDepartments(List.of(departmentMapping.get().getDepartmentUID()));
      }
      Optional<PrecomputedData> precomputedDataDist =
        precomputedDataRepository.findFirstByJioCodeAndTenant(product.getJioCode(), Tenant.AJIO_DIST);
      Optional<BrandMapping> brandDetails =
        brandMappingRepository.findByBrandName(product.getBrand());
      CatalogPlatformModels.SingleProductResponse currentProduct =
        platformClient.catalog.getProduct(
          Integer.valueOf(product.getItemUID()),
          Integer.valueOf(brandDetails.get().getBrandUID()),
          product.getJioCode());
      Map<String, Object> customJson = (Map<String, Object>) currentProduct.getData().getCustomJson();

      if (precomputedDataDist.isPresent() && precomputedDataDist.get().getData() != null) {
        customJson.put(CommonConstant.PRODUCT_PRICE_DIST, precomputedDataDist.get().getData());
        customJson.put("mrp", precomputedDataDist.get().getData().getMrp());
        productUpdateDTO.setFnlmrp(precomputedDataDist.get().getData().getMrp().toString());
      }

      if (precomputedDataDist.isEmpty()) {
        Optional<ProductPrice> productPrice = productPriceRepository.findByJioCode(product.getJioCode());
        if (com.jio.dms.pricing.ajio.constant.CommonConstant.VIRTUAL.equals(product.getPackCategory())) {
          productPrice = productPriceRepository.findByJioCode(product.getPackJioCode());
        }
        if (productPrice.isPresent()) {
          customJson.put("mrp", productPrice.get().getMrp());
          productUpdateDTO.setFnlmrp(productPrice.get().getMrp().toString());
        } else {
          return;
        }
      }

      productUpdateDTO.setCustomJson(customJson);
      productUpdateRequest.setData(List.of(productUpdateDTO));
      logger.atInfo()
        .addKeyValue("jiocode", product.getJioCode())
        .log("Pushing to FYND Catalogue");
      platformClient.catalog.createProductsInBulk(batchId, productUpdateRequest);
    } catch (Exception e) {
      logger.atError()
        .log("Error while trying to push", e);
      throw new OperationFailedException("Error while trying to push to fynd: ", e);
    }
  }
}
