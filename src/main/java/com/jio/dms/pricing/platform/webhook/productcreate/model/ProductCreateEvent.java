package com.jio.dms.pricing.platform.webhook.productcreate.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.jio.dms.pricing.platform.webhook.model.Event;
import com.sdk.platform.catalog.CatalogPlatformModels;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductCreateEvent {

  private Event event;
  private String companyId;
  private Payload payload;

  @Getter
  @Setter
  @Builder
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class Payload {
    private CatalogPlatformModels.Product product;
  }
}
