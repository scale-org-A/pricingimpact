package com.jio.dms.pricing.platform.handler.external.onboarding.client;

import com.jio.dms.pricing.platform.handler.external.onboarding.model.MerchantDetailResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "OnboardingClient", url = "${onboarding.baseurl}")
public interface OnboardingClient {

  @GetMapping(value = "uds/api/v1/partners/search")
  ResponseEntity<MerchantDetailResponse> fetchMerchantDetails(@RequestParam String prmId);

  @GetMapping(value = "uds/api/v1/partners/cohorts")
  ResponseEntity<MerchantDetailResponse> getMerchantCohorts(@RequestParam String prmId);
}
