package com.jio.dms.pricing.ajio.processor;

import com.jio.dms.pricing.ajio.util.TaxUtil;
import com.jio.dms.pricing.platform.enums.PriceStatus;
import com.jio.dms.pricing.platform.enums.ServiceabilityLevel;
import com.jio.dms.pricing.platform.enums.ValueType;
import com.jio.dms.pricing.platform.handler.external.packExtension.model.ProductInfo;
import com.jio.dms.pricing.platform.model.RuleEntryDTO;
import com.jio.dms.pricing.platform.processor.Processor;
import com.jio.dms.pricing.platform.repository.BrandMappingMongoRepository;
import com.jio.dms.pricing.platform.repository.ProductsRepository;
import com.jio.dms.pricing.platform.repository.dto.DistSellingPriceProcessDTO;
import com.jio.dms.pricing.platform.repository.model.BrandMapping;
import com.jio.dms.pricing.platform.repository.model.ProductPrice;
import com.jio.dms.pricing.platform.repository.model.Products;
import com.jio.dms.pricing.platform.repository.model.PromotionRules;
import com.jio.dms.pricing.platform.util.CommonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;

@Component("distRuleEntryProcessor")
@RequiredArgsConstructor
@Slf4j
public class DistRuleEntryProcessor implements Processor<RuleEntryDTO> {
    private static final Logger logger = LoggerFactory.getLogger(DistRuleEntryProcessor.class.getName());
    private final BrandMappingMongoRepository brandMappingMongoRepository;
    private final ProductsRepository productsRepository;
    private final TaxUtil taxUtil;

    public static DistSellingPriceProcessDTO getValueForLowestKey(Map<Integer, DistSellingPriceProcessDTO> map) {
        if (map.isEmpty()) {
            return null;
        }
        int minKey = Integer.MAX_VALUE;
        Object valueForMinKey = null;
        for (Map.Entry<Integer, DistSellingPriceProcessDTO> entry : map.entrySet()) {
            int key = entry.getKey();
            if (key < minKey) {
                minKey = key;
                valueForMinKey = entry.getValue();
            }
        }
        return (DistSellingPriceProcessDTO) valueForMinKey;
    }

  @Override
  public void process(RuleEntryDTO data) {
    /*processPriceFromRule(
        data.getProductPrice(),
        data.getTaxValue(),
        data.getJioCode(),
        data.getApplicableRules(),
        data.getStateCodes());*/
  }

