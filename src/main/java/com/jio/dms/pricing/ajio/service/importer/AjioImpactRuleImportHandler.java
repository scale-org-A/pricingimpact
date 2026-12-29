package com.jio.dms.pricing.ajio.service.importer;

import com.jio.dms.pricing.ajio.service.dto.RulesExcelDTO;
import com.jio.dms.pricing.platform.enums.*;
import com.jio.dms.pricing.platform.importOrchestrator.BaseImportOrchestrator;
import com.jio.dms.pricing.platform.ingestor.ProcessPriceImpactProducer;
import com.jio.dms.pricing.platform.ingestor.dto.ProcessPriceDTO;
import com.jio.dms.pricing.platform.repository.CustomBrandMappingRepository;
import com.jio.dms.pricing.platform.repository.CustomProductsRepository;
import com.jio.dms.pricing.platform.repository.ImpactPromotionRulesRepository;
import com.jio.dms.pricing.platform.repository.model.*;
import com.jio.dms.pricing.platform.util.CommonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Component
@Slf4j
@RequiredArgsConstructor
public class AjioImpactRuleImportHandler<T extends MultipartFile, E extends ExcelFileExtension> extends CommonAjioRuleImportHandler<T, E>
    implements BaseImportOrchestrator<T, E> {
  private final ImpactPromotionRulesRepository impactPromotionRulesRepository;
  public final FileUploadType getFileUploadType() {
    return FileUploadType.B2B_RULES_IMPACT_UPLOAD;
  }
  private final CustomBrandMappingRepository brandMappingRepository;
  private final CustomProductsRepository productsRepository;
  private final ProcessPriceImpactProducer processPriceImpactProducer;

    @Override
    public void createPromotionRules(RulesExcelDTO dto, String requestedBy, FileDataRequestLog fdrl) {
      try{
        Set<String> serviceabilityValue = getServiceabilityValue(dto);
        long epochStart = CommonUtil.parseDateOrDefault(dto.getStartDate(), System.currentTimeMillis());
        long epochEnd = CommonUtil.parseDateOrDefault(dto.getEndDate(), System.currentTimeMillis() + TWO_YEARS);


        ImpactPromotionRules rules =
                ImpactPromotionRules.builder()
                        .l2(allOrCategory(dto.getL2()))
                        .l1(allOrCategory(dto.getL1()))
                        .l3(allOrCategory(dto.getL3()))
                        .style(dto.getStyle())
                        .brand(dto.getBrand())
                        .serviceabilityLevel(dto.getServiceabilityLevel())
                        .serviceabilityValue(serviceabilityValue)
                        .startDate(epochStart)
                        .endDate(epochEnd)
                        .updatedTime(System.currentTimeMillis())
                        .active(false)
                        .ruleCreatedBy(requestedBy)
                        .value(CommonUtil.isNullOrBlank(dto.getMarkUpDown()) ? 0.0 :
                                Double.valueOf(
                                        dto.getMarkUpDown().charAt(dto.getMarkUpDown().length() - 1) == '%'
                                                ? dto.getMarkUpDown().substring(0, dto.getMarkUpDown().length() - 1)
                                                : dto.getMarkUpDown()
                                ))
                        .userGroup(dto.getUserGroupType())
                        .promotionType("MarkupMarkDownRulesPercentage")
                        .tenant(Tenant.AJIO_B2B)
                        .sheetId(fdrl.getShortCode())
                        .build();
        impactPromotionRulesRepository.save(rules);

        processRules(rules);
      }
      catch (Exception e){
        log.error("exception occurred while processing this rule for impact analysis " + dto +  e.getMessage());
        AuditInfo auditInfo = new AuditInfo(Tenant.AJIO_B2B.toString(), fdrl.getShortCode(), null, null, null, AuditSheetStatus.RuleProcessingFailed, e.getMessage(), dto);
        auditInfoRepository.save(auditInfo);
      }

  }

  private void processRules(ImpactPromotionRules rule) {
    String brandName = null;
    if (!CommonUtil.isNullOrBlank(rule.getBrand())) {
      Optional<BrandMapping> brand = brandMappingRepository.findByBrandUID(rule.getBrand());
      if (brand.isPresent())
        brandName = brand.get().getBrandName();
    }
    final int pageLimit = 1000;
    int pageNumber = 0;
    Pageable pageable = PageRequest.of(pageNumber, pageLimit);
    Page<Products> page = getProductsByStyleCodeBrandL1L2L3Pageable(rule.getStyle(), brandName
        , rule.getL1(), rule.getL2(), rule.getL3(), pageable);
    while (page.hasNext()) {
      processBatch(page.getContent(), rule);
      pageable = PageRequest.of(++pageNumber, pageLimit);
      page = getProductsByStyleCodeBrandL1L2L3Pageable(
          rule.getStyle(),
          brandName,
          rule.getL1(),
          rule.getL2(),
          rule.getL3(),
          pageable
      );
    }
    processBatch(page.getContent(), rule);
  }

  private Page<Products> getProductsByStyleCodeBrandL1L2L3Pageable(
      String styleCode, String brand, String l1, String l2, String l3, Pageable pageable) {
    return productsRepository.getProductsByStyleCodeBrandL1L2L3Pageable(
        l1, l2, l3, brand, styleCode, pageable
    );
  }

  private void processBatch(List<Products> products, ImpactPromotionRules rule) {
      AuditInfo auditInfo = null;
      JioCodeAuditInfo jioCodeAuditInfo = null;
      String tenant = Tenant.AJIO_B2B.toString();
    for (Products p : products) {
      String jioCode = p.getJioCode();
      try {
        processPriceImpactProducer.sendMessage(
                ProcessPriceDTO.builder()
                        .jioCode(jioCode)
                        .tenant(tenant)
                        .sheetId(rule.getSheetId())
                        .ruleId(rule.getId())
                        .build(),
                String.valueOf(System.currentTimeMillis())
        );
        jioCodeAuditInfo = new JioCodeAuditInfo(p.getBrand(), AuditJioCodeState.PushedToKafka, null);
      } catch (Exception e) {
        logger.atError()
            .addKeyValue("jiocode", jioCode)
            .log("Could not compute impact price for jioCode", e);
        jioCodeAuditInfo = new JioCodeAuditInfo(p.getBrand(), AuditJioCodeState.UnableToPushtoKafka, e.getMessage());
      }
      auditInfo = new AuditInfo(tenant, rule.getSheetId(), rule.getId(), jioCode, jioCodeAuditInfo, null, null, null);
      auditInfoRepository.save(auditInfo);
    }
  }

    @Override
    String getBeanType() {
        return "AjioImpactRuleImportHandler";
    }
}
