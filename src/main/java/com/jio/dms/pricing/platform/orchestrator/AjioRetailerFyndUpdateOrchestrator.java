package com.jio.dms.pricing.platform.orchestrator;

import com.jio.dms.pricing.platform.dispatcher.BaseDispatcher;
import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.ingestor.dto.ProcessPriceDTO;
import com.jio.dms.pricing.platform.model.SearchDTO;
import com.jio.dms.pricing.platform.model.mapper.BaseMapper;
import com.jio.dms.pricing.platform.repository.PrecomputedDataRepository;
import com.jio.dms.pricing.platform.repository.ProductPriceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AjioRetailerFyndUpdateOrchestrator implements BaseOrchestrator<ProcessPriceDTO, Boolean> {

  private static final Logger logger = LoggerFactory.getLogger(AjioDistProcessPriceOrchestrator.class.getName());

  @Autowired
  private BaseMapper<ProcessPriceDTO, SearchDTO> vmsPricingDTOSearchDTOMapper;

  @Autowired
  @Qualifier("ajioFyndSearchDispatcher")
  private BaseDispatcher<SearchDTO, Boolean> ajioFyndSearchDispatcher;
  @Autowired
  private PrecomputedDataRepository precomputedDataRepository;
  @Autowired
  private ProductPriceRepository productPriceRepository;

  @Override
  public Boolean mediate(ProcessPriceDTO data) {

    SearchDTO search = vmsPricingDTOSearchDTOMapper.mapTo(data);
    if (search != null) {
      try {
        if(precomputedDataRepository.findFirstByJioCodeAndTenant(search.getJioCode(), Tenant.AJIO_B2B).isPresent() && productPriceRepository.findByJioCode(search.getJioCode()).isPresent()) {
          ajioFyndSearchDispatcher.dispatch(search);
          logger.atInfo()
              .addKeyValue("jiocode", data.getJioCode())
              .log("Acknowledgement given: Data push to fynd for jiocode" + data.getJioCode());
          logger.atInfo().addKeyValue("jiocode", data.getJioCode()).log("Price update for retailer is done " + data.getJioCode());
        }else{
          logger.atInfo()
              .addKeyValue("jiocode", data.getJioCode())
              .log("Acknowledgement given: Data push to fynd for jiocode - data not present either in precomputed or product price");
        }
      } catch (OperationFailedException e) {
        logger.atError()
          .addKeyValue("data", data)
          .log("Error while consuming data for fynd push for data", e);
        return false;
      }
    }
    return true;
  }

  @Override
  public String getType() {
    return "AjioRetailerFyndUpdateOrchestrator";
  }
}
