package com.jio.dms.pricing.platform.model;

import com.jio.dms.pricing.platform.repository.dto.DistSellingPriceDTO;
import com.jio.dms.pricing.platform.repository.dto.SellingPriceDTO;
import com.jio.dms.pricing.platform.repository.model.ProductPrice;
import com.jio.dms.pricing.platform.repository.model.PromotionRules;

import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class RuleEntryDTO {

  private Map<String, SellingPriceDTO> sellingPrices;
  private Map<String, DistSellingPriceDTO> distSellingPrices;
  private Set<String> hashKeys;
  private ProductPrice productPrice;
  private Double taxValue;
  private Double cashDiscount;
  private PromotionRules rule;
  private List<PromotionRules> applicableRules;
  private String jiocode;
  private Set<String> stateCodes;
}
