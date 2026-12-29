package com.jio.dms.pricing.ajio.processor;

import com.jio.dms.pricing.ajio.constant.CommonConstant;
import com.jio.dms.pricing.ajio.repository.PackVariantRepository;
import com.jio.dms.pricing.ajio.repository.model.PackVariant;
import com.jio.dms.pricing.platform.enums.FileProcessingStatus;
import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.ingestor.ProcessPriceProducer;
import com.jio.dms.pricing.platform.ingestor.dto.ProcessPriceDTO;
import com.jio.dms.pricing.platform.repository.*;
import com.jio.dms.pricing.platform.repository.dto.RuleAudit;
import com.jio.dms.pricing.platform.repository.dto.RuleParametersDTO;
import com.jio.dms.pricing.platform.repository.model.*;
import com.jio.dms.pricing.platform.service.ProductService;
import com.jio.dms.pricing.platform.util.CommonUtil;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class RecomputePriceOnNewRulesProcessor {

  private static final Logger logger = LoggerFactory.getLogger(RecomputePriceOnNewRulesProcessor.class.getName());
  private final CustomBrandMappingRepository brandMappingRepository;
  private CustomProductsRepository productsRepository;
  private FileDataRequestLogRepository fileDataRequestLogRepository;
  @Autowired
  private ProcessPriceProducer processPriceProducer;

  @Autowired
  private RuleAuditLogRepository ruleAuditLogRepository;
  @Autowired
  private PackVariantRepository packVariantRepository;
  @Autowired
  private ProductService productService;


  @Autowired
  private RuleProcessAuditRepository ruleProcessAuditRepository;

  public void processRules(FileDataRequestLog fdrl)
    throws OperationFailedException {
    try {
      logger.atInfo()
        .log("RecomputePriceOnNewRulesOrExpiry : Calculating Price");
      fdrl.setStatus(FileProcessingStatus.COMPLETED);
      fileDataRequestLogRepository.save(fdrl);
    } catch (Exception e) {
      fdrl.setStatus(FileProcessingStatus.ERROR);
      fileDataRequestLogRepository.save(fdrl);
      logger.atError()
        .log("Unexpected Exception occured while getting price for jiocodes. Exception details are as below", e);
      throw new OperationFailedException(
        "Failed to fetch prices for the jiocode. " + e.getMessage());
    }
  }

  private void processBatch(List<String> jioCodes, String coRelationId, PromotionRules rule, int batchNo, Boolean isPorticoRule) {
    for (String jioCode : jioCodes) {
      String tenant = Tenant.AJIO_B2B.toString();
      if (CommonUtil.isPresent(rule.getTenant().toString())) {
        tenant = rule.getTenant().toString();
      }

//      String productTenant = p.getTenant().getTenantName();
//      String ruleTenant = "";
//      if (CommonUtil.isPresent(rule.getTenant().toString())) {
//        ruleTenant = rule.getTenant().toString();
//      }
//      if(!ruleTenant.equalsIgnoreCase(productTenant))
//        continue;

      try {
        logger.atInfo()
          .addKeyValue("jiocode", jioCode)
          .log("RecomputePriceOnNewRulesOrExpiry : Calculating Price for jiocode");
        processPriceProducer.sendMessage(
                ProcessPriceDTO.builder()
                        .jioCode(jioCode)
                        .tenant(tenant)
                        .isPorticoRule(isPorticoRule)
                        .build(),
                coRelationId
        );

      } catch (Exception e) {
        logger.atError()
          .addKeyValue("jiocode", jioCode)
          .log("Could not Process the price for jioCode", e);
      }
    }
    RulesAuditLog ral = RulesAuditLog.builder().build();
    ral.setUserGroup(rule.getUserGroup());
    ral.setAdditionalScheme(rule.getAdditionalScheme());
    ral.setRetailerMargin(rule.getRetailerMargin());
    ral.setFinalDistributorMargin(rule.getFinalDistributorMargin());
    ral.setRuleId(rule.getId());
    ral.setStyle(rule.getStyle());
    ral.setMarkUpDown(rule.getValue());
    ral.setRuleRanAt(System.currentTimeMillis());
    ral.setBatch(batchNo);
    try {
      List<RuleParametersDTO> categories = new ArrayList<>();
      if (rule.getL1() != null)
        categories.add(RuleParametersDTO.builder().name(rule.getL1()).level(CommonConstant.L1).build());
      if (rule.getL2() != null)
        categories.add(RuleParametersDTO.builder().name(rule.getL2()).level(CommonConstant.L2).build());
      if (rule.getL3() != null)
        categories.add(RuleParametersDTO.builder().name(rule.getL3()).level(CommonConstant.L3).build());
      List<RuleParametersDTO> brands = new ArrayList<>();
      Optional<BrandMapping> brandDetails =
        brandMappingRepository.findByBrandUID(rule.getBrand());
      if (rule.getBrand() != null)
        brands.add(RuleParametersDTO.builder().id(rule.getBrand())
          .name(brandDetails.isPresent() ? brandDetails.get().getBrandName() : "")
          .build());
      ral.setCategories(categories);
      ral.setBrands(brands);
      ral.setJioCodes(jioCodes);
      ruleAuditLogRepository.save(ral);
    } catch (Exception e) {
      ral.setError("Some error occurred." + e.getMessage());
      ruleAuditLogRepository.save(ral);
      logger.atError()
        .log("Error occurred", e);
    }
  }

  public void reComputePriceForRulesCron(Set<PromotionRules> rules) throws OperationFailedException {
    try {
      String coRelationId = String.valueOf(System.currentTimeMillis());
      for (PromotionRules rule : rules) {
        if (CommonUtil.isPorticoRule(rule)) {
          List<PackVariant> packVariants = packVariantRepository.findByVariantJioCode(rule.getArticleId());
          List<String> jioCodes = packVariants.stream().map(PackVariant::getPackJioCode).filter(productService::isVirtualByPackJioCode).collect(Collectors.toList());
          if (!jioCodes.isEmpty()) {
            jioCodes.add(rule.getArticleId());
          }
          processBatch(jioCodes, coRelationId, rule, 0, true);
        } else {
          String brandName = null;
          if (!CommonUtil.isNullOrBlank(rule.getBrand())) {
            Optional<BrandMapping> brand = brandMappingRepository.findByBrandUID(rule.getBrand());
            if (brand.isPresent())
              brandName = brand.get().getBrandName();
          }
          final int pageLimit = 1000;
          int pageNumber = 0;
          int batchNo = 0;
          Pageable pageable = PageRequest.of(pageNumber, pageLimit);
          Page<Products> page = getProductsByStyleCodeBrandL1L2L3Pageable(rule.getStyle(), brandName
                  , rule.getL1(), rule.getL2(), rule.getL3(), pageable);
          while (page.hasNext()) {
            List<String> jioCodes = page.getContent().stream().map(Products::getJioCode).collect(Collectors.toList());
            processBatch(jioCodes, coRelationId, rule, ++batchNo, false);
            pageable = PageRequest.of(++pageNumber, pageLimit);
            page = getProductsByStyleCodeBrandL1L2L3Pageable(rule.getStyle(), brandName
                    , rule.getL1(), rule.getL2(), rule.getL3(), pageable);
          }
          List<String> jioCodes = page.getContent().stream().map(Products::getJioCode).collect(Collectors.toList());
          processBatch(jioCodes, coRelationId, rule, ++batchNo, false);
        }
      }
    } catch (Exception e) {
      logger.atError()
        .log("Unexpected Exception occured while getting price for jiocodes", e);
      throw new OperationFailedException(
        "Failed to fetch prices for the jiocode. " + e.getMessage());
    }
  }


  private Page<Products> getProductsByStyleCodeBrandL1L2L3Pageable(
    String styleCode, String brand, String l1, String l2, String l3, Pageable pageable) {
    return productsRepository.getProductsByStyleCodeBrandL1L2L3Pageable(
      l1, l2, l3, brand, styleCode, pageable
    );
  }


  public void reComputePriceForTdChanges(Set<String> products) throws OperationFailedException {
    try {
      String coRelationId = String.valueOf(System.currentTimeMillis());
      RuleProcessAudit audit = RuleProcessAudit.builder()
        .source(com.jio.dms.pricing.platform.constant.CommonConstant.ACTION_TD_CRON)
        .processingStartTime(System.currentTimeMillis()).build();
      List<RuleAudit> affectedRecords = new ArrayList<>();

      for (String jioCode : products) {
        RuleAudit affectedRecord = RuleAudit.builder().jioCode(jioCode).build();
        affectedRecord.setPriceProcessed(true);
        try {
          logger.atInfo()
            .addKeyValue("jiocode", jioCode)
            .log("TD Cron : Calculating Price for jiocode");
          processPriceProducer.sendMessage(
            ProcessPriceDTO.builder()
              .jioCode(jioCode)
              .tenant(Tenant.AJIO_B2B.toString())
              .build(),
            coRelationId
          );
        } catch (Exception e) {
          affectedRecord.setPriceProcessed(false);
          affectedRecord.setPushedToFynd(false);
          logger.atError()
            .addKeyValue("jiocode", jioCode)
            .log("Could not Process the price for jioCode", e);
          continue;
        }
        affectedRecords.add(affectedRecord);
      }
      audit.setAffectedRecord(affectedRecords);
      audit.setProcessingEndTime(System.currentTimeMillis());
      ruleProcessAuditRepository.save(audit);
    } catch (Exception e) {
      logger.atError()
        .log("Unexpected Exception occured while getting price for jiocodes", e);
      throw new OperationFailedException(
        "Failed to fetch prices for the jiocode. " + e.getMessage());
    }
  }
}
