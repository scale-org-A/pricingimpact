package com.jio.dms.pricing.ajio.processor;

import com.jio.dms.pricing.ajio.model.TradeDiscountDTO;
import com.jio.dms.pricing.ajio.util.PriceUtil;
import com.jio.dms.pricing.platform.enums.PriceStatus;
import com.jio.dms.pricing.platform.enums.ValueType;
import com.jio.dms.pricing.platform.handler.BaseHandler;
import com.jio.dms.pricing.platform.handler.external.ExternalClientHandler;
import com.jio.dms.pricing.platform.handler.external.taxengine.model.TaxEngineHsnRequest;
import com.jio.dms.pricing.platform.handler.external.taxengine.model.TaxEngineResponse;
import com.jio.dms.pricing.platform.handler.external.taxengine.model.TaxEngineResponseDTO;
import com.jio.dms.pricing.platform.model.CashDiscountDTO;
import com.jio.dms.pricing.platform.repository.*;
import com.jio.dms.pricing.platform.repository.dto.SellingPriceDTO;
import com.jio.dms.pricing.platform.repository.model.Attributes;
import com.jio.dms.pricing.platform.repository.model.Discount;
import com.jio.dms.pricing.platform.repository.model.TradeDiscount;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ContextConfiguration(classes = {TradeDiscountProcessor.class})
@ExtendWith(SpringExtension.class)
class TradeDiscountProcessorTest {
  @MockBean private PriceUtil priceUtil;

  @Autowired private TradeDiscountProcessor tradeDiscountProcessor;

