package com.jio.dms.pricing.platform.handler.external.taxengine.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TaxEngineRequest {

  private List<TaxEngineHsnRequest> hsnTaxDetailRequest;
  private TaxBreakUpRequest taxBreakUpRequest;
}
