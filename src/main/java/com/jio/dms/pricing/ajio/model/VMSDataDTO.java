package com.jio.dms.pricing.ajio.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import lombok.extern.jackson.Jacksonized;

@Getter
@Setter
@Builder
@Jacksonized
@Data
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class VMSDataDTO {

  private VMSPricingDTO price;
}
