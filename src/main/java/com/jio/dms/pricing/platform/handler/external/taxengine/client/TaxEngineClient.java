package com.jio.dms.pricing.platform.handler.external.taxengine.client;

import com.jio.dms.pricing.platform.handler.external.taxengine.model.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "TaxEngineClient", url = "${taxengine.baseurl}")
public interface TaxEngineClient {

  @PostMapping(value = "/cockpit/listHsnTaxDetailV2", consumes = "application/json", produces = "application/json")
  ResponseEntity<TaxEngineResponseDTO> fetchTaxForHsn(TaxEngineRequest request);

  @PostMapping(value = "/calculateTax", consumes = "application/json", produces = "application/json")
  ResponseEntity<TaxBreakUpResponse> getTaxBreakUp(TaxBreakUpRequest request);

}
