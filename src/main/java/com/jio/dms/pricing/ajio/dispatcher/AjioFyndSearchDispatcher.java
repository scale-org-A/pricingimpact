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
import com.jio.dms.pricing.platform.repository.dto.PriceForJioCodeDTO;
import com.jio.dms.pricing.platform.repository.dto.SellingPriceDTO;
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
import java.util.*;

@Component("ajioFyndSearchDispatcher")
@RequiredArgsConstructor
public class AjioFyndSearchDispatcher<A extends SearchDTO> implements BaseDispatcher<A, Boolean> {
  private static final Logger logger = LoggerFactory.getLogger(AjioFyndSearchDispatcher.class.getName());
  private final FyndClientConfig fyndClientConfig;
  private final ProductsRepository productsRepository;
  private final TemplateTagRepository templateTagRepository;
  private final CustomBrandMappingRepository<BrandMapping> brandMappingRepository;
  private final DepartmentMappingRepository departmentMappingRepository;
  private final PrecomputedDataRepository precomputedDataRepository;
  private final ProductPriceRepository productPriceRepository;
  @Value("${ext.ajio_company_id}")
  private String companyId;

  @Override
  public Boolean dispatch(SearchDTO data) throws OperationFailedException {
    try {

      PlatformClient platformClient = fyndClientConfig.getAjioCompanyFyndClient().getPlatformClient();
      CatalogPlatformModels.BulkProductRequest productUpdateRequest =
        new CatalogPlatformModels.BulkProductRequest();
      productUpdateRequest.setCompanyId(Integer.valueOf(companyId));
      data.getData()
        .forEach(
          (key, value) -> {
            Optional<Products> optionalProduct = productsRepository.findByJioCodeAndTenant_TenantName(key, CommonConstants.AJIO_B2B_TENANT_NAME);
            if (optionalProduct.isPresent()) {
              Products product = optionalProduct.get();
              logger.atInfo()
                .addKeyValue("jiocode", product.getJioCode())
                .log("Pushing for product");
              try {
                updatePriceForJioCode(platformClient, productUpdateRequest, product);
              } catch (Exception e) {
                throw new RuntimeException("Error while dispatch", e);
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
      logger.atInfo().log("Getting templateTag for " + product.getL3());
      Optional<TemplateTagMapping> templateTagMappingOptional =
        templateTagRepository.findByCategorySlug(product.getL3());
      logger.atInfo().log("Got templateTag for " + product.getL3());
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
      Optional<PrecomputedData> precomputedDataRetailer =
        precomputedDataRepository.findFirstByJioCodeAndTenant(product.getJioCode(), Tenant.AJIO_B2B);
      Optional<BrandMapping> brandDetails =
        brandMappingRepository.findByBrandName(product.getBrand());
      logger.atInfo().log("GET PRODUCT FROM FYND PLATFORM " + product.getJioCode());
      CatalogPlatformModels.SingleProductResponse currentProduct =
        platformClient.catalog.getProduct(
          Integer.valueOf(product.getItemUID()),
          Integer.valueOf(brandDetails.get().getBrandUID()),
          product.getJioCode());
      logger.atInfo().log("GOT PRODUCT FROM FYND PLATFORM" + product.getJioCode());
      Map<String, Object> customJson = (Map<String, Object>) currentProduct.getData().getCustomJson();
      if (precomputedDataRetailer.isPresent() && precomputedDataRetailer.get().getData() != null) {
        PriceForJioCodeDTO retailerData = precomputedDataRetailer.get().getData().clone();

        Set<SellingPriceDTO> retailerSellingPrices = new HashSet<>();
        precomputedDataRetailer.get().getData().getSellingPrices().stream().forEach(price -> {
          if(com.jio.dms.pricing.ajio.constant.CommonConstant.RETAILER.equalsIgnoreCase(price.getUserGroup()) || CommonUtil.isNullOrBlank(price.getUserGroup())) {
            retailerSellingPrices.add(price);
          }
        });

        retailerData.setSellingPrices(retailerSellingPrices);
        customJson.put(CommonConstant.RETAILER_DATA, retailerData);

        PriceForJioCodeDTO wholesalerData = precomputedDataRetailer.get().getData().clone();
        Set<SellingPriceDTO> wholesalerSellingPrices = new HashSet<>();
        precomputedDataRetailer.get().getData().getSellingPrices().stream().forEach(price -> {
          if(CommonUtil.convertToSnakeCase(
              com.jio.dms.pricing.ajio.constant.CommonConstant.WHOLESALE_STORE.toUpperCase()
          ).equalsIgnoreCase(price.getUserGroup()) || CommonUtil.isNullOrBlank(price.getUserGroup())) {
            wholesalerSellingPrices.add(price);
          }
        });

        wholesalerData.setSellingPrices(wholesalerSellingPrices);
        customJson.put(CommonConstant.WHOLESALER_DATA, wholesalerData);

        customJson.put("mrp", precomputedDataRetailer.get().getData().getMrp());
      } else {
        Optional<ProductPrice> productPrice = productPriceRepository.findByJioCode(product.getJioCode());
        if (productPrice.isPresent()) {
          customJson.put("mrp", productPrice.get().getMrp());
        } else {
          return;
        }
      }

      // Removes legacy "productPrice" key from custom_json if present
      if (customJson.containsKey(CommonConstant.PRODUCT_PRICE)) {
        customJson.remove(CommonConstant.PRODUCT_PRICE);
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
