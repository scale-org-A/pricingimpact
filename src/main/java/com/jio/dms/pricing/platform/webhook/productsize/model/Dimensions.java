package com.jio.dms.pricing.platform.webhook.productsize.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@RequiredArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Dimensions {
  private String itemDimensionsUnitOfMeasure;
  private int itemHeight;
  private int itemLength;
  private int itemWeight;
  private String itemWeightUnitOfMeasure;
  private int itemWidth;
}
