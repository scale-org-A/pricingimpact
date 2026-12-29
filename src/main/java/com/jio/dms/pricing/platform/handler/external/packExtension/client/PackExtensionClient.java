package com.jio.dms.pricing.platform.handler.external.packExtension.client;

import com.jio.dms.pricing.platform.handler.external.packExtension.model.VariantDetailsResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "PackExtensionClient", url = "${packExtension.baseurl}")
public interface PackExtensionClient {

  @GetMapping(value = "/api/v1/pack/{packJioCode}/variants")
  ResponseEntity<VariantDetailsResponse> getVariantDetails(@PathVariable("packJioCode") String packJioCode, @RequestHeader("X-SIGNATURE") String hmacSignature);

}
