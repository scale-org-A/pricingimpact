package com.jio.dms.pricing.ajio.service.importer;

import com.jio.dms.pricing.ajio.service.dto.RulesExcelDTO;
import com.jio.dms.pricing.platform.enums.ExcelFileExtension;
import com.jio.dms.pricing.platform.enums.FileUploadType;
import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.importOrchestrator.BaseImportOrchestrator;
import com.jio.dms.pricing.platform.repository.PromotionRulesRepository;
import com.jio.dms.pricing.platform.repository.model.FileDataRequestLog;
import com.jio.dms.pricing.platform.repository.model.PromotionRules;
import com.jio.dms.pricing.platform.util.CommonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class AjioRuleImportHandler<T extends MultipartFile, E extends ExcelFileExtension> extends CommonAjioRuleImportHandler<T, E>
  implements BaseImportOrchestrator<T, E> {

  @Autowired
  private PromotionRulesRepository promotionRulesRepository;

  @Override
  public FileUploadType getFileUploadType() {
    return FileUploadType.RULES_UPLOAD;
  }
  @Override
  void createPromotionRules(RulesExcelDTO dto, String requestedBy, FileDataRequestLog fdrl) {
    Set<String> serviceabilityValue = getServiceabilityValue(dto);
    long epochStart = CommonUtil.parseDateOrDefault(dto.getStartDate(), System.currentTimeMillis());
    long epochEnd = CommonUtil.parseDateOrDefault(dto.getEndDate(), System.currentTimeMillis() + TWO_YEARS);


    PromotionRules rules =
      PromotionRules.builder()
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
        .userGroup(CommonUtil.convertToSnakeCase(dto.getUserGroupType().toUpperCase()))
        .promotionType("MarkupMarkDownRulesPercentage")
        .tenant(Tenant.AJIO_B2B)
        .build();
    promotionRulesRepository.save(rules);
  }

  @Override
  String getBeanType() {
    return "AjioRuleImportHandler";
  }

}
