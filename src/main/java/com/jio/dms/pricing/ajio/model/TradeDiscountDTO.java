package com.jio.dms.pricing.ajio.model;

import com.jio.dms.pricing.ajio.processor.AjioPriceCalculationProcessor;
import com.jio.dms.pricing.platform.repository.dto.SellingPriceDTO;
import com.jio.dms.pricing.platform.repository.model.TDValue;
import java.util.Set;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class TradeDiscountDTO {

  private Set<String> stateCodes;
  private Set<SellingPriceDTO> sellingPriceDTOS;
  private Double baseTradeDiscount;
  private Set<String> processedStates;
  private SellingPriceDTO sellingPriceDTO;
  private TDValue discount;
  private Double mrp;
  private String packJioCode;
  private AjioPriceCalculationProcessor ajioPriceCalculationProcessor;
}
