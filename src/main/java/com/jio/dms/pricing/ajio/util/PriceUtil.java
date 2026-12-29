package com.jio.dms.pricing.ajio.util;

import com.jio.dms.pricing.platform.enums.ValueType;
import com.jio.dms.pricing.platform.repository.dto.SellingPriceDTO;

import java.util.Set;

import com.jio.dms.pricing.platform.util.CommonUtil;
import org.apache.commons.math3.util.Precision;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

@Component
public class PriceUtil {

  public void buildSellingPriceDTO(
      SellingPriceDTO sellingPriceDTO,
      Set<SellingPriceDTO> sellingPriceDTOS,
      Double tradeDiscount,
      Set<String> states,
      Double basePrice,
      Double mrp,
      String packJioCode) {
    SellingPriceDTO dto = sellingPriceDTO.clone();
    if (CollectionUtils.isEmpty(states)) {
      return;
    }
    if(dto.getUpdatedTime()==null)
      dto.setUpdatedTime(System.currentTimeMillis());

    dto.setTradeDiscount(tradeDiscount);
    if(CollectionUtils.isEmpty(dto.getRegion()) && CollectionUtils.isEmpty(dto.getPincode())) {
      dto.setState(states);
    }
    dto.setTradeDiscountType(ValueType.PERCENTAGE);
    double sellingPrice =
        basePrice - ((dto.getTradeDiscount()*basePrice)/100.0) - ((dto.getCashDiscount()*basePrice)/100.0);
    dto.setSellingPrice(Precision.round(sellingPrice, 2));
    dto.setTaxType(ValueType.PERCENTAGE);
    dto.setMarkUpMarkDownType(ValueType.PERCENTAGE);
    dto.setCashDiscountType(ValueType.PERCENTAGE);
    dto.setPackJioCode(packJioCode);

    Double maxRetailPrice = mrp != null ? mrp : Double.valueOf(0);
    Double priceTobeCheckedAgainst = !maxRetailPrice.equals((double) 0) ? maxRetailPrice : dto.getWsp();
    if(sellingPrice <= priceTobeCheckedAgainst) {
      dto.setMrp(maxRetailPrice);
      sellingPriceDTOS.add(dto);
    }
  }
}