    public List<DistSellingPriceProcessDTO> processPriceFromRule(
            ProductPrice pdtPrice,
            String jiocode,
            List<PromotionRules> applicableRules,
            Set<String> stateCodes,
            Double unitMrpWithoutTax,
            ProductInfo productInfo,
            Products product) {
        logger.atInfo().log("Processing price from rules started for jioCode: {}", jiocode);
    List<DistSellingPriceProcessDTO> possiblePricings = new ArrayList<>();
    try {
        String brandRegex = "^" + product.getBrand() + "$";
        Optional<BrandMapping> brandDetails = brandMappingMongoRepository.findByBrandNameIgnoreCase(brandRegex);
        String brandName = "";
        if (brandDetails.isPresent())
          brandName = brandDetails.get().getBrandUID();
        Map<String, List<DistSellingPriceProcessDTO>> hashAndItsConflictRules = new HashMap<>();
        for (PromotionRules rule : applicableRules) {
          DistSellingPriceProcessDTO priceObj = new DistSellingPriceProcessDTO();
          String ruleHash =  rule.getUserGroup();
          priceObj.setUserGroup(rule.getUserGroup());
          priceObj.setMerchantCohort(rule.getServiceabilityValue().iterator().next());
          priceObj.setMrp(pdtPrice.getMrp());
          priceObj.setAppliedRules(Set.of(rule.getId()));
          if (ServiceabilityLevel.STATE.name().equalsIgnoreCase(rule.getServiceabilityLevel())) {
            List<String> sortedList = new ArrayList<>(rule.getServiceabilityValue());
            Collections.sort(sortedList);
            ruleHash = ruleHash + "." + sortedList;
            priceObj.setState(rule.getServiceabilityValue());
            priceObj.setServLevel(ServiceabilityLevel.STATE);
          }
          if (ServiceabilityLevel.PINCODE.name().equalsIgnoreCase(rule.getServiceabilityLevel())) {
            List<String> sortedList = new ArrayList<>(rule.getServiceabilityValue());
            Collections.sort(sortedList);
            ruleHash = ruleHash + "." + sortedList;
            priceObj.setPincode(rule.getServiceabilityValue());
            priceObj.setState(stateCodes);
            priceObj.setServLevel(ServiceabilityLevel.PINCODE);
          }
          if (ServiceabilityLevel.REGION.name().equalsIgnoreCase(rule.getServiceabilityLevel())) {
            List<String> sortedList = new ArrayList<>(rule.getServiceabilityValue());
            Collections.sort(sortedList);
            ruleHash = ruleHash + "." + sortedList;
            priceObj.setRegion(rule.getServiceabilityValue());
            priceObj.setState(stateCodes);
            priceObj.setServLevel(ServiceabilityLevel.REGION);
          }
          if (ServiceabilityLevel.NATIONAL.name().equalsIgnoreCase(rule.getServiceabilityLevel())) {
            ruleHash = ruleHash + "." + rule.getServiceabilityValue();
            priceObj.setState(stateCodes);
            priceObj.setServLevel(ServiceabilityLevel.NATIONAL);
          }
          if (ServiceabilityLevel.MERCHANTCOHORT.serviceability.equalsIgnoreCase(rule.getServiceabilityLevel())) {
            ruleHash = ruleHash + "." + rule.getServiceabilityValue();
            priceObj.setState(stateCodes);
            priceObj.setMerchantCohort(rule.getServiceabilityValue().stream().findFirst().get());
            priceObj.setServLevel(ServiceabilityLevel.MERCHANTCOHORT);
          }
          if (hashAndItsConflictRules.containsKey(ruleHash)) {
            //add to list of hashAndObjects
            List<DistSellingPriceProcessDTO> conflictingRules = hashAndItsConflictRules.get(ruleHash);
            setPriceObj(priceObj, rule, pdtPrice, unitMrpWithoutTax, productInfo.getQuantity(), productInfo.getHsn());
            conflictingRules.add(priceObj);
          } else {
            // add new entry to hashAndObjects
            List<DistSellingPriceProcessDTO> conflictingRules = new ArrayList<>();
            setPriceObj(priceObj, rule, pdtPrice, unitMrpWithoutTax, productInfo.getQuantity(), productInfo.getHsn());
            conflictingRules.add(priceObj);
            hashAndItsConflictRules.put(ruleHash, conflictingRules);
          }
        }

        for (Map.Entry<String, List<DistSellingPriceProcessDTO>> oneType : hashAndItsConflictRules.entrySet()) {
          List<DistSellingPriceProcessDTO> conflictingRules = oneType.getValue();
          Map<Integer, DistSellingPriceProcessDTO> prices = new HashMap<>();
          for (DistSellingPriceProcessDTO obj : conflictingRules) {
//            if (CommonUtil.isPresent(obj.getStyle()) && obj.getAbsolutePrice() != null && obj.getAbsolutePrice() != 0.0 && product.getStyleCodes().contains(obj.getStyle())) {
//              prices.put(1, obj);
//            }
            if(CommonUtil. isPresent(obj.getArticleId())){
                prices.put(1, obj);
            }
            else if (CommonUtil.isPresent(obj.getStyle()) && CommonUtil.isNullOrBlank(obj.getBrand()) &&
                CommonUtil.isNullOrBlank(obj.getL3()) && CommonUtil.isNullOrBlank(obj.getL2())
                && CommonUtil.isNullOrBlank(obj.getL1()) && product.getStyleCodes().contains(obj.getStyle())) {
              prices.put(2, obj);
            } else if (!CommonUtil.isNullOrBlank(obj.getBrand()) && !CommonUtil.isNullOrBlank(obj.getL3())
                && !CommonUtil.isNullOrBlank(obj.getL2()) && !CommonUtil.isNullOrBlank(obj.getL1())
                && obj.getBrand().equalsIgnoreCase(brandName) && obj.getL1().equalsIgnoreCase(product.getL1())
                && obj.getL2().equalsIgnoreCase(product.getL2()) && obj.getL3().equalsIgnoreCase(product.getL3())) {
              prices.put(3, obj);
            } else if (!CommonUtil.isNullOrBlank(obj.getBrand()) && !CommonUtil.isNullOrBlank(obj.getL3())
                && CommonUtil.isNullOrBlank(obj.getL2()) && !CommonUtil.isNullOrBlank(obj.getL1())
                && obj.getBrand().equalsIgnoreCase(brandName) && obj.getL1().equalsIgnoreCase(product.getL1())
                && obj.getL3().equalsIgnoreCase(product.getL3())) {
              prices.put(4, obj);
            } else if (!CommonUtil.isNullOrBlank(obj.getBrand()) && !CommonUtil.isNullOrBlank(obj.getL3())
                && !CommonUtil.isNullOrBlank(obj.getL2()) && CommonUtil.isNullOrBlank(obj.getL1())
                && obj.getBrand().equalsIgnoreCase(brandName)
                && obj.getL2().equalsIgnoreCase(product.getL2()) && obj.getL3().equalsIgnoreCase(product.getL3())) {
              prices.put(5, obj);
            } else if (!CommonUtil.isNullOrBlank(obj.getBrand()) && !CommonUtil.isNullOrBlank(obj.getL3())
                && CommonUtil.isNullOrBlank(obj.getL2()) && CommonUtil.isNullOrBlank(obj.getL1())
                && obj.getBrand().equalsIgnoreCase(brandName) && obj.getL3().equalsIgnoreCase(product.getL3())) {
              prices.put(6, obj);
            } else if (!CommonUtil.isNullOrBlank(obj.getBrand()) && CommonUtil.isNullOrBlank(obj.getL3())
                && !CommonUtil.isNullOrBlank(obj.getL2()) && !CommonUtil.isNullOrBlank(obj.getL1())
                && obj.getBrand().equalsIgnoreCase(brandName) && obj.getL1().equalsIgnoreCase(product.getL1())
                && obj.getL2().equalsIgnoreCase(product.getL2())) {
              prices.put(7, obj);
            } else if (!CommonUtil.isNullOrBlank(obj.getBrand()) && CommonUtil.isNullOrBlank(obj.getL3())
                && !CommonUtil.isNullOrBlank(obj.getL2()) && CommonUtil.isNullOrBlank(obj.getL1())
                && obj.getL2().equalsIgnoreCase(product.getL2())) {
              prices.put(8, obj);
            } else if (!CommonUtil.isNullOrBlank(obj.getBrand()) && CommonUtil.isNullOrBlank(obj.getL3())
                && CommonUtil.isNullOrBlank(obj.getL2()) && !CommonUtil.isNullOrBlank(obj.getL1())
                && obj.getBrand().equalsIgnoreCase(brandName) && obj.getL1().equalsIgnoreCase(product.getL1())) {
              prices.put(9, obj);
            } else if (!CommonUtil.isNullOrBlank(obj.getBrand()) && CommonUtil.isNullOrBlank(obj.getL3())
                && CommonUtil.isNullOrBlank(obj.getL2()) && CommonUtil.isNullOrBlank(obj.getL1())
                && obj.getBrand().equalsIgnoreCase(brandName)) {
              prices.put(10, obj);
            } else if (CommonUtil.isNullOrBlank(obj.getBrand()) && !CommonUtil.isNullOrBlank(obj.getL3())
                && !CommonUtil.isNullOrBlank(obj.getL2()) && !CommonUtil.isNullOrBlank(obj.getL1())
                && obj.getL1().equalsIgnoreCase(product.getL1())
                && obj.getL2().equalsIgnoreCase(product.getL2()) && obj.getL3().equalsIgnoreCase(product.getL3())) {
              prices.put(11, obj);
            } else if (CommonUtil.isNullOrBlank(obj.getBrand()) && !CommonUtil.isNullOrBlank(obj.getL3())
                && CommonUtil.isNullOrBlank(obj.getL2()) && !CommonUtil.isNullOrBlank(obj.getL1())
                && obj.getL1().equalsIgnoreCase(product.getL1()) && obj.getL3().equalsIgnoreCase(product.getL3())) {
              prices.put(12, obj);
            } else if (CommonUtil.isNullOrBlank(obj.getBrand()) && !CommonUtil.isNullOrBlank(obj.getL3())
                && !CommonUtil.isNullOrBlank(obj.getL2()) && CommonUtil.isNullOrBlank(obj.getL1())
                && obj.getL2().equalsIgnoreCase(product.getL2()) && obj.getL3().equalsIgnoreCase(product.getL3())) {
              prices.put(13, obj);
            } else if (CommonUtil.isNullOrBlank(obj.getBrand()) && !CommonUtil.isNullOrBlank(obj.getL3())
                && CommonUtil.isNullOrBlank(obj.getL2()) && CommonUtil.isNullOrBlank(obj.getL1())
                && obj.getL3().equalsIgnoreCase(product.getL3())) {
              prices.put(14, obj);
            } else if (CommonUtil.isNullOrBlank(obj.getBrand()) && CommonUtil.isNullOrBlank(obj.getL3())
                && !CommonUtil.isNullOrBlank(obj.getL2()) && !CommonUtil.isNullOrBlank(obj.getL1())
                && obj.getL1().equalsIgnoreCase(product.getL1()) && obj.getL2().equalsIgnoreCase(product.getL2())) {
              prices.put(15, obj);
            } else if (CommonUtil.isNullOrBlank(obj.getBrand()) && CommonUtil.isNullOrBlank(obj.getL3())
                && !CommonUtil.isNullOrBlank(obj.getL2()) && CommonUtil.isNullOrBlank(obj.getL1())
                && obj.getL2().equalsIgnoreCase(product.getL2())) {
              prices.put(16, obj);
            } else if (CommonUtil.isNullOrBlank(obj.getBrand()) && CommonUtil.isNullOrBlank(obj.getL3())
                && CommonUtil.isNullOrBlank(obj.getL2()) && !CommonUtil.isNullOrBlank(obj.getL1())
                && obj.getL1().equalsIgnoreCase(product.getL1())) {
              prices.put(17, obj);
            }
          }
          DistSellingPriceProcessDTO dto = getValueForLowestKey(prices);
          possiblePricings.add(dto);
        }
    } catch (Exception e) {
      logger.atError()
          .addKeyValue("jioCode", jiocode)
          .log("Error while computing the prices for jioCode", e);
    }
    return possiblePricings;
  }

