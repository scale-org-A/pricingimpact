package com.jio.dms.pricing.platform.handler.external.taxengine.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class TaxEngineHsnRequest{

  private String price;
  private String hsnCode;
  private String orderLineNumber;
}
