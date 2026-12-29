package com.jio.dms.pricing.platform.ingestor.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.jio.dms.pricing.ajio.model.VMSPricingDTO;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.extern.jackson.Jacksonized;

@Getter
@Setter
@ToString
@Jacksonized
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class HybrisAckDTO {
  private VMSPricingDTO.ListingPriceInfo.ListingHeader header;
  private ListingBody body;

  @Getter
  @Setter
  @ToString
  @Jacksonized
  @Builder
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class ListingBody {
    private String jioCode;
    private String status;
    private String message;
  }

}
