package com.jio.dms.pricing.platform.webhook.productsize.model;

import com.fasterxml.jackson.annotation.JsonAlias;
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
public class ProductSize {
  private String _id;
  @JsonProperty("brand_uid")
  private Integer brandUid;
  @JsonProperty("company_id")
  private String companyId;
  @JsonProperty("currency")
  private String currency;
  private Dimensions dimensions;
  private List<Identifier> identifiers;
  @JsonProperty("is_active")
  private Boolean isActive;
  @JsonProperty("is_set")
  private Boolean isSet;
  @JsonProperty("item_code")
  private String itemCode;
  @JsonProperty("item_id")
  private Integer itemId;
  private Double price;
  @JsonAlias("price_effective")
  private Double priceEffective;
  @JsonAlias("price_transfer")
  private Double priceTransfer;
  @JsonAlias("seller_identifier")
  private String sellerIdentifier;
  private String size;
  @JsonAlias("track_inventory")
  private Boolean trackInventory;
}