    private void setPriceObj(DistSellingPriceProcessDTO priceObj, PromotionRules rule, ProductPrice pdtPrice, Double unitMrpWithoutTax, int quantity, String hsnCode) {
        try {
            priceObj.setUpdatedTime(rule.getUpdatedTime());
            priceObj.setUpdatedTime(rule.getUpdatedTime());
            priceObj.setAppliedRules(Set.of(rule.getId()));
            priceObj.setArticleId(rule.getArticleId());
            priceObj.setStatus(PriceStatus.SUCCESS);
            priceObj.setRetailerMargin(rule.getRetailerMargin());
            priceObj.setRetailerMarginType(ValueType.PERCENTAGE);
            priceObj.setAddScheme(rule.getAdditionalScheme());
            priceObj.setAddSchemeType(ValueType.PERCENTAGE);
            priceObj.setFinalDistMargin(rule.getFinalDistributorMargin());
            priceObj.setFinalDistMarginType(ValueType.PERCENTAGE);

            priceObj.setTaxType(ValueType.PERCENTAGE);

            Double retailerMarginValue = unitMrpWithoutTax * rule.getRetailerMargin() / 100;
            Double rlp = rule.getAbsolutePrice() == null || rule.getAbsolutePrice() == 0 ?
                    unitMrpWithoutTax - (unitMrpWithoutTax * rule.getRetailerMargin() / 100) : 0;
            Double retailerSchemeAmount = rlp * priceObj.getAddScheme() / 100;
            Double landingPrice = rlp / (1 + rule.getFinalDistributorMargin() / 100);
            Double distMarginPrice = landingPrice - (landingPrice * rule.getFinalDistributorMargin() / 100);

            Double finalDistMarginValue = rule.getAbsolutePrice() == null || rule.getAbsolutePrice() == 0 ? ((landingPrice * rule.getFinalDistributorMargin() / 100) * quantity) : unitMrpWithoutTax * quantity - rule.getAbsolutePrice();
            Double ptdWithScaledGst = landingPrice - retailerSchemeAmount;

            Double taxPercentageForUnitLandingPrice = taxUtil.getTaxFromTraffic(landingPrice, hsnCode);
            Double taxForUnitLandingPrice = landingPrice * taxPercentageForUnitLandingPrice / 100;
            Double unitLandingPriceWithTax = landingPrice + taxForUnitLandingPrice;
            Double packLandingPriceWithTax = unitLandingPriceWithTax * quantity;
            priceObj.setStrikeOutPrice(validatePrice(packLandingPriceWithTax));

            priceObj.setRetailerMarginValue(validatePrice(retailerMarginValue) * quantity);
            priceObj.setRlp(validatePrice(rlp) * quantity);
            priceObj.setRetailerSchemeAmt(validatePrice(retailerSchemeAmount) * quantity);
            priceObj.setLandingPrice(validatePrice(landingPrice) * quantity);
            priceObj.setDistMarginPrice(validatePrice(distMarginPrice) * quantity);

            priceObj.setFinalDistMarginValue(validatePrice(finalDistMarginValue));

            priceObj.setPtdWithScaledGST(validatePrice(ptdWithScaledGst) * quantity);

            Map<String, Double> result = getPackPTD(ptdWithScaledGst, quantity, hsnCode);
            Double packPtdWithTax = result.get("packPtdWithTax");
            Double totalTax = result.get("totalTax");
            Double taxPercentageForUnitPtd = result.get("taxPercentageForUnitPtd");

            priceObj.setPtdWithCorrectGST(validatePrice(packPtdWithTax));
            priceObj.setTaxGstPercentage(taxPercentageForUnitPtd);
            priceObj.setTax(totalTax);

            priceObj.setGstScaledDownValue(validatePrice(priceObj.getPtdWithScaledGST() - priceObj.getPtdWithCorrectGST()));
            priceObj.setMrp(pdtPrice.getMrp());
            priceObj.setStyle(rule.getStyle());
            priceObj.setBrand(rule.getBrand());
            priceObj.setL1(rule.getL1());
            priceObj.setL2(rule.getL2());
            priceObj.setL3(rule.getL3());
            priceObj.setArticleId(rule.getArticleId());
            priceObj.setAbsolutePrice(rule.getAbsolutePrice());
        } catch (Exception e) {
            logger.atError()
                    .log("Error while computing the prices", e);
            throw e;
        }
    }

    private Map<String, Double> getPackPTD(Double unitPtdWithoutGst, int quantity, String hsnCode) {
        Double taxPercentageForUnitPtd = taxUtil.getTaxFromTraffic(unitPtdWithoutGst, hsnCode);
        Double taxOnUnitPtd = unitPtdWithoutGst * taxPercentageForUnitPtd / 100;
        Double unitPtdWithTax = unitPtdWithoutGst + taxOnUnitPtd;
        Double packPtdWithTax = unitPtdWithTax * quantity;
        Double totalTax = taxOnUnitPtd * quantity;

        Map<String, Double> result = new HashMap<>();
        result.put("packPtdWithTax", packPtdWithTax);
        result.put("totalTax", totalTax);
        result.put("taxPercentageForUnitPtd", taxPercentageForUnitPtd);

        return result;
    }

    public static double validatePrice(double number) {
        if (number < 0) {
            return 0;
        } else {
            return number;
        }
    }

}
