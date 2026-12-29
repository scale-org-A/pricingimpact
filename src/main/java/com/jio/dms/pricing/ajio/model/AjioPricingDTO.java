package com.jio.dms.pricing.ajio.model;

import com.jio.dms.pricing.platform.model.PricingDTO;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
public class AjioPricingDTO extends PricingDTO {

  private VMSPricingDTO vmsPricingDTO;
}