  /** Method under test: {@link TradeDiscountProcessor#process(TradeDiscountDTO)} */
  @Test
  void testProcess() {
    doNothing()
        .when(priceUtil)
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any());
    TradeDiscountDTO.TradeDiscountDTOBuilder builderResult = TradeDiscountDTO.builder();
    ProductsRepository productsRepository = mock(ProductsRepository.class);
    CustomBrandMappingRepository brandMappingRepository = mock(CustomBrandMappingRepository.class);
    PrecomputedDataRepository precomputedDataRepository = mock(PrecomputedDataRepository.class);
    PromotionRulesRepository promotionRulesRepository = mock(PromotionRulesRepository.class);
    ProductPriceRepository productPriceRepository = mock(ProductPriceRepository.class);
    PromotionalTradeDiscountRepository promotionalTradeDiscountRepository =
        mock(PromotionalTradeDiscountRepository.class);
    ExternalClientHandler<List<TaxEngineHsnRequest>, List<TaxEngineResponse>>
        taxEngineClientHandler = mock(ExternalClientHandler.class);
    BaseHandler<CashDiscountDTO, CashDiscountDTO> cashDiscountHandler = mock(BaseHandler.class);
    StateMasterRepository stateMasterRepository = mock(StateMasterRepository.class);
    RuleEntryProcessor ruleEntryProcessor = new RuleEntryProcessor();
    TradeDiscountDTO.TradeDiscountDTOBuilder baseTradeDiscountResult =
        builderResult
            .ajioPriceCalculationProcessor(
                new AjioPriceCalculationProcessor(
                        brandMappingRepository,
                    productsRepository,
                    precomputedDataRepository,
                    promotionRulesRepository,
                    productPriceRepository,
                    promotionalTradeDiscountRepository,
                    taxEngineClientHandler,
                    cashDiscountHandler,
                    stateMasterRepository,
                    ruleEntryProcessor,
                    tradeDiscountProcessor,
                    priceUtil))
            .baseTradeDiscount(10.0d);
    TradeDiscount.TradeDiscountBuilder builderResult2 = TradeDiscount.builder();
    Attributes.AttributesBuilder builderResult3 = Attributes.builder();
    TradeDiscount.TradeDiscountBuilder attributesResult =
        builderResult2.attributes(builderResult3.states(new HashSet<>()).build());
    TradeDiscount.TradeDiscountBuilder endDateResult =
        attributesResult.endDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    TradeDiscount.TradeDiscountBuilder startDateResult =
        endDateResult.startDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    TradeDiscountDTO.TradeDiscountDTOBuilder discountResult =
        baseTradeDiscountResult.discount(
            startDateResult.value(Discount.builder().type("Type").value(10.0d).build()).build());
    TradeDiscountDTO.TradeDiscountDTOBuilder processedStatesResult =
        discountResult.processedStates(new HashSet<>());
    SellingPriceDTO.SellingPriceDTOBuilder builderResult4 = SellingPriceDTO.builder();
    SellingPriceDTO.SellingPriceDTOBuilder merchantCohortResult =
        builderResult4
            .appliedRules(new HashSet<>())
            .cashDiscount(10.0d)
            .cashDiscountType(ValueType.PERCENTAGE)
            .jioCode("Jio Code")
            .markUpMarkDown(10.0d)
            .markUpMarkDownType(ValueType.PERCENTAGE)
            .merchantCohort("Merchant Cohort");
    SellingPriceDTO.SellingPriceDTOBuilder sellingPriceResult =
        merchantCohortResult.pincode(new HashSet<>()).revisedWsp(10.0d).sellingPrice(10.0d);
    SellingPriceDTO.SellingPriceDTOBuilder tradeDiscountTypeResult =
        sellingPriceResult
            .state(new HashSet<>())
            .status(PriceStatus.SUCCESS)
            .tax(10.0d)
            .taxType(ValueType.PERCENTAGE)
            .tradeDiscount(10.0d)
            .tradeDiscountType(ValueType.PERCENTAGE);
    TradeDiscountDTO.TradeDiscountDTOBuilder sellingPriceDTOResult =
        processedStatesResult.sellingPriceDTO(
            tradeDiscountTypeResult
                .updatedTime(System.currentTimeMillis())
                .userGroup("User Group")
                .wsp(10.0d)
                .build());
    TradeDiscountDTO.TradeDiscountDTOBuilder sellingPriceDTOSResult =
        sellingPriceDTOResult.sellingPriceDTOS(new HashSet<>());
    TradeDiscountDTO data = sellingPriceDTOSResult.stateCodes(new HashSet<>()).build();
    tradeDiscountProcessor.process(data);
    verify(priceUtil)
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any()
        );
    assertTrue(data.getProcessedStates().isEmpty());
  }

  /** Method under test: {@link TradeDiscountProcessor#process(TradeDiscountDTO)} */
  @Test
  void testProcess2() {
    doNothing()
        .when(priceUtil)
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any()
        );

    HashSet<String> appliedRules = new HashSet<>();
    appliedRules.add("foo");
    SellingPriceDTO.SellingPriceDTOBuilder merchantCohortResult =
        SellingPriceDTO.builder()
            .appliedRules(appliedRules)
            .cashDiscount(10.0d)
            .cashDiscountType(ValueType.PERCENTAGE)
            .jioCode("Jio Code")
            .markUpMarkDown(10.0d)
            .markUpMarkDownType(ValueType.PERCENTAGE)
            .merchantCohort("Merchant Cohort");
    SellingPriceDTO.SellingPriceDTOBuilder sellingPriceResult =
        merchantCohortResult.pincode(new HashSet<>()).revisedWsp(10.0d).sellingPrice(10.0d);
    SellingPriceDTO.SellingPriceDTOBuilder tradeDiscountTypeResult =
        sellingPriceResult
            .state(new HashSet<>())
            .status(PriceStatus.SUCCESS)
            .tax(10.0d)
            .taxType(ValueType.PERCENTAGE)
            .tradeDiscount(10.0d)
            .tradeDiscountType(ValueType.PERCENTAGE);
    SellingPriceDTO sellingPriceDTO =
        tradeDiscountTypeResult.updatedTime(System.currentTimeMillis()).userGroup("User Group").wsp(10.0d).build();
    TradeDiscountDTO.TradeDiscountDTOBuilder builderResult = TradeDiscountDTO.builder();
    ProductsRepository productsRepository = mock(ProductsRepository.class);
    CustomBrandMappingRepository brandMappingRepository = mock(CustomBrandMappingRepository.class);
    PrecomputedDataRepository precomputedDataRepository = mock(PrecomputedDataRepository.class);
    PromotionRulesRepository promotionRulesRepository = mock(PromotionRulesRepository.class);
    ProductPriceRepository productPriceRepository = mock(ProductPriceRepository.class);
    PromotionalTradeDiscountRepository promotionalTradeDiscountRepository =
        mock(PromotionalTradeDiscountRepository.class);
    ExternalClientHandler<List<TaxEngineHsnRequest>, List<TaxEngineResponseDTO>>
        taxEngineClientHandler = mock(ExternalClientHandler.class);
    BaseHandler<CashDiscountDTO, CashDiscountDTO> cashDiscountHandler = mock(BaseHandler.class);
    StateMasterRepository stateMasterRepository = mock(StateMasterRepository.class);
    RuleEntryProcessor ruleEntryProcessor = new RuleEntryProcessor();
    TradeDiscountDTO.TradeDiscountDTOBuilder baseTradeDiscountResult =
        builderResult
            .ajioPriceCalculationProcessor(
                new AjioPriceCalculationProcessor(
                        brandMappingRepository,
                    productsRepository,
                    precomputedDataRepository,
                    promotionRulesRepository,
                    productPriceRepository,
                    promotionalTradeDiscountRepository,
                    taxEngineClientHandler,
                    cashDiscountHandler,
                    stateMasterRepository,
                    ruleEntryProcessor,
                    tradeDiscountProcessor,
                    priceUtil))
            .baseTradeDiscount(10.0d);
    TradeDiscount.TradeDiscountBuilder builderResult2 = TradeDiscount.builder();
    Attributes.AttributesBuilder builderResult3 = Attributes.builder();
    TradeDiscount.TradeDiscountBuilder attributesResult =
        builderResult2.attributes(builderResult3.states(new HashSet<>()).build());
    TradeDiscount.TradeDiscountBuilder endDateResult =
        attributesResult.endDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    TradeDiscount.TradeDiscountBuilder startDateResult =
        endDateResult.startDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    TradeDiscountDTO.TradeDiscountDTOBuilder discountResult =
        baseTradeDiscountResult.discount(
            startDateResult.value(Discount.builder().type("Type").value(10.0d).build()).build());
    TradeDiscountDTO.TradeDiscountDTOBuilder sellingPriceDTOResult =
        discountResult.processedStates(new HashSet<>()).sellingPriceDTO(sellingPriceDTO);
    TradeDiscountDTO.TradeDiscountDTOBuilder sellingPriceDTOSResult =
        sellingPriceDTOResult.sellingPriceDTOS(new HashSet<>());
    TradeDiscountDTO data = sellingPriceDTOSResult.stateCodes(new HashSet<>()).build();
    tradeDiscountProcessor.process(data);
    verify(priceUtil, atLeast(1))
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any()
        );
    assertTrue(data.getProcessedStates().isEmpty());
  }

  /** Method under test: {@link TradeDiscountProcessor#process(TradeDiscountDTO)} */
  @Test
  void testProcess3() {
    doNothing()
        .when(priceUtil)
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any()
        );

    HashSet<String> state = new HashSet<>();
    state.add("foo");
    SellingPriceDTO.SellingPriceDTOBuilder builderResult = SellingPriceDTO.builder();
    SellingPriceDTO.SellingPriceDTOBuilder merchantCohortResult =
        builderResult
            .appliedRules(new HashSet<>())
            .cashDiscount(10.0d)
            .cashDiscountType(ValueType.PERCENTAGE)
            .jioCode("Jio Code")
            .markUpMarkDown(10.0d)
            .markUpMarkDownType(ValueType.PERCENTAGE)
            .merchantCohort("Merchant Cohort");
    SellingPriceDTO.SellingPriceDTOBuilder tradeDiscountTypeResult =
        merchantCohortResult
            .pincode(new HashSet<>())
            .revisedWsp(10.0d)
            .sellingPrice(10.0d)
            .state(state)
            .status(PriceStatus.SUCCESS)
            .tax(10.0d)
            .taxType(ValueType.PERCENTAGE)
            .tradeDiscount(10.0d)
            .tradeDiscountType(ValueType.PERCENTAGE);
    SellingPriceDTO sellingPriceDTO =
        tradeDiscountTypeResult.updatedTime(System.currentTimeMillis()).userGroup("User Group").wsp(10.0d).build();
    TradeDiscountDTO.TradeDiscountDTOBuilder builderResult2 = TradeDiscountDTO.builder();
    ProductsRepository productsRepository = mock(ProductsRepository.class);
    CustomBrandMappingRepository brandMappingRepository = mock(CustomBrandMappingRepository.class);
    PrecomputedDataRepository precomputedDataRepository = mock(PrecomputedDataRepository.class);
    PromotionRulesRepository promotionRulesRepository = mock(PromotionRulesRepository.class);
    ProductPriceRepository productPriceRepository = mock(ProductPriceRepository.class);
    PromotionalTradeDiscountRepository promotionalTradeDiscountRepository =
        mock(PromotionalTradeDiscountRepository.class);
    ExternalClientHandler<List<TaxEngineHsnRequest>, List<TaxEngineResponseDTO>>
        taxEngineClientHandler = mock(ExternalClientHandler.class);
    BaseHandler<CashDiscountDTO, CashDiscountDTO> cashDiscountHandler = mock(BaseHandler.class);
    StateMasterRepository stateMasterRepository = mock(StateMasterRepository.class);
    RuleEntryProcessor ruleEntryProcessor = new RuleEntryProcessor();
    TradeDiscountDTO.TradeDiscountDTOBuilder baseTradeDiscountResult =
        builderResult2
            .ajioPriceCalculationProcessor(
                new AjioPriceCalculationProcessor(
                        brandMappingRepository,
                    productsRepository,
                    precomputedDataRepository,
                    promotionRulesRepository,
                    productPriceRepository,
                    promotionalTradeDiscountRepository,
                    taxEngineClientHandler,
                    cashDiscountHandler,
                    stateMasterRepository,
                    ruleEntryProcessor,
                    tradeDiscountProcessor,
                    priceUtil))
            .baseTradeDiscount(10.0d);
    TradeDiscount.TradeDiscountBuilder builderResult3 = TradeDiscount.builder();
    Attributes.AttributesBuilder builderResult4 = Attributes.builder();
    TradeDiscount.TradeDiscountBuilder attributesResult =
        builderResult3.attributes(builderResult4.states(new HashSet<>()).build());
    TradeDiscount.TradeDiscountBuilder endDateResult =
        attributesResult.endDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    TradeDiscount.TradeDiscountBuilder startDateResult =
        endDateResult.startDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    TradeDiscountDTO.TradeDiscountDTOBuilder discountResult =
        baseTradeDiscountResult.discount(
            startDateResult.value(Discount.builder().type("Type").value(10.0d).build()).build());
    TradeDiscountDTO.TradeDiscountDTOBuilder sellingPriceDTOResult =
        discountResult.processedStates(new HashSet<>()).sellingPriceDTO(sellingPriceDTO);
    TradeDiscountDTO.TradeDiscountDTOBuilder sellingPriceDTOSResult =
        sellingPriceDTOResult.sellingPriceDTOS(new HashSet<>());
    TradeDiscountDTO data = sellingPriceDTOSResult.stateCodes(new HashSet<>()).build();
    tradeDiscountProcessor.process(data);
    verify(priceUtil)
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any()
        );
    assertTrue(data.getProcessedStates().isEmpty());
  }

  /**
   * Method under test: {@link TradeDiscountProcessor computeTradeDiscount(Set, Set, Double, Set,
   * SellingPriceDTO, TradeDiscount)}
   */
  @Test
  void testComputeTradeDiscount() {
    doNothing()
        .when(priceUtil)
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any()
        );
    HashSet<String> stateCodes = new HashSet<>();
    HashSet<SellingPriceDTO> sellingPriceDTOS = new HashSet<>();
    HashSet<String> processedStates = new HashSet<>();
    SellingPriceDTO.SellingPriceDTOBuilder builderResult = SellingPriceDTO.builder();
    SellingPriceDTO.SellingPriceDTOBuilder merchantCohortResult =
        builderResult
            .appliedRules(new HashSet<>())
            .cashDiscount(10.0d)
            .cashDiscountType(ValueType.PERCENTAGE)
            .jioCode("Jio Code")
            .markUpMarkDown(10.0d)
            .markUpMarkDownType(ValueType.PERCENTAGE)
            .merchantCohort("Merchant Cohort");
    SellingPriceDTO.SellingPriceDTOBuilder sellingPriceResult =
        merchantCohortResult.pincode(new HashSet<>()).revisedWsp(10.0d).sellingPrice(10.0d);
    SellingPriceDTO.SellingPriceDTOBuilder tradeDiscountTypeResult =
        sellingPriceResult
            .state(new HashSet<>())
            .status(PriceStatus.SUCCESS)
            .tax(10.0d)
            .taxType(ValueType.PERCENTAGE)
            .tradeDiscount(10.0d)
            .tradeDiscountType(ValueType.PERCENTAGE);
    SellingPriceDTO sellingPriceDTO =
        tradeDiscountTypeResult.updatedTime(System.currentTimeMillis()).userGroup("User Group").wsp(10.0d).build();
    TradeDiscount.TradeDiscountBuilder builderResult2 = TradeDiscount.builder();
    Attributes.AttributesBuilder builderResult3 = Attributes.builder();
    TradeDiscount.TradeDiscountBuilder attributesResult =
        builderResult2.attributes(builderResult3.states(new HashSet<>()).build());
    TradeDiscount.TradeDiscountBuilder endDateResult =
        attributesResult.endDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    TradeDiscount.TradeDiscountBuilder startDateResult =
        endDateResult.startDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    tradeDiscountProcessor.computeTradeDiscount(
        stateCodes,
        sellingPriceDTOS,
        10.0d,
        processedStates,
        sellingPriceDTO,
        startDateResult.value(Discount.builder().type("Type").value(10.0d).build()).build(),
        10.0
    );
    verify(priceUtil)
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any());
    assertTrue(processedStates.isEmpty());
  }

  /**
   * Method under test: {@link TradeDiscountProcessor computeTradeDiscount(Set, Set, Double, Set,
   * SellingPriceDTO, TradeDiscount)}
   */
  @Test
  void testComputeTradeDiscount2() {
    doNothing()
        .when(priceUtil)
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any()
        );

    HashSet<String> stateCodes = new HashSet<>();
    stateCodes.add("foo");
    HashSet<SellingPriceDTO> sellingPriceDTOS = new HashSet<>();
    HashSet<String> processedStates = new HashSet<>();
    SellingPriceDTO.SellingPriceDTOBuilder builderResult = SellingPriceDTO.builder();
    SellingPriceDTO.SellingPriceDTOBuilder merchantCohortResult =
        builderResult
            .appliedRules(new HashSet<>())
            .cashDiscount(10.0d)
            .cashDiscountType(ValueType.PERCENTAGE)
            .jioCode("Jio Code")
            .markUpMarkDown(10.0d)
            .markUpMarkDownType(ValueType.PERCENTAGE)
            .merchantCohort("Merchant Cohort");
    SellingPriceDTO.SellingPriceDTOBuilder sellingPriceResult =
        merchantCohortResult.pincode(new HashSet<>()).revisedWsp(10.0d).sellingPrice(10.0d);
    SellingPriceDTO.SellingPriceDTOBuilder tradeDiscountTypeResult =
        sellingPriceResult
            .state(new HashSet<>())
            .status(PriceStatus.SUCCESS)
            .tax(10.0d)
            .taxType(ValueType.PERCENTAGE)
            .tradeDiscount(10.0d)
            .tradeDiscountType(ValueType.PERCENTAGE);
    SellingPriceDTO sellingPriceDTO =
        tradeDiscountTypeResult.updatedTime(System.currentTimeMillis()).userGroup("User Group").wsp(10.0d).build();
    TradeDiscount.TradeDiscountBuilder builderResult2 = TradeDiscount.builder();
    Attributes.AttributesBuilder builderResult3 = Attributes.builder();
    TradeDiscount.TradeDiscountBuilder attributesResult =
        builderResult2.attributes(builderResult3.states(new HashSet<>()).build());
    TradeDiscount.TradeDiscountBuilder endDateResult =
        attributesResult.endDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    TradeDiscount.TradeDiscountBuilder startDateResult =
        endDateResult.startDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    tradeDiscountProcessor.computeTradeDiscount(
        stateCodes,
        sellingPriceDTOS,
        10.0d,
        processedStates,
        sellingPriceDTO,
        startDateResult.value(Discount.builder().type("Type").value(10.0d).build()).build(),
            10.0
    );
    verify(priceUtil)
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any()
        );
    assertTrue(processedStates.isEmpty());
  }

  /**
   * Method under test: {@link TradeDiscountProcessor computeTradeDiscount(Set, Set, Double, Set,
   * SellingPriceDTO, TradeDiscount)}
   */
  @Test
  void testComputeTradeDiscount3() {
    doNothing()
        .when(priceUtil)
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any()
        );

    HashSet<String> stateCodes = new HashSet<>();
    stateCodes.add("42");
    stateCodes.add("foo");
    HashSet<SellingPriceDTO> sellingPriceDTOS = new HashSet<>();
    HashSet<String> processedStates = new HashSet<>();
    SellingPriceDTO.SellingPriceDTOBuilder builderResult = SellingPriceDTO.builder();
    SellingPriceDTO.SellingPriceDTOBuilder merchantCohortResult =
        builderResult
            .appliedRules(new HashSet<>())
            .cashDiscount(10.0d)
            .cashDiscountType(ValueType.PERCENTAGE)
            .jioCode("Jio Code")
            .markUpMarkDown(10.0d)
            .markUpMarkDownType(ValueType.PERCENTAGE)
            .merchantCohort("Merchant Cohort");
    SellingPriceDTO.SellingPriceDTOBuilder sellingPriceResult =
        merchantCohortResult.pincode(new HashSet<>()).revisedWsp(10.0d).sellingPrice(10.0d);
    SellingPriceDTO.SellingPriceDTOBuilder tradeDiscountTypeResult =
        sellingPriceResult
            .state(new HashSet<>())
            .status(PriceStatus.SUCCESS)
            .tax(10.0d)
            .taxType(ValueType.PERCENTAGE)
            .tradeDiscount(10.0d)
            .tradeDiscountType(ValueType.PERCENTAGE);
    SellingPriceDTO sellingPriceDTO =
        tradeDiscountTypeResult.updatedTime(System.currentTimeMillis()).userGroup("User Group").wsp(10.0d).build();
    TradeDiscount.TradeDiscountBuilder builderResult2 = TradeDiscount.builder();
    Attributes.AttributesBuilder builderResult3 = Attributes.builder();
    TradeDiscount.TradeDiscountBuilder attributesResult =
        builderResult2.attributes(builderResult3.states(new HashSet<>()).build());
    TradeDiscount.TradeDiscountBuilder endDateResult =
        attributesResult.endDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    TradeDiscount.TradeDiscountBuilder startDateResult =
        endDateResult.startDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    tradeDiscountProcessor.computeTradeDiscount(
        stateCodes,
        sellingPriceDTOS,
        10.0d,
        processedStates,
        sellingPriceDTO,
        startDateResult.value(Discount.builder().type("Type").value(10.0d).build()).build(),
            10.0
    );
    verify(priceUtil)
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any()
        );
    assertTrue(processedStates.isEmpty());
  }

  /**
   * Method under test: {@link TradeDiscountProcessor computeTradeDiscount(Set, Set, Double, Set,
   * SellingPriceDTO, TradeDiscount)}
   */
  @Test
  void testComputeTradeDiscount4() {
    doNothing()
        .when(priceUtil)
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any()
        );
    HashSet<String> stateCodes = new HashSet<>();

    HashSet<SellingPriceDTO> sellingPriceDTOS = new HashSet<>();
    SellingPriceDTO.SellingPriceDTOBuilder builderResult = SellingPriceDTO.builder();
    SellingPriceDTO.SellingPriceDTOBuilder merchantCohortResult =
        builderResult
            .appliedRules(new HashSet<>())
            .cashDiscount(10.0d)
            .cashDiscountType(ValueType.PERCENTAGE)
            .jioCode("Jio Code")
            .markUpMarkDown(10.0d)
            .markUpMarkDownType(ValueType.PERCENTAGE)
            .merchantCohort("Merchant Cohort");
    SellingPriceDTO.SellingPriceDTOBuilder sellingPriceResult =
        merchantCohortResult.pincode(new HashSet<>()).revisedWsp(10.0d).sellingPrice(10.0d);
    SellingPriceDTO.SellingPriceDTOBuilder tradeDiscountTypeResult =
        sellingPriceResult
            .state(new HashSet<>())
            .status(PriceStatus.SUCCESS)
            .tax(10.0d)
            .taxType(ValueType.PERCENTAGE)
            .tradeDiscount(10.0d)
            .tradeDiscountType(ValueType.PERCENTAGE);
    sellingPriceDTOS.add(
        tradeDiscountTypeResult.updatedTime(System.currentTimeMillis()).userGroup("User Group").wsp(10.0d).build());
    HashSet<String> processedStates = new HashSet<>();
    SellingPriceDTO.SellingPriceDTOBuilder builderResult2 = SellingPriceDTO.builder();
    SellingPriceDTO.SellingPriceDTOBuilder merchantCohortResult2 =
        builderResult2
            .appliedRules(new HashSet<>())
            .cashDiscount(10.0d)
            .cashDiscountType(ValueType.PERCENTAGE)
            .jioCode("Jio Code")
            .markUpMarkDown(10.0d)
            .markUpMarkDownType(ValueType.PERCENTAGE)
            .merchantCohort("Merchant Cohort");
    SellingPriceDTO.SellingPriceDTOBuilder sellingPriceResult2 =
        merchantCohortResult2.pincode(new HashSet<>()).revisedWsp(10.0d).sellingPrice(10.0d);
    SellingPriceDTO.SellingPriceDTOBuilder tradeDiscountTypeResult2 =
        sellingPriceResult2
            .state(new HashSet<>())
            .status(PriceStatus.SUCCESS)
            .tax(10.0d)
            .taxType(ValueType.PERCENTAGE)
            .tradeDiscount(10.0d)
            .tradeDiscountType(ValueType.PERCENTAGE);
    SellingPriceDTO sellingPriceDTO =
        tradeDiscountTypeResult2.updatedTime(System.currentTimeMillis()).userGroup("User Group").wsp(10.0d).build();
    TradeDiscount.TradeDiscountBuilder builderResult3 = TradeDiscount.builder();
    Attributes.AttributesBuilder builderResult4 = Attributes.builder();
    TradeDiscount.TradeDiscountBuilder attributesResult =
        builderResult3.attributes(builderResult4.states(new HashSet<>()).build());
    TradeDiscount.TradeDiscountBuilder endDateResult =
        attributesResult.endDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    TradeDiscount.TradeDiscountBuilder startDateResult =
        endDateResult.startDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    tradeDiscountProcessor.computeTradeDiscount(
        stateCodes,
        sellingPriceDTOS,
        10.0d,
        processedStates,
        sellingPriceDTO,
        startDateResult.value(Discount.builder().type("Type").value(10.0d).build()).build(),
            10.0
    );
    verify(priceUtil)
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any()
        );
    assertTrue(processedStates.isEmpty());
  }

  /**
   * Method under test: {@link TradeDiscountProcessor computeTradeDiscount(Set, Set, Double, Set,
   * SellingPriceDTO, TradeDiscount)}
   */
  @Test
  void testComputeTradeDiscount5() {
    doNothing()
        .when(priceUtil)
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any()
  );
    HashSet<String> stateCodes = new HashSet<>();

    HashSet<SellingPriceDTO> sellingPriceDTOS = new HashSet<>();
    SellingPriceDTO.SellingPriceDTOBuilder builderResult = SellingPriceDTO.builder();
    SellingPriceDTO.SellingPriceDTOBuilder merchantCohortResult =
        builderResult
            .appliedRules(new HashSet<>())
            .cashDiscount(10.0d)
            .cashDiscountType(ValueType.PERCENTAGE)
            .jioCode("Jio Code")
            .markUpMarkDown(10.0d)
            .markUpMarkDownType(ValueType.PERCENTAGE)
            .merchantCohort("Merchant Cohort");
    SellingPriceDTO.SellingPriceDTOBuilder sellingPriceResult =
        merchantCohortResult.pincode(new HashSet<>()).revisedWsp(10.0d).sellingPrice(10.0d);
    SellingPriceDTO.SellingPriceDTOBuilder tradeDiscountTypeResult =
        sellingPriceResult
            .state(new HashSet<>())
            .status(PriceStatus.SUCCESS)
            .tax(10.0d)
            .taxType(ValueType.PERCENTAGE)
            .tradeDiscount(10.0d)
            .tradeDiscountType(ValueType.PERCENTAGE);
    sellingPriceDTOS.add(
        tradeDiscountTypeResult.updatedTime(System.currentTimeMillis()).userGroup("User Group").wsp(10.0d).build());
    SellingPriceDTO.SellingPriceDTOBuilder builderResult2 = SellingPriceDTO.builder();
    SellingPriceDTO.SellingPriceDTOBuilder merchantCohortResult2 =
        builderResult2
            .appliedRules(new HashSet<>())
            .cashDiscount(10.0d)
            .cashDiscountType(ValueType.PERCENTAGE)
            .jioCode("Jio Code")
            .markUpMarkDown(10.0d)
            .markUpMarkDownType(ValueType.PERCENTAGE)
            .merchantCohort("Merchant Cohort");
    SellingPriceDTO.SellingPriceDTOBuilder sellingPriceResult2 =
        merchantCohortResult2.pincode(new HashSet<>()).revisedWsp(10.0d).sellingPrice(10.0d);
    SellingPriceDTO.SellingPriceDTOBuilder tradeDiscountTypeResult2 =
        sellingPriceResult2
            .state(new HashSet<>())
            .status(PriceStatus.SUCCESS)
            .tax(10.0d)
            .taxType(ValueType.PERCENTAGE)
            .tradeDiscount(10.0d)
            .tradeDiscountType(ValueType.PERCENTAGE);
    sellingPriceDTOS.add(
        tradeDiscountTypeResult2
            .updatedTime(System.currentTimeMillis())
            .userGroup("User Group")
            .wsp(10.0d)
            .build());
    HashSet<String> processedStates = new HashSet<>();
    SellingPriceDTO.SellingPriceDTOBuilder builderResult3 = SellingPriceDTO.builder();
    SellingPriceDTO.SellingPriceDTOBuilder merchantCohortResult3 =
        builderResult3
            .appliedRules(new HashSet<>())
            .cashDiscount(10.0d)
            .cashDiscountType(ValueType.PERCENTAGE)
            .jioCode("Jio Code")
            .markUpMarkDown(10.0d)
            .markUpMarkDownType(ValueType.PERCENTAGE)
            .merchantCohort("Merchant Cohort");
    SellingPriceDTO.SellingPriceDTOBuilder sellingPriceResult3 =
        merchantCohortResult3.pincode(new HashSet<>()).revisedWsp(10.0d).sellingPrice(10.0d);
    SellingPriceDTO.SellingPriceDTOBuilder tradeDiscountTypeResult3 =
        sellingPriceResult3
            .state(new HashSet<>())
            .status(PriceStatus.SUCCESS)
            .tax(10.0d)
            .taxType(ValueType.PERCENTAGE)
            .tradeDiscount(10.0d)
            .tradeDiscountType(ValueType.PERCENTAGE);
    SellingPriceDTO sellingPriceDTO =
        tradeDiscountTypeResult3.updatedTime(System.currentTimeMillis()).userGroup("User Group").wsp(10.0d).build();
    TradeDiscount.TradeDiscountBuilder builderResult4 = TradeDiscount.builder();
    Attributes.AttributesBuilder builderResult5 = Attributes.builder();
    TradeDiscount.TradeDiscountBuilder attributesResult =
        builderResult4.attributes(builderResult5.states(new HashSet<>()).build());
    TradeDiscount.TradeDiscountBuilder endDateResult =
        attributesResult.endDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    TradeDiscount.TradeDiscountBuilder startDateResult =
        endDateResult.startDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    tradeDiscountProcessor.computeTradeDiscount(
        stateCodes,
        sellingPriceDTOS,
        10.0d,
        processedStates,
        sellingPriceDTO,
        startDateResult.value(Discount.builder().type("Type").value(10.0d).build()).build(),
            10.0
    );
    verify(priceUtil)
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any()
  );
    assertTrue(processedStates.isEmpty());
  }

  /**
   * Method under test: {@link TradeDiscountProcessor computeTradeDiscount(Set, Set, Double, Set,
   * SellingPriceDTO, TradeDiscount)}
   */
  @Test
  void testComputeTradeDiscount6() {
    doNothing()
        .when(priceUtil)
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any()
        );
    HashSet<String> stateCodes = new HashSet<>();
    HashSet<SellingPriceDTO> sellingPriceDTOS = new HashSet<>();

    HashSet<String> processedStates = new HashSet<>();
    processedStates.add("foo");
    SellingPriceDTO.SellingPriceDTOBuilder builderResult = SellingPriceDTO.builder();
    SellingPriceDTO.SellingPriceDTOBuilder merchantCohortResult =
        builderResult
            .appliedRules(new HashSet<>())
            .cashDiscount(10.0d)
            .cashDiscountType(ValueType.PERCENTAGE)
            .jioCode("Jio Code")
            .markUpMarkDown(10.0d)
            .markUpMarkDownType(ValueType.PERCENTAGE)
            .merchantCohort("Merchant Cohort");
    SellingPriceDTO.SellingPriceDTOBuilder sellingPriceResult =
        merchantCohortResult.pincode(new HashSet<>()).revisedWsp(10.0d).sellingPrice(10.0d);
    SellingPriceDTO.SellingPriceDTOBuilder tradeDiscountTypeResult =
        sellingPriceResult
            .state(new HashSet<>())
            .status(PriceStatus.SUCCESS)
            .tax(10.0d)
            .taxType(ValueType.PERCENTAGE)
            .tradeDiscount(10.0d)
            .tradeDiscountType(ValueType.PERCENTAGE);
    SellingPriceDTO sellingPriceDTO =
        tradeDiscountTypeResult.updatedTime(System.currentTimeMillis()).userGroup("User Group").wsp(10.0d).build();
    TradeDiscount.TradeDiscountBuilder builderResult2 = TradeDiscount.builder();
    Attributes.AttributesBuilder builderResult3 = Attributes.builder();
    TradeDiscount.TradeDiscountBuilder attributesResult =
        builderResult2.attributes(builderResult3.states(new HashSet<>()).build());
    TradeDiscount.TradeDiscountBuilder endDateResult =
        attributesResult.endDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    TradeDiscount.TradeDiscountBuilder startDateResult =
        endDateResult.startDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    tradeDiscountProcessor.computeTradeDiscount(
        stateCodes,
        sellingPriceDTOS,
        10.0d,
        processedStates,
        sellingPriceDTO,
        startDateResult.value(Discount.builder().type("Type").value(10.0d).build()).build(),
            10.0
    );
    verify(priceUtil)
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any()
        );
    assertEquals(1, processedStates.size());
  }

  /**
   * Method under test: {@link TradeDiscountProcessor computeTradeDiscount(Set, Set, Double, Set,
   * SellingPriceDTO, TradeDiscount)}
   */
  @Test
  void testComputeTradeDiscount7() {
    doNothing()
        .when(priceUtil)
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any()
        );
    HashSet<String> stateCodes = new HashSet<>();
    HashSet<SellingPriceDTO> sellingPriceDTOS = new HashSet<>();

    HashSet<String> processedStates = new HashSet<>();
    processedStates.add("42");
    processedStates.add("foo");
    SellingPriceDTO.SellingPriceDTOBuilder builderResult = SellingPriceDTO.builder();
    SellingPriceDTO.SellingPriceDTOBuilder merchantCohortResult =
        builderResult
            .appliedRules(new HashSet<>())
            .cashDiscount(10.0d)
            .cashDiscountType(ValueType.PERCENTAGE)
            .jioCode("Jio Code")
            .markUpMarkDown(10.0d)
            .markUpMarkDownType(ValueType.PERCENTAGE)
            .merchantCohort("Merchant Cohort");
    SellingPriceDTO.SellingPriceDTOBuilder sellingPriceResult =
        merchantCohortResult.pincode(new HashSet<>()).revisedWsp(10.0d).sellingPrice(10.0d);
    SellingPriceDTO.SellingPriceDTOBuilder tradeDiscountTypeResult =
        sellingPriceResult
            .state(new HashSet<>())
            .status(PriceStatus.SUCCESS)
            .tax(10.0d)
            .taxType(ValueType.PERCENTAGE)
            .tradeDiscount(10.0d)
            .tradeDiscountType(ValueType.PERCENTAGE);
    SellingPriceDTO sellingPriceDTO =
        tradeDiscountTypeResult.updatedTime(System.currentTimeMillis()).userGroup("User Group").wsp(10.0d).build();
    TradeDiscount.TradeDiscountBuilder builderResult2 = TradeDiscount.builder();
    Attributes.AttributesBuilder builderResult3 = Attributes.builder();
    TradeDiscount.TradeDiscountBuilder attributesResult =
        builderResult2.attributes(builderResult3.states(new HashSet<>()).build());
    TradeDiscount.TradeDiscountBuilder endDateResult =
        attributesResult.endDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    TradeDiscount.TradeDiscountBuilder startDateResult =
        endDateResult.startDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    tradeDiscountProcessor.computeTradeDiscount(
        stateCodes,
        sellingPriceDTOS,
        10.0d,
        processedStates,
        sellingPriceDTO,
        startDateResult.value(Discount.builder().type("Type").value(10.0d).build()).build(),
            10.0
    );
    verify(priceUtil)
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any()
        );
    assertEquals(2, processedStates.size());
  }

  /**
   * Method under test: {@link TradeDiscountProcessor computeTradeDiscount(Set, Set, Double, Set,
   * SellingPriceDTO, TradeDiscount)}
   */
  @Test
  void testComputeTradeDiscount8() {
    doNothing()
        .when(priceUtil)
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any()
        );
    HashSet<String> stateCodes = new HashSet<>();
    HashSet<SellingPriceDTO> sellingPriceDTOS = new HashSet<>();
    HashSet<String> processedStates = new HashSet<>();

    HashSet<String> appliedRules = new HashSet<>();
    appliedRules.add("foo");
    SellingPriceDTO.SellingPriceDTOBuilder merchantCohortResult =
        SellingPriceDTO.builder()
            .appliedRules(appliedRules)
            .cashDiscount(10.0d)
            .cashDiscountType(ValueType.PERCENTAGE)
            .jioCode("Jio Code")
            .markUpMarkDown(10.0d)
            .markUpMarkDownType(ValueType.PERCENTAGE)
            .merchantCohort("Merchant Cohort");
    SellingPriceDTO.SellingPriceDTOBuilder sellingPriceResult =
        merchantCohortResult.pincode(new HashSet<>()).revisedWsp(10.0d).sellingPrice(10.0d);
    SellingPriceDTO.SellingPriceDTOBuilder tradeDiscountTypeResult =
        sellingPriceResult
            .state(new HashSet<>())
            .status(PriceStatus.SUCCESS)
            .tax(10.0d)
            .taxType(ValueType.PERCENTAGE)
            .tradeDiscount(10.0d)
            .tradeDiscountType(ValueType.PERCENTAGE);
    SellingPriceDTO sellingPriceDTO =
        tradeDiscountTypeResult.updatedTime(System.currentTimeMillis()).userGroup("User Group").wsp(10.0d).build();
    TradeDiscount.TradeDiscountBuilder builderResult = TradeDiscount.builder();
    Attributes.AttributesBuilder builderResult2 = Attributes.builder();
    TradeDiscount.TradeDiscountBuilder attributesResult =
        builderResult.attributes(builderResult2.states(new HashSet<>()).build());
    TradeDiscount.TradeDiscountBuilder endDateResult =
        attributesResult.endDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    TradeDiscount.TradeDiscountBuilder startDateResult =
        endDateResult.startDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    tradeDiscountProcessor.computeTradeDiscount(
        stateCodes,
        sellingPriceDTOS,
        10.0d,
        processedStates,
        sellingPriceDTO,
        startDateResult.value(Discount.builder().type("Type").value(10.0d).build()).build(),
            10.0
    );
    verify(priceUtil, atLeast(1))
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any()
        );
    assertTrue(processedStates.isEmpty());
  }

  /**
   * Method under test: {@link TradeDiscountProcessor computeTradeDiscount(Set, Set, Double, Set,
   * SellingPriceDTO, TradeDiscount)}
   */
  @Test
  void testComputeTradeDiscount9() {
    doNothing()
        .when(priceUtil)
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any()
        );
    HashSet<String> stateCodes = new HashSet<>();
    HashSet<SellingPriceDTO> sellingPriceDTOS = new HashSet<>();
    HashSet<String> processedStates = new HashSet<>();

    HashSet<String> state = new HashSet<>();
    state.add("foo");
    SellingPriceDTO.SellingPriceDTOBuilder builderResult = SellingPriceDTO.builder();
    SellingPriceDTO.SellingPriceDTOBuilder merchantCohortResult =
        builderResult
            .appliedRules(new HashSet<>())
            .cashDiscount(10.0d)
            .cashDiscountType(ValueType.PERCENTAGE)
            .jioCode("Jio Code")
            .markUpMarkDown(10.0d)
            .markUpMarkDownType(ValueType.PERCENTAGE)
            .merchantCohort("Merchant Cohort");
    SellingPriceDTO.SellingPriceDTOBuilder tradeDiscountTypeResult =
        merchantCohortResult
            .pincode(new HashSet<>())
            .revisedWsp(10.0d)
            .sellingPrice(10.0d)
            .state(state)
            .status(PriceStatus.SUCCESS)
            .tax(10.0d)
            .taxType(ValueType.PERCENTAGE)
            .tradeDiscount(10.0d)
            .tradeDiscountType(ValueType.PERCENTAGE);
    SellingPriceDTO sellingPriceDTO =
        tradeDiscountTypeResult.updatedTime(System.currentTimeMillis()).userGroup("User Group").wsp(10.0d).build();
    TradeDiscount.TradeDiscountBuilder builderResult2 = TradeDiscount.builder();
    Attributes.AttributesBuilder builderResult3 = Attributes.builder();
    TradeDiscount.TradeDiscountBuilder attributesResult =
        builderResult2.attributes(builderResult3.states(new HashSet<>()).build());
    TradeDiscount.TradeDiscountBuilder endDateResult =
        attributesResult.endDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    TradeDiscount.TradeDiscountBuilder startDateResult =
        endDateResult.startDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    tradeDiscountProcessor.computeTradeDiscount(
        stateCodes,
        sellingPriceDTOS,
        10.0d,
        processedStates,
        sellingPriceDTO,
        startDateResult.value(Discount.builder().type("Type").value(10.0d).build()).build(),
            10.0
    );
    verify(priceUtil)
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any());
    assertTrue(processedStates.isEmpty());
  }

  /**
   * Method under test: {@link TradeDiscountProcessor computeTradeDiscount(Set, Set, Double, Set,
   * SellingPriceDTO, TradeDiscount)}
   */
  @Test
  void testComputeTradeDiscount10() {
    doNothing()
        .when(priceUtil)
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any()
        );

    HashSet<String> stateCodes = new HashSet<>();
    stateCodes.add("foo");
    HashSet<SellingPriceDTO> sellingPriceDTOS = new HashSet<>();
    HashSet<String> processedStates = new HashSet<>();

    HashSet<String> appliedRules = new HashSet<>();
    appliedRules.add("");
    SellingPriceDTO.SellingPriceDTOBuilder merchantCohortResult =
        SellingPriceDTO.builder()
            .appliedRules(appliedRules)
            .cashDiscount(10.0d)
            .cashDiscountType(ValueType.PERCENTAGE)
            .jioCode("Jio Code")
            .markUpMarkDown(10.0d)
            .markUpMarkDownType(ValueType.PERCENTAGE)
            .merchantCohort("Merchant Cohort");
    SellingPriceDTO.SellingPriceDTOBuilder sellingPriceResult =
        merchantCohortResult.pincode(new HashSet<>()).revisedWsp(10.0d).sellingPrice(10.0d);
    SellingPriceDTO.SellingPriceDTOBuilder tradeDiscountTypeResult =
        sellingPriceResult
            .state(new HashSet<>())
            .status(PriceStatus.SUCCESS)
            .tax(10.0d)
            .taxType(ValueType.PERCENTAGE)
            .tradeDiscount(10.0d)
            .tradeDiscountType(ValueType.PERCENTAGE);
    SellingPriceDTO sellingPriceDTO =
        tradeDiscountTypeResult.updatedTime(System.currentTimeMillis()).userGroup("User Group").wsp(10.0d).build();
    TradeDiscount.TradeDiscountBuilder builderResult = TradeDiscount.builder();
    Attributes.AttributesBuilder builderResult2 = Attributes.builder();
    TradeDiscount.TradeDiscountBuilder attributesResult =
        builderResult.attributes(builderResult2.states(new HashSet<>()).build());
    TradeDiscount.TradeDiscountBuilder endDateResult =
        attributesResult.endDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    TradeDiscount.TradeDiscountBuilder startDateResult =
        endDateResult.startDate(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
    tradeDiscountProcessor.computeTradeDiscount(
        stateCodes,
        sellingPriceDTOS,
        10.0d,
        processedStates,
        sellingPriceDTO,
        startDateResult.value(Discount.builder().type("Type").value(10.0d).build()).build(),
            10.0
    );
    verify(priceUtil, atLeast(1))
        .buildSellingPriceDTO(
            Mockito.<SellingPriceDTO>any(),
            Mockito.<Set<SellingPriceDTO>>any(),
            Mockito.<Double>any(),
            Mockito.<Set<String>>any(),
            Mockito.<Double>any(),
            Mockito.<Double>any(),
            Mockito.<String>any()
        );
    assertEquals(1, processedStates.size());
  }
}
