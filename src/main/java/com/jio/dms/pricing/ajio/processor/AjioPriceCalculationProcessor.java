package com.jio.dms.pricing.ajio.processor;

import com.fynd.dms.constants.CommonConstants;
import com.jio.dms.pricing.ajio.model.TradeDiscountDTO;
import com.jio.dms.pricing.ajio.util.PriceUtil;
import com.jio.dms.pricing.ajio.util.TaxUtil;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.enums.*;
import com.jio.dms.pricing.platform.model.PricingDTO;
import com.jio.dms.pricing.platform.model.RuleEntryDTO;
import com.jio.dms.pricing.platform.processor.Processor;
import com.jio.dms.pricing.platform.repository.*;
import com.jio.dms.pricing.platform.repository.dto.PriceForJioCodeDTO;
import com.jio.dms.pricing.platform.repository.dto.SellingPriceDTO;
import com.jio.dms.pricing.platform.repository.model.*;
import com.jio.dms.pricing.platform.service.BrandService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.SerializationUtils;
import org.apache.commons.math3.util.Precision;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class AjioPriceCalculationProcessor implements Processor<PricingDTO> {
  private static final Logger logger = LoggerFactory.getLogger(AjioPriceCalculationProcessor.class.getName());
  private static final long FIFTEEN_MINUTES_IN_MS = 900000;

  private final BrandService brandService;
  private final CustomBrandMappingRepository brandMappingRepository;
  protected final ProductsRepository productsRepository;
  private final PrecomputedDataRepository precomputedDataRepository;
  private final PromotionRulesRepository promotionRulesRepository;
  protected final ImpactPromotionRulesRepository impactPromotionRulesRepository;
  protected final ImpactPrecomputedDataRepository impactPrecomputedDataRepository;
  protected final ProductPriceRepository productPriceRepository;
  protected final PromotionalTradeDiscountRepository promotionalTradeDiscountRepository;
  private final StateMasterRepository stateMasterRepository;
  protected final RuleEntryProcessor ruleEntryProcessor;
  private final TradeDiscountProcessor tradeDiscountProcessor;
  private final PriceUtil priceUtil;
  protected final TaxUtil taxUtil;



  @Override
  public void process(PricingDTO data) {
    try {
      String jioCode = data.getJioCode();
      logger.atInfo()
        .addKeyValue("jiocode", jioCode)
        .log("COMPUTE PRICE : Calculating Price For Jiocode");
      Double baseTradeDiscount = 0.0;
      String productJioCode =
        data.getVariantPackJioCode() != null ? data.getVariantPackJioCode() : jioCode;
      Optional<Products> optionalProduct = productsRepository.findByJioCodeAndTenant_TenantName(productJioCode, CommonConstants.AJIO_B2B_TENANT_NAME);
      PrecomputedData precomputedData = PrecomputedData.builder().jioCode(jioCode).tenant(Tenant.AJIO_B2B).build();
      Optional<PrecomputedData> precomputedDataOpt = precomputedDataRepository.findFirstByJioCodeAndTenant(productJioCode, Tenant.AJIO_B2B);
      if (precomputedDataOpt.isEmpty()) {
        precomputedDataRepository.save(precomputedData);
      }
      if (optionalProduct.isEmpty()) {
        return;
      }
      Products product = optionalProduct.get();
      Map<String, SellingPriceDTO> sellingPrices = new HashMap<>();
      Set<String> hashKeys = new HashSet<>();
      Optional<ProductPrice> productWSP = productPriceRepository.findByJioCode(jioCode);
      if (productWSP.isEmpty()) {
        Optional<PrecomputedData> precomputedDataOptional =
          precomputedDataRepository.findFirstByJioCodeAndTenant(jioCode, Tenant.AJIO_B2B);
        precomputedDataOptional.ifPresent(value -> precomputedData.setId(value.getId()));
        precomputedDataRepository.save(precomputedData);
        return;
      }
      ProductPrice productPrice = productWSP.get();
      double taxPercentage = taxUtil.getTaxFromTraffic(productPrice.getWspListPrice(), product.getHsnCode());
      double taxValue = ruleEntryProcessor.calculatePriceValuePercentageChange(productPrice.getWspListPrice(), taxPercentage);


      Double cashDiscount = 0.0;
      Set<String> stateCodes = getStateCodes();
      List<PromotionRules> rules = getRulesApplicableForProduct(product);
      Set<SellingPriceDTO> sellingPriceDTOS = new HashSet<>();
      processSellingPricesFromRules(
        jioCode,
        rules,
        sellingPrices,
        hashKeys,
        productPrice,
        taxValue,
        taxPercentage,
        cashDiscount,
        stateCodes);
      Optional<PromotionalTradeDiscount> optionalTds = promotionalTradeDiscountRepository.findByJioCode(jioCode);
      if (optionalTds.isPresent() && optionalTds.get().getJioCodeType().equals(JioCodeType.PACK)) {
        processPackTd(jioCode,
          sellingPrices,
          productPrice,
          taxValue,
          taxPercentage,
          cashDiscount,
          stateCodes,
          sellingPriceDTOS,
          optionalTds,
          baseTradeDiscount);
      } else if (optionalTds.isPresent() && optionalTds.get().getJioCodeType().equals(JioCodeType.VARIANT)) {
        processVariantTd(jioCode,
          sellingPrices,
          productPrice,
          taxValue,
          taxPercentage,
          cashDiscount,
          stateCodes,
          sellingPriceDTOS,
          optionalTds,
          baseTradeDiscount);
      }
    } catch (Exception e) {
      logger.atError()
        .addKeyValue("jiocode", data.getJioCode())
        .log("ERROR While computing the prices for jiocode", e);
    }
  }

  protected PrecomputedData processPackTd(String jioCode,
                             Map<String, SellingPriceDTO> sellingPrices,
                             ProductPrice productPrice,
                             Double taxValue,
                             Double taxPercentage,
                             Double cashDiscount,
                             Set<String> stateCodes,
                             Set<SellingPriceDTO> sellingPriceDTOS,
                             Optional<PromotionalTradeDiscount> optionalTds,
                             Double baseTradeDiscount) {
    boolean atleastOneValidTd = false;
    logger.atInfo()
      .addKeyValue("jiocode", jioCode)
      .log("COMPUTE PRICE : Processing TD for Pack");
    if (optionalTds.get().getPacks() != null
      && !optionalTds.get().getPacks().isEmpty()
      && optionalTds.get().getPacks().get(0).getTds() != null //pack will have only set of TD at a time as agreed upon.
      && optionalTds.get().getPacks().get(0).getTds().getTradeDiscounts() != null
      && !optionalTds.get().getPacks().get(0).getTds().getTradeDiscounts().isEmpty()) {
      Long today = System.currentTimeMillis();
      TradeDiscount tradeDiscount = optionalTds.get().getPacks().get(0).getTds();
      if (tradeDiscount.getStartDate() <= today && tradeDiscount.getEndDate() >= today) {
        atleastOneValidTd = true;
        for (TDValue td : tradeDiscount.getTradeDiscounts()) {
          if (td.getType().equals(TDType.GLOBAL))
            baseTradeDiscount = td.getValue();
        }
      }
    }
    if (atleastOneValidTd) {
      logger.atInfo()
        .addKeyValue("jiocode", jioCode)
        .log("COMPUTE PRICE : Processing with TD as valid TDs are found");
      processTradeDiscounts(
        jioCode,
        sellingPrices,
        productPrice,
        taxValue,
        cashDiscount,
        stateCodes,
        sellingPriceDTOS,
        optionalTds.get().getPacks().get(0).getTds(),
        baseTradeDiscount,
        jioCode);
    } else {
      logger.atInfo()
        .addKeyValue("jiocode", jioCode)
        .log("COMPUTE PRICE : Processing without TD as no valid TDs are found");
      processPricesWithoutTradeDiscounts(
        baseTradeDiscount, sellingPrices, stateCodes, sellingPriceDTOS,
        (productPrice.getMrp() != null ? productPrice.getMrp() : Double.valueOf(0)),
        jioCode);
    }
    PrecomputedData sellingPriceData =
      PrecomputedData.builder()
        .jioCode(jioCode)
        .tenant(Tenant.AJIO_B2B)
        .pushedAt(System.currentTimeMillis())
        .status(PriceStatus.SUCCESS)
        .data(
          PriceForJioCodeDTO.builder()
            .jioCode(jioCode)
            .sellingPrices(sellingPriceDTOS)
            .cashDiscount(cashDiscount)
            .markUpMarkDown(0.0)
            .markUpMarkDownType(ValueType.PERCENTAGE)
            .cashDiscountType(ValueType.PERCENTAGE)
            .tradeDiscountType(ValueType.PERCENTAGE)
            .tax(taxPercentage)
            .taxType(ValueType.PERCENTAGE)
            .wsp(productPrice.getWspListPrice())
            .tradeDiscount(0.0)
            .revisedWsp(productPrice.getWspListPrice())
//                                        .sellingPrice(Precision.round(productPrice.getWspListPrice() - ((baseTradeDiscount * productPrice.getWspListPrice()) / 100.0) - cashDiscount,2))
            .sellingPrice(Precision.round(productPrice.getWspListPrice() - cashDiscount, 2))
            .mrp(productPrice.getMrp() != null ? productPrice.getMrp() : Double.valueOf(0))
            .build())
        .build();
    Optional<PrecomputedData> precomputedDataOptional =
      precomputedDataRepository.findFirstByJioCodeAndTenant(jioCode, Tenant.AJIO_B2B);
    if (precomputedDataOptional.isPresent()) {
      sellingPriceData.setId(precomputedDataOptional.get().getId());
    }
    precomputedDataRepository.save(sellingPriceData);
    return sellingPriceData;
  }

  protected PrecomputedData processVariantTd(String jioCode,
                                Map<String, SellingPriceDTO> sellingPrices,
                                ProductPrice productPrice,
                                Double taxValue,
                                Double taxPercentage,
                                Double cashDiscount,
                                Set<String> stateCodes,
                                Set<SellingPriceDTO> sellingPriceDTOS,
                                Optional<PromotionalTradeDiscount> optionalTds,
                                Double baseTradeDiscount) {
    logger.atInfo()
      .addKeyValue("jiocode", jioCode)
      .log("COMPUTE PRICE : Processing TD for Variant");
    Set<SellingPriceDTO> retailerData = new HashSet<>();
    Set<SellingPriceDTO> wholesalerData = new HashSet<>();
    Map<String, SellingPriceDTO> allSellingPrices = new HashMap<>();
    for (Map.Entry<String, SellingPriceDTO> eachSp : sellingPrices.entrySet()) {
      allSellingPrices.put(eachSp.getKey(), SerializationUtils.clone(eachSp.getValue()));
    }
    if (optionalTds.get().getPacks() != null
      && !optionalTds.get().getPacks().isEmpty()) {
      for (TdPacks eachPack : optionalTds.get().getPacks()) {
        for (Map.Entry<String, SellingPriceDTO> eachSp : allSellingPrices.entrySet()) {
          sellingPrices.put(eachSp.getKey(), SerializationUtils.clone(eachSp.getValue()));
        }
        sellingPriceDTOS = new HashSet<>();
        boolean atleastOneValidTd = false;
        logger.atInfo()
          .addKeyValue("jiocode", jioCode)
          .addKeyValue("packJioCode", eachPack.getPackJioCode())
          .log();
        if (eachPack.getTds() != null) {
          Long today = System.currentTimeMillis();
          TradeDiscount tradeDiscount = eachPack.getTds();
          if (tradeDiscount != null && tradeDiscount.getStartDate() != null && tradeDiscount.getStartDate() <= today && tradeDiscount.getEndDate() != null && tradeDiscount.getEndDate() >= today) {
            atleastOneValidTd = true;
            for (TDValue td : tradeDiscount.getTradeDiscounts()) {
              if (td.getType().equals(TDType.GLOBAL))
                baseTradeDiscount = td.getValue();
            }
          }
        }
        if (atleastOneValidTd) {
          logger.atInfo()
            .addKeyValue("jiocode", jioCode)
            .addKeyValue("packJioCode", eachPack.getPackJioCode())
            .log("COMPUTE PRICE : Processing with TD as valid TDs are found");
          processTradeDiscounts(
            jioCode,
            sellingPrices,
            productPrice,
            taxValue,
            cashDiscount,
            stateCodes,
            sellingPriceDTOS,
            eachPack.getTds(),
            baseTradeDiscount,
            eachPack.getPackJioCode());
        } else {
          logger.atInfo()
            .addKeyValue("jiocode", jioCode)
            .addKeyValue("packJioCode", eachPack.getPackJioCode())
            .log("COMPUTE PRICE : Processing without TD as no valid TDs are found");
          processPricesWithoutTradeDiscounts(
            baseTradeDiscount, sellingPrices, stateCodes, sellingPriceDTOS,
            (productPrice.getMrp() != null ? productPrice.getMrp() : Double.valueOf(0)),
            eachPack.getPackJioCode());
        }
      }
      PrecomputedData sellingPriceData =
        PrecomputedData.builder()
          .jioCode(jioCode)
          .tenant(Tenant.AJIO_B2B)
          .pushedAt(System.currentTimeMillis())
          .status(PriceStatus.SUCCESS)
          .data(
            PriceForJioCodeDTO.builder()
              .jioCode(jioCode)
              .sellingPrices(sellingPriceDTOS)
              .cashDiscount(cashDiscount)
              .tax(taxPercentage)
              .markUpMarkDown(0.0)
              .markUpMarkDownType(ValueType.PERCENTAGE)
              .cashDiscountType(ValueType.PERCENTAGE)
              .tradeDiscountType(ValueType.PERCENTAGE)
              .taxType(ValueType.PERCENTAGE)
              .wsp(productPrice.getWspListPrice())
              .tradeDiscount(0.0)
              .revisedWsp(productPrice.getWspListPrice())
//                                            .sellingPrice(Precision.round(productPrice.getWspListPrice() - ((baseTradeDiscount * productPrice.getWspListPrice()) / 100.0) - cashDiscount,2))
              .sellingPrice(Precision.round(productPrice.getWspListPrice() - cashDiscount, 2))
              .mrp(productPrice.getMrp() != null ? productPrice.getMrp() : Double.valueOf(0))
              .build())
          .build();
      Optional<PrecomputedData> precomputedDataOptional =
        precomputedDataRepository.findFirstByJioCodeAndTenant(jioCode, Tenant.AJIO_B2B);
      if (precomputedDataOptional.isPresent()) {
        sellingPriceData.setId(precomputedDataOptional.get().getId());
      }
      precomputedDataRepository.save(sellingPriceData);
      return sellingPriceData;

    }
    return null;
  }

  private void processPricesWithoutTradeDiscounts(
    Double baseTradeDiscount,
    Map<String, SellingPriceDTO> sellingPrices,
    Set<String> stateCodes,
    Set<SellingPriceDTO> sellingPriceDTOS, Double mrp,
    String packJioCode) {
    Collection<SellingPriceDTO> sellingPriceDTOList = sellingPrices.values();
    // sellingPriceDTOS.addAll(sellingPriceDTOList);
    Map<String, Set<String>> processedStateMap = new HashMap<>();
    for (SellingPriceDTO sellingPriceDTO : sellingPriceDTOList) {
      Double priceTobeCheckedAgainst = !sellingPriceDTO.getMrp().equals(Double.valueOf(0)) ? sellingPriceDTO.getMrp() : sellingPriceDTO.getWsp();
      if (sellingPriceDTO.getSellingPrice() <= priceTobeCheckedAgainst) {
        sellingPriceDTOS.add(sellingPriceDTO);
        String key = sellingPriceDTO.getUserGroup();
        if (sellingPriceDTO.getState() != null)
          processedStateMap
            .computeIfAbsent(key, k -> new HashSet<>())
            .addAll(sellingPriceDTO.getState());
        sellingPriceDTO.setPackJioCode(packJioCode);
      }
    }
  }

  private void processTradeDiscounts(
    String jioCode,
    Map<String, SellingPriceDTO> sellingPrices,
    ProductPrice productPrice,
    double taxValue,
    Double cashDiscount,
    Set<String> stateCodes,
    Set<SellingPriceDTO> sellingPriceDTOS,
    TradeDiscount td,
    Double baseTradeDiscount,
    String packJioCode) {
    Set<String> processedStates = new HashSet<>();
    Long today = System.currentTimeMillis();
    boolean hasLocalTd = false;
    for (SellingPriceDTO sellingPriceDTO : sellingPrices.values()) {
      processedStates.clear();
      if (td.getStartDate() <= today && td.getEndDate() >= today) {
        for (TDValue discount : td.getTradeDiscounts()) {
          if (discount.getType().equals(TDType.LOCAL) && CollectionUtils.isEmpty(sellingPriceDTO.getRegion())) {
            hasLocalTd = true;
            tradeDiscountProcessor.process(
              TradeDiscountDTO.builder()
                .baseTradeDiscount(baseTradeDiscount)
                .stateCodes(stateCodes)
                .sellingPriceDTOS(sellingPriceDTOS)
                .processedStates(processedStates)
                .sellingPriceDTO(sellingPriceDTO)
                .discount(discount)
                .mrp(productPrice.getMrp() != null ? productPrice.getMrp() : Double.valueOf(0))
                .packJioCode(packJioCode)
                .build());
          } else if (discount.getType().equals(TDType.GLOBAL)){
            baseTradeDiscount = discount.getValue();
          }
        }
      }


      if (!CollectionUtils.isEmpty(sellingPriceDTO.getAppliedRules())
        && stateCodes.stream().anyMatch(state -> !processedStates.contains(state))) {
        SellingPriceDTO copyForRemainingStatesBaseTd = SerializationUtils.clone(sellingPriceDTO);
        if (!copyForRemainingStatesBaseTd.getAppliedRules().isEmpty()) {
          String ruleId = "";
          for (String id : copyForRemainingStatesBaseTd.getAppliedRules()) {
            ruleId = id;
          }

          Optional<PromotionRules> rule = promotionRulesRepository.findById(ruleId);
          String servLevel = rule.isPresent() ? rule.get().getServiceabilityLevel() : "";
          if (!servLevel.equalsIgnoreCase(String.valueOf(ServiceabilityLevel.STATE))) {
            //copyForRemainingStatesBaseTd.setMarkUpMarkDown(0.0);
            Set<String> remainingStates =
              stateCodes
                .stream()
                .filter(state -> !processedStates.contains(state))
                .collect(Collectors.toSet());

            priceUtil.buildSellingPriceDTO(
              copyForRemainingStatesBaseTd,
              sellingPriceDTOS,
              baseTradeDiscount,
              remainingStates,
              copyForRemainingStatesBaseTd.getRevisedWsp(), (productPrice.getMrp() != null ? productPrice.getMrp() : Double.valueOf(0)),
              packJioCode);
          } else if (servLevel.equalsIgnoreCase(String.valueOf(ServiceabilityLevel.STATE)) && !hasLocalTd) {

            priceUtil.buildSellingPriceDTO(
                    copyForRemainingStatesBaseTd,
                    sellingPriceDTOS,
                    baseTradeDiscount,
                    sellingPriceDTO.getState(),
                    copyForRemainingStatesBaseTd.getRevisedWsp(), (productPrice.getMrp() != null ? productPrice.getMrp() : Double.valueOf(0)),
                    packJioCode);
          }
        }
      }
    }
    if (baseTradeDiscount != null
      && baseTradeDiscount != 0.0
      && stateCodes.stream().anyMatch(state -> !processedStates.contains(state))) {
      Set<String> remainingStates = stateCodes
          .stream()
          .filter(state -> !processedStates.contains(state))
          .collect(Collectors.toSet());

      SellingPriceDTO sellingPriceDTO =
        SellingPriceDTO.builder()
          .jioCode(jioCode)
          .tax(taxValue)
          .cashDiscount(cashDiscount)
          .wsp(productPrice.getWspListPrice())
          .revisedWsp(productPrice.getWspListPrice())
          .markUpMarkDown(0.0)
          .build();
      priceUtil.buildSellingPriceDTO(
        sellingPriceDTO,
        sellingPriceDTOS,
        baseTradeDiscount,
        remainingStates,
        sellingPriceDTO.getWsp(), (productPrice.getMrp() != null ? productPrice.getMrp() : Double.valueOf(0)),
        packJioCode);
    }
  }

  protected void processSellingPricesFromRules(
    String jioCode,
    List<PromotionRules> rules,
    Map<String, SellingPriceDTO> sellingPrices,
    Set<String> hashKeys,
    ProductPrice productPrice,
    double taxValue,
    double taxPercentage,
    Double cashDiscount,
    Set<String> stateCodes) {
    logger.atInfo().log("COMPUTE PRICE : Processing selling price from rules for jioCode " + jioCode);

    if(CollectionUtils.isEmpty(rules)) { return; }
      for (PromotionRules rule : rules) {
        logger.atInfo().log("Processing selling price for rule_id " + rule.getId());
        RuleEntryDTO ruleEntryDTO =
          RuleEntryDTO.builder()
            .hashKeys(hashKeys)
            .rule(rule)
            .sellingPrices(sellingPrices)
            .productPrice(productPrice)
            .taxValue(taxPercentage)
            .cashDiscount(cashDiscount)
            .jiocode(jioCode)
            .stateCodes(stateCodes)
            .build();
        ruleEntryProcessor.process(ruleEntryDTO);
      }
    SellingPriceDTO sellingPriceDTO =
      SellingPriceDTO.builder()
        .jioCode(jioCode)
        .tax(taxPercentage)
        .taxType(ValueType.PERCENTAGE)
        .cashDiscount(cashDiscount)
        .state(stateCodes)
        .wsp(productPrice.getWspListPrice())
        .revisedWsp(productPrice.getWspListPrice())
        .sellingPrice(productPrice.getWspListPrice())
        .mrp(productPrice.getMrp() != null ? productPrice.getMrp() : Double.valueOf(0))
        .markUpMarkDownType(ValueType.PERCENTAGE)
        .markUpMarkDown(0.0)
        .tradeDiscountType(ValueType.PERCENTAGE)
        .tradeDiscount(0.0)
        .cashDiscountType(ValueType.PERCENTAGE)
        .build();
    sellingPrices.put(CommonConstant.GENERIC, sellingPriceDTO);
  }

  protected Set<String> getStateCodes() {
    return stateMasterRepository
            .findAll()
            .stream()
            .map(StateMaster::getCode)
            .collect(Collectors.toSet());
  }

  protected List<PromotionRules> getRulesApplicableForProduct(Products product) {
    List<String> pdtStyles = product.getStyleCodes();
    pdtStyles.add(null);

    return promotionRulesRepository.findByProductCategoryAttribute(
            product.getL1(),
            product.getL2(),
            product.getL3(),
            brandService.getBrandUidFromName(product.getBrand()),
            pdtStyles,
            System.currentTimeMillis(),
            System.currentTimeMillis() + FIFTEEN_MINUTES_IN_MS,
            List.of(com.jio.dms.pricing.ajio.constant.CommonConstant.RETAILER,
                    com.jio.dms.pricing.ajio.constant.CommonConstant.WHOLESALE_STORE,
                    com.jio.dms.pricing.ajio.constant.CommonConstant.WHOLESALE_PROGRAM));
  }

  protected List<ImpactPromotionRules> getRulesApplicableForProductForCurrentSheet(Products product, String sheetId) {
    List<String> pdtStyles = product.getStyleCodes();
    pdtStyles.add(null);

    return impactPromotionRulesRepository.findByProductAttrAndSheetId(
            product.getL1(),
            product.getL2(),
            product.getL3(),
            brandService.getBrandUidFromName(product.getBrand()),
            pdtStyles,
            List.of(com.jio.dms.pricing.ajio.constant.CommonConstant.RETAILER,
                    com.jio.dms.pricing.ajio.constant.CommonConstant.WHOLESALE_STORE,
                    com.jio.dms.pricing.ajio.constant.CommonConstant.WHOLESALE_PROGRAM),
            List.of(sheetId),
            CommonConstants.AJIO_B2B_TENANT_NAME,
            product.getJioCode());
  }


}
