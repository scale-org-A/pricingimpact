package com.jio.dms.pricing.ajio.processor;

import com.jio.dms.pricing.ajio.util.PriceUtil;
import com.jio.dms.pricing.platform.enums.PriceStatus;
import com.jio.dms.pricing.platform.enums.ValueType;
import com.jio.dms.pricing.platform.handler.BaseHandler;
import com.jio.dms.pricing.platform.handler.external.ExternalClientHandler;
import com.jio.dms.pricing.platform.handler.external.taxengine.model.TaxEngineHsnRequest;
import com.jio.dms.pricing.platform.handler.external.taxengine.model.TaxEngineResponse;
import com.jio.dms.pricing.platform.model.CashDiscountDTO;
import com.jio.dms.pricing.platform.model.PricingDTO;
import com.jio.dms.pricing.platform.repository.*;
import com.jio.dms.pricing.platform.repository.dto.PriceForJioCodeDTO;
import com.jio.dms.pricing.platform.repository.model.PrecomputedData;
import com.jio.dms.pricing.platform.repository.model.Products;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;

@ContextConfiguration(classes = {AjioPriceCalculationProcessor.class})
@ExtendWith(SpringExtension.class)
class AjioPriceCalculationProcessorTest {
  @Autowired private AjioPriceCalculationProcessor ajioPriceCalculationProcessor;

  @MockBean private BaseHandler<CashDiscountDTO, CashDiscountDTO> baseHandler;

  @MockBean
  private ExternalClientHandler<List<TaxEngineHsnRequest>, List<TaxEngineResponse>>
      externalClientHandler;

  @MockBean private PrecomputedDataRepository precomputedDataRepository;

  @MockBean private PriceUtil priceUtil;

  @MockBean private ProductPriceRepository productPriceRepository;

  @MockBean private ProductsRepository productsRepository;

  @MockBean private PromotionRulesRepository promotionRulesRepository;

  @MockBean private PromotionalTradeDiscountRepository promotionalTradeDiscountRepository;

  @MockBean(name = "ruleEntryProcessor")
  private RuleEntryProcessor ruleEntryProcessor;

  @MockBean private StateMasterRepository stateMasterRepository;

  @MockBean(name = "tradeDiscountProcessor")
  private TradeDiscountProcessor tradeDiscountProcessor;

  @MockBean private BrandMappingRedisRepository brandMappingRepository;

  /** Method under test: {@link AjioPriceCalculationProcessor#process(PricingDTO)} */
  @Test
  void testProcess() {
    Optional<Products> emptyResult = Optional.empty();
    when(productsRepository.findFirstByJioCode(Mockito.<String>any())).thenReturn(emptyResult);
    PrecomputedData.PrecomputedDataBuilder builderResult = PrecomputedData.builder();
    PriceForJioCodeDTO.PriceForJioCodeDTOBuilder sellingPriceResult =
        PriceForJioCodeDTO.builder()
            .cashDiscount(10.0d)
            .cashDiscountType(ValueType.PERCENTAGE)
            .jioCode("Jio Code")
            .markUpMarkDown(10.0d)
            .markUpMarkDownType(ValueType.PERCENTAGE)
            .revisedWsp(10.0d)
            .sellingPrice(10.0d);
    PrecomputedData.PrecomputedDataBuilder jioCodeResult =
        builderResult
            .data(
                sellingPriceResult
                    .sellingPrices(new HashSet<>())
                    .tax(10.0d)
                    .taxType(ValueType.PERCENTAGE)
                    .tradeDiscount(10.0d)
                    .tradeDiscountType(ValueType.PERCENTAGE)
                    .userGroup("User Group")
                    .wsp(10.0d)
                    .build())
            .id("42")
            .jioCode("Jio Code");
    when(precomputedDataRepository.save(Mockito.<PrecomputedData>any()))
        .thenReturn(
            jioCodeResult
                .pushedAt(System.currentTimeMillis())
                .status(PriceStatus.SUCCESS)
                .build());
    PricingDTO data = mock(PricingDTO.class);
    when(data.getJioCode()).thenReturn("Jio Code");
    when(data.getVariantPackJioCode()).thenReturn("Variant Pack Jio Code");
    ajioPriceCalculationProcessor.process(data);
    verify(productsRepository).findFirstByJioCode(Mockito.<String>any());
    verify(precomputedDataRepository).save(Mockito.<PrecomputedData>any());
    verify(data).getJioCode();
    verify(data, atLeast(1)).getVariantPackJioCode();
  }
}
