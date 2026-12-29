package com.jio.dms.pricing.platform.repository.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "jiocode_price_computation_log")
@Getter
@Setter
@Builder
public class JioCodePriceComputationLog {
  private static final long serialVersionUID = 1L;

  @Id
  private String id;
  private String ruleId;
  private String userGroup;
  private Double mUpDown;
  private String jioCode;
  private Double tradeDiscount;
  private Double revisedWSP;
  private String packJioCode;
  private Long createdAt;
  private Double finalDistMargin;
  private Double addScheme;
  private Double priceWoGst;
  private Double rlpWoGst;
  private Double landingPrice;
  private Double distMarginPrice;
  private Double retailerMargin;

}
