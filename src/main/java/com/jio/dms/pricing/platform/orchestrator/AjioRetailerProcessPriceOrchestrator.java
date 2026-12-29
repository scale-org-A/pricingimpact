package com.jio.dms.pricing.platform.orchestrator;

import com.jio.dms.pricing.ajio.processor.AjioPriceCalculationProcessor;
import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.ingestor.FyndProducer;
import com.jio.dms.pricing.platform.ingestor.ProcessPriceProducer;
import com.jio.dms.pricing.platform.ingestor.RulesMetaProducer;
import com.jio.dms.pricing.platform.ingestor.dto.ProcessPriceDTO;
import com.jio.dms.pricing.platform.model.PricingDTO;
import com.jio.dms.pricing.platform.repository.PrecomputedDataRepository;
import com.jio.dms.pricing.platform.repository.model.PrecomputedData;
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
public class AjioRetailerProcessPriceOrchestrator implements BaseOrchestrator<ProcessPriceDTO, Boolean> {

  private static final Logger logger = LoggerFactory.getLogger(AjioRetailerProcessPriceOrchestrator.class.getName());
  private final PrecomputedDataRepository precomputedDataRepository;
  @Autowired
  private ProcessPriceProducer processPriceProducer;
  @Autowired
  private FyndProducer fyndProducer;
  @Autowired
  private RulesMetaProducer rulesMetaProducer;
  @Autowired
  private AjioPriceCalculationProcessor ajioPriceCalculationProcessor;

  @Override
  public Boolean mediate(ProcessPriceDTO data) {
    ajioPriceCalculationProcessor.process(PricingDTO.builder().jioCode(data.getJioCode()).build());
    // TODO: Pass coRelationId in context and save to db along with precomputedData in the service layer
    Optional<PrecomputedData> optionalPrecomputedData = precomputedDataRepository.findFirstByJioCodeAndTenant(data.getJioCode(), Tenant.AJIO_B2B);
    optionalPrecomputedData.ifPresent(entity -> {
      entity.setCoRelationId(data.getCoRelationId());
      precomputedDataRepository.save(entity);
    });
//    fyndProducer.sendMessage(data, String.valueOf(System.currentTimeMillis()));
//    rulesMetaProducer.sendMessage(data, String.valueOf(System.currentTimeMillis()));

    logger.atInfo().addKeyValue("jiocode", data.getJioCode()).log("Price computation for retailer is done " + data.getJioCode());
    return true;

//    logger.atInfo()
//      .addKeyValue("message", message)
//      .log("Sending message to fynd kafka");
  }

  @Override
  public String getType() {
    return "AjioRetailerProcessPriceOrchestrator";
  }
}
