package com.jio.dms.pricing.platform.webhook.productsize.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@RequiredArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductSizeEvent {

  @JsonProperty("company_id")
  private String companyId;
  private List<String> contains;
  private Event event;
  private Payload payload;

  @Getter
  @Setter
  @Builder
  @AllArgsConstructor
  @RequiredArgsConstructor
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class Event {
    private String category;
    private Long createdTimestamp;
    private String id;
    private String name;
    private List<String> traceId;
    private String type;
    private String version;
  }

  @Getter
  @Setter
  @Builder
  @AllArgsConstructor
  @RequiredArgsConstructor
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class Payload {
    @JsonProperty("product-size")
    private List<ProductSize> productSizes;
  }
}
