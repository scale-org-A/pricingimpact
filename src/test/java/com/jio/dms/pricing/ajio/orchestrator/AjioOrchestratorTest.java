package com.jio.dms.pricing.ajio.orchestrator;

import com.jio.dms.pricing.ajio.model.AjioPricingDTO;
import com.jio.dms.pricing.ajio.model.VMSPricingDTO;
import com.jio.dms.pricing.ajio.repository.PackVariantRepository;
import com.jio.dms.pricing.platform.dispatcher.BaseDispatcher;
import com.jio.dms.pricing.platform.ingestor.ProcessPriceProducer;
import com.jio.dms.pricing.platform.model.PricingDTO;
import com.jio.dms.pricing.platform.model.SearchDTO;
import com.jio.dms.pricing.platform.model.mapper.BaseMapper;
import com.jio.dms.pricing.platform.processor.Processor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

@ContextConfiguration(classes = {AjioOrchestrator.class})
@ExtendWith(SpringExtension.class)
class AjioOrchestratorTest {
  @Autowired private AjioOrchestrator ajioOrchestrator;

  @MockBean private BaseDispatcher<SearchDTO, Boolean> baseDispatcher;

  @MockBean private BaseMapper<VMSPricingDTO, SearchDTO> baseMapper;

  @MockBean private PackVariantRepository packVariantRepository;

  @MockBean private Processor<VMSPricingDTO> processor;

  @MockBean private Processor<PricingDTO> processor2;

  @MockBean private ProcessPriceProducer processPriceProducer;

  /** Method under test: {@link AjioOrchestrator#mediate(AjioPricingDTO)} */
  @Test
  void testMediate() {
    assertTrue(ajioOrchestrator.mediate(null));
    assertTrue(ajioOrchestrator.mediate(mock(AjioPricingDTO.class)));
  }

  /** Method under test: {@link AjioOrchestrator#getType()} */
  @Test
  void testGetType() {
    Processor<VMSPricingDTO> vmsPriceDataProcessor = mock(Processor.class);
    Processor<VMSPricingDTO> vmsPackVariantDataProcessor = mock(Processor.class);
    Processor<PricingDTO> ajioPriceCalculationProcessor = mock(Processor.class);
    BaseDispatcher<SearchDTO, Boolean> ajioFyndSearchDispatcher = mock(BaseDispatcher.class);
    assertEquals(
        "AjioOrchestrator",
        (new AjioOrchestrator(
                vmsPriceDataProcessor,
                vmsPackVariantDataProcessor,
                ajioPriceCalculationProcessor,
//                ajioFyndSearchDispatcher,
//                new VMSPricingToSearchDTOMapper<>(
//                    mock(PrecomputedDataRepository.class), mock(PackVariantRepository.class)),
                mock(PackVariantRepository.class)))
            .getType());
  }
}
