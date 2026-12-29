package com.jio.dms.pricing.platform.webhook.productcreate.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.sdk.platform.catalog.CatalogPlatformModels;
import java.util.List;
import java.util.Map;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Product {

  @JsonProperty("brand_uid")
  private Integer brandUid;

  @JsonProperty("item_code")
  private String jioocode;

  @JsonProperty("uid")
  private String itemUID;

  private List<Integer> departments;

  private String name;

  private List<String> tags;

  @JsonProperty("company_id")
  private Integer companyId;

  @JsonProperty("category_slug")
  private String categorySlug;

  @JsonProperty("tax_identifier")
  private CatalogPlatformModels.TaxIdentifier taxIdentifier;

  @JsonProperty("_custom_json")
  private Map<String, Object> customJson;
}
