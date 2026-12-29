package com.jio.dms.pricing.platform.orchestrator;

import com.jio.dms.pricing.ajio.processor.AjioDistPriceCalculationProcessor;
import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.ingestor.AjioDistPriceUpdateProducer;
import com.jio.dms.pricing.platform.ingestor.RulesMetaProducer;
import com.jio.dms.pricing.platform.ingestor.dto.ProcessPriceDTO;
import com.jio.dms.pricing.platform.model.PricingDTO;
import com.jio.dms.pricing.platform.repository.PrecomputedDataRepository;
import com.jio.dms.pricing.platform.repository.model.PrecomputedData;
import com.jio.dms.pricing.platform.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class AjioDistProcessPriceOrchestrator implements BaseOrchestrator<ProcessPriceDTO, Boolean> {

  private static final Logger logger = LoggerFactory.getLogger(AjioDistProcessPriceOrchestrator.class.getName());
  @Autowired
  private AjioDistPriceCalculationProcessor ajioDistPriceCalculationProcessor;
  @Autowired
  private RulesMetaProducer rulesMetaProducer;
  @Autowired
  private ProductService productService;
  @Autowired
  private AjioDistPriceUpdateProducer ajioDistPriceUpdateProducer;
  @Autowired
  private PrecomputedDataRepository precomputedDataRepository;

  @Override
  public Boolean mediate(ProcessPriceDTO data) {
    if (productService.isRRLEntity(data.getJioCode()) || productService.isVirtual(data.getJioCode())) {

      ajioDistPriceCalculationProcessor.process(PricingDTO.builder().jioCode(data.getJioCode()).isPorticoRule(data.getIsPorticoRule()).build());
      Optional<PrecomputedData> precomputedData = precomputedDataRepository.findFirstByJioCodeAndTenant(data.getJioCode(), Tenant.AJIO_DIST);
      if (precomputedData.isPresent()) {
        ajioDistPriceUpdateProducer.sendMessage(precomputedData.get(), String.valueOf(System.currentTimeMillis()));
      } else {
        logger.atError()
          .addKeyValue("jioCode", data.getJioCode())
          .log("Precomputed data not found for jiocode ", data.getJioCode());
      }
    }
    logger.atInfo().addKeyValue("jiocode", data.getJioCode()).log("Price computation for distributor is done " + data.getJioCode());
    return true;
  }

  @Override
  public String getType() {
    return "AjioDistProcessPriceOrchestrator";
  }
}
