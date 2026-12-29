package com.jio.dms.pricing.platform.orchestrator;

import com.fynd.dms.constants.CommonConstants;
import com.jio.dms.pricing.platform.dispatcher.BaseDispatcher;
import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.ingestor.dto.ProcessPriceDTO;
import com.jio.dms.pricing.platform.model.SearchDTO;
import com.jio.dms.pricing.platform.model.mapper.BaseMapper;
import com.jio.dms.pricing.platform.repository.PrecomputedDataRepository;
import com.jio.dms.pricing.platform.repository.ProductPriceRepository;
import com.jio.dms.pricing.platform.repository.ProductsRepository;
import com.jio.dms.pricing.platform.repository.model.PrecomputedData;
import com.jio.dms.pricing.platform.repository.model.ProductPrice;
import com.jio.dms.pricing.platform.repository.model.Products;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class AjioDistFyndUpdateOrchestrator implements BaseOrchestrator<ProcessPriceDTO, Boolean> {
  private static final Logger logger = LoggerFactory.getLogger(AjioDistFyndUpdateOrchestrator.class.getName());
  @Autowired
  ProductsRepository productsRepository;
  @Autowired
  private BaseMapper<ProcessPriceDTO, SearchDTO> vmsPricingDTOSearchDTOMapper;
  @Autowired
  @Qualifier("ajioDistFyndInventoryDispatcher")
  private BaseDispatcher<SearchDTO, Boolean> ajioDistFyndInventoryDispatcher;
  @Autowired
  @Qualifier("ajioDistFyndSearchDispatcher")
  private BaseDispatcher<SearchDTO, Boolean> ajioDistFyndSearchDispatcher;
  @Autowired
  private PrecomputedDataRepository precomputedDataRepository;
  @Autowired
  private ProductPriceRepository productPriceRepository;

  @Override
  public Boolean mediate(ProcessPriceDTO data) {
    SearchDTO search = vmsPricingDTOSearchDTOMapper.mapTo(data);
    if (search != null) {
      try {
        Optional<PrecomputedData> precomputedData = precomputedDataRepository.findFirstByJioCodeAndTenant(search.getJioCode(), Tenant.AJIO_DIST);
        Optional<ProductPrice> productPrice = productPriceRepository.findByJioCode(search.getJioCode());
        if (productPrice.isEmpty()) {
          Optional<Products> product = productsRepository.findByJioCodeAndTenant_TenantName(search.getJioCode(), CommonConstants.AJIO_DIST);
          if (product.isPresent()) {
            productPrice = productPriceRepository.findByJioCode(product.get().getPackJioCode());
          }
        }
        if (precomputedData.isPresent() && productPrice.isPresent()) {
          logger.atInfo()
              .addKeyValue("jiocode", data.getJioCode())
              .log("price update completed on inventory for jioCode " + data.getJioCode());

          ajioDistFyndSearchDispatcher.dispatch(search);
          logger.atInfo().addKeyValue("jiocode", data.getJioCode()).log("MRP Price update for distributor is done " + data.getJioCode());
          logger.atInfo()
              .addKeyValue("jiocode", data.getJioCode())
              .log("Acknowledgement given: Data push to fynd for jiocode");
        } else {
          logger.atInfo()
              .addKeyValue("jiocode", data.getJioCode())
              .log("Acknowledgement given: Data push to fynd for jiocode - data not present either in precomputed or product price " + data.getJioCode());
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
    return "AjioDistFyndUpdateOrchestrator";
  }
}
