package com.jio.dms.pricing.platform.orchestrator;

import com.jio.dms.pricing.ajio.processor.AjioDistImpactCalculationProcessor;
import com.jio.dms.pricing.platform.ingestor.dto.ProcessPriceDTO;
import com.jio.dms.pricing.platform.model.PricingDTO;
import com.jio.dms.pricing.platform.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AjioDistProcessImpactPriceOrchestrator implements BaseOrchestrator<ProcessPriceDTO, Boolean> {

  private static final Logger logger = LoggerFactory.getLogger(AjioDistProcessImpactPriceOrchestrator.class.getName());
  private final AjioDistImpactCalculationProcessor ajioDistImpactCalculationProcessor;
  private final ProductService productService;

  @Override
  public Boolean mediate(ProcessPriceDTO data) {
    if (productService.isRRLEntity(data.getJioCode()) || productService.isVirtual(data.getJioCode())) {
      ajioDistImpactCalculationProcessor.process(PricingDTO.builder().sheetId(data.getSheetId()).jioCode(data.getJioCode()).ruleId(data.getRuleId()).isPorticoRule(data.getIsPorticoRule()).build());
    }

    logger.atInfo().addKeyValue("jiocode", data.getJioCode()).log("Price computation for distributor is done " + data.getJioCode());
    return true;
  }

  @Override
  public String getType() {
    return "AjioDistProcessImpactPriceOrchestrator";
  }
}
