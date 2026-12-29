package com.jio.dms.pricing.ajio.ingestor.webhook;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fynd.dms.config.FyndClientConfig;
import com.fynd.dms.constants.CommonConstants;
import com.fynd.dms.entity.Tenant;
import com.fynd.dms.repository.TenantRepository;
import com.jio.dms.pricing.ajio.repository.PackVariantRepository;
import com.jio.dms.pricing.ajio.repository.model.PackVariant;
import com.jio.dms.pricing.ajio.util.DepartmentUtil;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.enums.ProductType;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.ingestor.ProcessPriceProducer;
import com.jio.dms.pricing.platform.ingestor.dto.ProcessPriceDTO;
import com.jio.dms.pricing.platform.repository.CustomCategoryMappingRepository;
import com.jio.dms.pricing.platform.repository.ProductPriceRepository;
import com.jio.dms.pricing.platform.repository.ProductsRepository;
import com.jio.dms.pricing.platform.repository.model.CategoryMapping;
import com.jio.dms.pricing.platform.repository.model.DepartmentMapping;
import com.jio.dms.pricing.platform.repository.model.ProductPrice;
import com.jio.dms.pricing.platform.repository.model.Products;
import com.jio.dms.pricing.platform.webhook.productsize.model.ProductSize;
import com.sdk.common.model.FDKException;
import com.sdk.common.model.FDKServerResponseError;
import com.sdk.platform.PlatformClient;
import com.sdk.platform.catalog.CatalogPlatformModels;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AjioDistProductSizeDataConsumer {
  private static final Logger logger = LoggerFactory.getLogger(AjioDistProductSizeDataConsumer.class.getName());

  private final FyndClientConfig platformClientConfig;
  private final CustomCategoryMappingRepository categoryMappingRepository;
  private final DepartmentUtil departmentUtil;
  private final TenantRepository tenantRepository;
  private final ProductsRepository productsRepository;
  private final ProcessPriceProducer processPriceProducer;
  private final PackVariantRepository packVariantRepository;
  private final ProductPriceRepository productPriceRepository;

  public void process(List<ProductSize> productSizes) throws OperationFailedException {
    logger.atInfo().log("Ajio Distributor Product Size Handler started.");
    if (productSizes == null || productSizes.isEmpty()) { return; }

    PlatformClient platformClient =
        platformClientConfig.getAjioDistCompanyFyndClient().getPlatformClient();

    ProductSize size =  productSizes.get(0);
      try {
          logger.atInfo().log("Product Size received: {}" , new ObjectMapper().writeValueAsString(size));
      } catch (JsonProcessingException e) {
          logger.error("Error while converting Product Size object to string for log. Exception is: {}", e.getMessage());
      }
      try {
      CatalogPlatformModels.SingleProductResponse fyndProduct = platformClient.catalog.getProduct(
          size.getItemId(),
          size.getBrandUid(),
          size.getItemCode()
      );

        try {
          logger.atInfo().log("Fynd Product received for Item Id: {}, Brand Id: {} and Item Code: {} is : {} ", size.getItemId(), size.getBrandUid(),
                  size.getItemCode(), new ObjectMapper().writeValueAsString(fyndProduct));
        } catch (JsonProcessingException e) {
          logger.error("Error while converting FYND object to string for log. Exception is: {}", e.getMessage());
        }
      List<Products> products = new ArrayList<>();
      List<PackVariant> packVariants = new ArrayList<>();
      List<ProductPrice> productPrices = new ArrayList<>();
      CatalogPlatformModels.ProductSchemaV2 data = fyndProduct.getData();
      Map<String, Object> customJson = (Map<String, Object>) data.getCustomJson();

      String department = "";
      List<DepartmentMapping> depts = departmentUtil.mappings();
      if (!data.getDepartments().isEmpty()) {
        for (DepartmentMapping d : depts) {
          if (d.getDepartmentUID().equals(data.getDepartments().get(0))) {
            department = d.getDepartmentSlug();
          }
        }
      }

      Optional<CategoryMapping> categoryMappingOptional = categoryMappingRepository.findByL3CategorySlugAndDepartment(data.getCategorySlug(), department);

      if(categoryMappingOptional.isEmpty()) {
        logger.atError().log("Category mapping not found for l3 " + data.getCategorySlug() + " department " + department);
        throw new OperationFailedException("Category mapping not found");
      }

      Tenant tenant = tenantRepository.findByTenantName(CommonConstant.AJIO_DIST);
      Integer brandUID = data.getBrand().getUid();
      String styleCodeViaTag = CollectionUtils.isNotEmpty(data.getTags()) ? data.getTags().get(0) : StringUtils.EMPTY;
        CatalogPlatformModels.TaxIdentifier productTaxIdentifier = new ObjectMapper().convertValue(data.getTaxIdentifier(),
                CatalogPlatformModels.TaxIdentifier.class);
      String finalDepartment = department;
      productSizes.forEach(productSize -> {
        Products product = Products.builder()
                .brand(data.getBrand().getName())
                .jioCode(productSize.getIdentifiers().stream().filter(s -> "sku_code".equals(s.getGtinType())).findFirst().get().getGtinValue())
                .itemUID(productSize.getItemId().toString())
                .name(data.getName())
                .hsnCode(productTaxIdentifier.getHsnCode())
                .reportingHsnCode(productTaxIdentifier.getReportingHsn())
                .styleCodes(CommonConstant.BRAND_MOTHERCARE.equals(brandUID) ? Collections.singletonList(styleCodeViaTag) : (List<String>) (customJson.get("style_id")))
                .l3(data.getCategorySlug())
                .l2(categoryMappingOptional.get().getL2CategorySlug())
                .l1(categoryMappingOptional.get().getL1CategorySlug())
                .department(finalDepartment)
                .packJioCode(CommonConstant.BRAND_MOTHERCARE.equals(brandUID) ? productSize.getItemCode() : productSize.getIdentifiers().stream()
                        .filter(s -> "alu".equals(s.getGtinType())).findFirst().get().getGtinValue())
                .packCategory(com.jio.dms.pricing.ajio.constant.CommonConstant.VIRTUAL)
                .tenant(tenant)
                .build();

        Optional<Products> optionalProduct = productsRepository.findByJioCodeAndTenant_TenantName(product.getJioCode(), CommonConstant.AJIO_DIST);

        if(optionalProduct.isPresent()) {
          product.setId(optionalProduct.get().getId());
        }
        products.add(product);

        //Add to product variants and product price for MotherCare brand
        if (CommonConstant.BRAND_MOTHERCARE.equals(brandUID)) {
          logger.debug("Adding MotherCare Pack Variants information");
          PackVariant packVariant;
          Optional<PackVariant> byPackJioCode = packVariantRepository.findByPackJioCode(product.getPackJioCode());
          if (byPackJioCode.isPresent()) {
            packVariant = byPackJioCode.get();
            Set<String> variantJioCodesSet = new HashSet<>(packVariant.getVariantJioCode());
            variantJioCodesSet.add(product.getJioCode());
            packVariant.setVariantJioCode(variantJioCodesSet.stream().toList());
          } else {
            packVariant = PackVariant.builder().packJioCode(product.getPackJioCode()).variantJioCode(List.of(product.getJioCode()))
                    .styleJioCode(styleCodeViaTag).build();
          }
          packVariants.add(packVariant);

          logger.debug("Adding Product Price info for Mother care article");
          ProductPrice productPrice;
          Optional<ProductPrice> productPriceByJioCode = productPriceRepository.findByJioCode(product.getJioCode());
          if (productPriceByJioCode.isPresent()) {
            productPrice = productPriceByJioCode.get();
            productPrice.setMrp(productSize.getPrice());
            productPrice.setWspListPrice(productSize.getPriceEffective());
          } else {
            productPrice = ProductPrice.builder().jioCode(product.getJioCode()).productType(ProductType.VARIANT).rrlEntity(false)
                    .wspListPrice(productSize.getPriceEffective()).mrp(productSize.getPrice()).tenant(tenant).build();
          }
          productPrices.add(productPrice);
        }
      });

      productsRepository.saveAll(products);
      if (CollectionUtils.isNotEmpty(packVariants)) {
        packVariantRepository.saveAll(packVariants);

      }

      if (CollectionUtils.isNotEmpty(productPrices)) {
        productPriceRepository.saveAll(productPrices);

      }

      products.forEach(p -> {
        processPriceProducer.sendMessage(
            ProcessPriceDTO.builder()
                .jioCode(p.getJioCode())
                .tenant(com.jio.dms.pricing.platform.enums.Tenant.AJIO_DIST.toString()).build(),
            String.valueOf(System.currentTimeMillis())
        );
      });
    } catch (FDKException | FDKServerResponseError e) {
      logger.atError().log("Error while saving virtual pack " + e.toString());
      throw new OperationFailedException("Error while fetching product data from fynd");
    }
  }
}
