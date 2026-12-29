package com.jio.dms.pricing.ajio.ingestor.webhook;

import com.fynd.dms.entity.Tenant;
import com.fynd.dms.repository.TenantRepository;
import com.jio.dms.pricing.ajio.repository.PackVariantRepository;
import com.jio.dms.pricing.ajio.util.DepartmentUtil;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.dispatcher.BaseDispatcher;
import com.jio.dms.pricing.platform.ingestor.ProcessPriceProducer;
import com.jio.dms.pricing.platform.ingestor.dto.ProcessPriceDTO;
import com.jio.dms.pricing.platform.model.SearchDTO;
import com.jio.dms.pricing.platform.repository.*;
import com.jio.dms.pricing.platform.repository.model.BrandMapping;
import com.jio.dms.pricing.platform.repository.model.CategoryMapping;
import com.jio.dms.pricing.platform.repository.model.DepartmentMapping;
import com.jio.dms.pricing.platform.repository.model.Products;
import com.jio.dms.pricing.platform.webhook.productcreate.model.Product;
import com.sdk.platform.catalog.CatalogPlatformModels;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AjioDistProductDataConsumer {
  private static final Logger logger = LoggerFactory.getLogger(AjioDistProductDataConsumer.class.getName());
  private final TenantRepository tenantRepository;
  private final ProductsRepository productsRepository;
  private final ProductPriceRepository productPriceRepository;
  private final CustomBrandMappingRepository brandMappingRepository;
  private final CustomCategoryMappingRepository categoryMappingRepository;
  private final PrecomputedDataRepository precomputedDataRepository;
  @Qualifier("ajioDistFyndSearchDispatcher")
  private final BaseDispatcher<SearchDTO, Boolean> ajioDistFyndSearchDispatcher;
  private final DepartmentUtil departmentUtil;
  private final ProcessPriceProducer processPriceProducer;
  private final PackVariantRepository packVariantRepository;

  @NotNull
  private static Products buildProduct(
      Product product,
      CatalogPlatformModels.TaxIdentifier taxIdentifier,
      Tenant tenant,
      String l3Slug,
      BrandMapping brandMapping,
      CategoryMapping categoryMapping, String department) {
    Products products =
        Products.builder()
            .tenant(tenant)
            .hsnCode(taxIdentifier.getHsnCode()).reportingHsnCode(taxIdentifier.getReportingHsn())
            .jioCode(product.getJioocode())
            .l3(l3Slug)
            .itemUID(String.valueOf(product.getItemUID()))
            .name(product.getName())
            .build();

    if (department.equalsIgnoreCase(""))
      products.setDepartment(categoryMapping.getDepartment());
    else
      products.setDepartment(department);

    logger.atInfo()
        .addKeyValue("department", categoryMapping.getDepartment())
        .addKeyValue("l1", categoryMapping.getL1CategorySlug())
        .addKeyValue("l2", categoryMapping.getL2CategorySlug())
        .log();

    products.setL1(categoryMapping.getL1CategorySlug());
    products.setL2(categoryMapping.getL2CategorySlug());
    products.setBrand(brandMapping.getBrandName());
    if (String.valueOf(CommonConstant.BRAND_MOTHERCARE).equalsIgnoreCase(brandMapping.getBrandUID())) {
      logger.debug("The product belongs to MotherCare brand. Setting up values");
      String styleCodeViaTag = CollectionUtils.isNotEmpty(product.getTags()) ? product.getTags().get(0) : StringUtils.EMPTY;
      products.setStyleCodes(Collections.singletonList(styleCodeViaTag));
      products.setPackJioCode(product.getJioocode());
      products.setPackCategory(com.jio.dms.pricing.ajio.constant.CommonConstant.VIRTUAL);
    } else {
      Map<String, Object> customJson = product.getCustomJson();
      if (customJson.get("style_id") instanceof List) {
        logger.atInfo().log("PRODUCT CREATE : style is list");
        products.setStyleCodes((List<String>) customJson.get("style_id"));
      } else if (customJson.get("style_id") instanceof Integer) {
        logger.atInfo().log("PRODUCT CREATE : style is integer");
        Integer style = (Integer) customJson.get("style_id");
        products.setStyleCodes(Collections.singletonList(String.valueOf(style)));
      } else {
        logger.atInfo().log("PRODUCT CREATE : style is else");
        String style = (String) customJson.get("style_id");
        products.setStyleCodes(Collections.singletonList(style));
        logger.atInfo().addKeyValue("style", style).log("PRODUCT CREATE");
      }

      String packCategory = (String) customJson.get("packcategory");
      if (com.jio.dms.pricing.ajio.constant.CommonConstant.VIRTUAL.equals(packCategory)) {
        products.setPackCategory(com.jio.dms.pricing.ajio.constant.CommonConstant.VIRTUAL);
        products.setPackJioCode((String) customJson.get("packCode"));
      }
    }

    return products;
  }

  public void process(Product product, String eventName) {
    CatalogPlatformModels.TaxIdentifier taxIdentifier = product.getTaxIdentifier();
    Tenant tenant = tenantRepository.findByTenantName(CommonConstant.AJIO_DIST);
    String l3Slug = product.getCategorySlug();
    String brandUID = String.valueOf(product.getBrandUid());

    Products products = getProductToUpdate(product, taxIdentifier, tenant, l3Slug, brandUID);
    if (products == null){
      logger.atInfo().log("Product building failed.");
      return;
    }
    logger.atInfo().log("productBrand: {}", products.getBrand());

    if (String.valueOf(CommonConstant.BRAND_MOTHERCARE).equalsIgnoreCase(brandUID)) {
      logger.atInfo().log("Updating MotherCare Brand products");
      List<Products> variantProducts = productsRepository.findByPackJioCode(products.getPackJioCode());
      CollectionUtils.emptyIfNull(variantProducts).forEach(variant -> {
        variant.setHsnCode(products.getHsnCode());
        variant.setReportingHsnCode(products.getReportingHsnCode());
        variant.setStyleCodes(products.getStyleCodes());
      });
      if (CollectionUtils.isNotEmpty(variantProducts)) {
        logger.atInfo().log("Updating MotherCare Variants");
        productsRepository.saveAll(variantProducts);
        computePriceOnCreate(eventName, variantProducts.stream().map(Products::getJioCode).toList());
      }

    } else {
      Optional<Products> existingProduct = productsRepository.findByJioCodeAndTenant_TenantName(products.getJioCode(), CommonConstant.AJIO_DIST);
      existingProduct.ifPresent(value -> {
        products.setId(value.getId());
        products.setCreatedDate(value.getCreatedDate());
      });
      logger.atInfo().addKeyValue("saving", products.getBrand()).addKeyValue("jiocode", product.getJioocode());
      productsRepository.save(products);
      checkIfPriceNeedsToBeRepushedToFyndCatalogue(eventName, product);
      computePriceOnCreate(eventName, List.of(product.getJioocode()));
    }

  }

  @Nullable
  private Products getProductToUpdate(
      Product product,
      CatalogPlatformModels.TaxIdentifier taxIdentifier,
      Tenant tenant,
      String l3Slug,
      String brandUID) {
    logger.atInfo()
        .log("branduid", brandUID);
    Optional<BrandMapping> brandMappingOptional =
        brandMappingRepository
            .findByBrandUID(brandUID);
    logger.atInfo().addKeyValue("brand", brandMappingOptional.get());

    String department = "";
    List<DepartmentMapping> depts = departmentUtil.mappings();
    if (!product.getDepartments().isEmpty()) {
      for (DepartmentMapping d : depts) {
        if (d.getDepartmentUID().equals(product.getDepartments().get(0))) {
          department = d.getDepartmentSlug();
        }
      }
    }

    logger.atInfo().addKeyValue("department", department).log("Found department");

    Optional<CategoryMapping> categoryMappingOptional = null;

    if (!department.equalsIgnoreCase(""))
      categoryMappingOptional = categoryMappingRepository.findByL3CategorySlugAndDepartment(l3Slug, department);
    else
      categoryMappingOptional = categoryMappingRepository.findByL3CategorySlug(l3Slug);

    if (categoryMappingOptional.isEmpty() || brandMappingOptional.isEmpty()) {
      logger.atError()
          .addKeyValue("jiocode", product.getJioocode())
          .addKeyValue("brandId", product.getBrandUid())
          .addKeyValue("category", product.getCategorySlug())
          .log("Product not created because brand or category is null");
      return null;
    }
    return buildProduct(
        product,
        taxIdentifier,
        tenant,
        l3Slug,
        brandMappingOptional.get(),
        categoryMappingOptional.get(), department);
  }


  private void computePriceOnCreate(String eventName, List<String> jioCodes) {
    logger.atInfo().log("Sending price computation feed.");
    if (!("product/create").equalsIgnoreCase(eventName)) return;

    CollectionUtils.emptyIfNull(jioCodes).forEach(jioCode -> processPriceProducer.sendMessage(
            ProcessPriceDTO.builder().jioCode(jioCode).tenant(com.jio.dms.pricing.platform.enums.Tenant.AJIO_DIST.toString()).build(),
            String.valueOf(System.currentTimeMillis())));
  }

  private void checkIfPriceNeedsToBeRepushedToFyndCatalogue(String eventName, Product product) {
    try {
      logger.atInfo()
          .addKeyValue("jiocode", product.getJioocode())
          .log("Checking if price needs to be repushed to Fynd Catalogue");
      if (eventName.equalsIgnoreCase("product/update")) {
        Map<String, Object> customJson = product.getCustomJson();
        if (!customJson.containsKey("mrp")) {
          String logMessage = "MRP is not present in custom_json" + product.getJioocode();
          logger.atInfo().log(logMessage);
          processPriceProducer.sendMessage(
              ProcessPriceDTO.builder()
                  .jioCode(product.getJioocode())
                  .tenant(com.jio.dms.pricing.platform.enums.Tenant.AJIO_DIST.toString()).build(),
              String.valueOf(System.currentTimeMillis())
          );
        } else {
          logger.atInfo()
              .addKeyValue("jiocode", product.getJioocode())
              .log("Price Data is present in fynd catalogue. Not Dispatching");
        }
      }
    } catch (Exception e) {
      logger.atError()
          .log("Some exception occured while checking and repushing the data to fynd catalogue", e);
    }
  }
}
