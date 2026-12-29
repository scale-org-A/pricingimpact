package com.jio.dms.pricing.platform.orchestrator;

import com.jio.dms.pricing.ajio.processor.AjioPriceImpactCalculationProcessor;
import com.jio.dms.pricing.platform.ingestor.dto.ProcessPriceDTO;
import com.jio.dms.pricing.platform.model.PricingDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AjioRetailerProcessImpactPriceOrchestrator implements BaseOrchestrator<ProcessPriceDTO, Boolean> {

  private static final Logger logger = LoggerFactory.getLogger(AjioRetailerProcessImpactPriceOrchestrator.class.getName());

  private final AjioPriceImpactCalculationProcessor ajioPriceImpactCalculationProcessor;

  @Override
  public Boolean mediate(ProcessPriceDTO data) {
    ajioPriceImpactCalculationProcessor.process(
            PricingDTO.builder()
                    .sheetId(data.getSheetId())
                    .jioCode(data.getJioCode())
                    .ruleId(data.getRuleId())
                    .build()
    );
    logger.atInfo().addKeyValue("jioCode", data.getJioCode()).log("Price computation for retailer is done " + data.getJioCode());
    return true;
  }

  @Override
  public String getType() {
    return "AjioRetailerProcessImpactPriceOrchestrator";
  }
}
