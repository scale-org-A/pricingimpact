package com.jio.dms.pricing.ajio.processor;

import com.jio.dms.pricing.platform.enums.PriceStatus;
import com.jio.dms.pricing.platform.enums.ServiceabilityLevel;
import com.jio.dms.pricing.platform.enums.ValueType;
import com.jio.dms.pricing.platform.model.RuleEntryDTO;
import com.jio.dms.pricing.platform.processor.Processor;
import com.jio.dms.pricing.platform.repository.dto.SellingPriceDTO;
import com.jio.dms.pricing.platform.repository.model.ProductPrice;
import com.jio.dms.pricing.platform.repository.model.PromotionRules;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Component("ruleEntryProcessor")
@RequiredArgsConstructor
@Slf4j
public class RuleEntryProcessor implements Processor<RuleEntryDTO> {

  @Override
  public void process(RuleEntryDTO data) {
    processPriceFromRule(
      data.getSellingPrices(),
      data.getHashKeys(),
      data.getProductPrice(),
      data.getTaxValue(),
      data.getCashDiscount(),
      data.getJiocode(),
      data.getRule(),
      data.getStateCodes());
  }

  private void processPriceFromRule(
    Map<String, SellingPriceDTO> sellingPrices,
    Set<String> hashKeys,
    ProductPrice productPrice,
    double taxValue,
    Double cashDiscount,
    String jiocode,
    PromotionRules rule,
    Set<String> stateCodes) {
    SellingPriceDTO sellingPriceDTO = new SellingPriceDTO();
    String hash = rule.getUserGroup();
    sellingPriceDTO.setUserGroup(rule.getUserGroup());
    if (ServiceabilityLevel.STATE.name().equalsIgnoreCase(rule.getServiceabilityLevel())) {
      hash = hash + "." + rule.getServiceabilityValue();
      sellingPriceDTO.setState(rule.getServiceabilityValue());
    }
    if (ServiceabilityLevel.PINCODE.name().equalsIgnoreCase(rule.getServiceabilityLevel())) {
      hash = hash + "." + rule.getServiceabilityValue();
      sellingPriceDTO.setPincode(rule.getServiceabilityValue());
//      sellingPriceDTO.setState(stateCodes);
    }

    if (ServiceabilityLevel.REGION.name().equalsIgnoreCase(rule.getServiceabilityLevel())) {
      hash = hash + "." + rule.getServiceabilityValue();
      sellingPriceDTO.setRegion(rule.getServiceabilityValue());
//      sellingPriceDTO.setState(stateCodes);
    }

    if (ServiceabilityLevel.NATIONAL.name().equalsIgnoreCase(rule.getServiceabilityLevel())) {
      hash = hash + "." + rule.getServiceabilityValue();
      sellingPriceDTO.setState(stateCodes);
    }

    if (!hashKeys.contains(hash)) {
      Double markupValue = rule.getValue();

      sellingPriceDTO.setWsp(productPrice.getWspListPrice());
      sellingPriceDTO.setMarkUpMarkDown(markupValue);
      sellingPriceDTO.setJioCode(jiocode);
      sellingPriceDTO.setRevisedWsp(
        productPrice.getWspListPrice()
          + calculatePriceValuePercentageChange(productPrice.getWspListPrice(), markupValue));
      sellingPriceDTO.setTradeDiscount(0.0);
      sellingPriceDTO.setTax(taxValue);
      sellingPriceDTO.setCashDiscount(cashDiscount);
      sellingPriceDTO.setUpdatedTime(rule.getUpdatedTime());
      sellingPriceDTO.setAppliedRules(Set.of(rule.getId()));
      sellingPriceDTO.setStatus(PriceStatus.SUCCESS);
      sellingPriceDTO.setTaxType(ValueType.PERCENTAGE);
      sellingPriceDTO.setTradeDiscountType(ValueType.PERCENTAGE);
      sellingPriceDTO.setMarkUpMarkDownType(ValueType.PERCENTAGE);
      sellingPriceDTO.setCashDiscountType(ValueType.PERCENTAGE);
      sellingPriceDTO.setMrp(productPrice.getMrp());
      Double sellingPrice =
        sellingPriceDTO.getRevisedWsp() - ((sellingPriceDTO.getTradeDiscount() * sellingPriceDTO.getRevisedWsp()) / 100.0) - ((sellingPriceDTO.getCashDiscount() * sellingPriceDTO.getRevisedWsp()) / 100.0);
      sellingPriceDTO.setSellingPrice(sellingPrice);
      sellingPrices.put(hash, sellingPriceDTO);
      hashKeys.add(hash);
      return;
    }
    SellingPriceDTO pdto = sellingPrices.get(hash);
    if (pdto.getUpdatedTime() != null
      && rule.getUpdatedTime() != null
      && rule.getUpdatedTime() > pdto.getUpdatedTime()) {
      Double markupValue = rule.getValue();

      pdto.setWsp(productPrice.getWspListPrice());
      pdto.setMarkUpMarkDown(markupValue);
      pdto.setJioCode(jiocode);
      pdto.setRevisedWsp(
        productPrice.getWspListPrice()
          + calculatePriceValuePercentageChange(productPrice.getWspListPrice(), markupValue));
      pdto.setTradeDiscount(0.0);
      pdto.setTax(taxValue);
      pdto.setCashDiscount(cashDiscount);
      pdto.setUpdatedTime(rule.getUpdatedTime());
      pdto.setAppliedRules(Set.of(rule.getId()));
      pdto.setStatus(PriceStatus.SUCCESS);
      pdto.setTaxType(ValueType.PERCENTAGE);
      pdto.setTradeDiscountType(ValueType.PERCENTAGE);
      pdto.setMarkUpMarkDownType(ValueType.PERCENTAGE);
      pdto.setCashDiscountType(ValueType.PERCENTAGE);
      pdto.setMrp(productPrice.getMrp());
      Double sellingPrice = pdto.getRevisedWsp() - pdto.getTradeDiscount() - cashDiscount;
      pdto.setSellingPrice(sellingPrice);
      sellingPrices.put(hash, pdto);
    }
  }

  public Double calculatePriceValuePercentageChange(Double basePrice, Double percentageValue) {
    return (percentageValue / 100) * basePrice;
  }
}
