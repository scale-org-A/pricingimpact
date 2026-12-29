package com.jio.dms.pricing.ajio.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.extern.jackson.Jacksonized;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
@ToString
@Jacksonized
@Data
public class VMSPricingDTO {

  @JsonAlias("inventory_price_data")
  private ListingPriceInfo listingPriceInfo;

  @Getter
  @Setter
  @ToString
  @Jacksonized
  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class ListingPriceInfo {
    private ListingHeader header;
    private ListingBody body;

    @Getter
    @Setter
    @ToString
    @Jacksonized
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ListingBody {
      @Override
      public String toString() {
        return "ListingBody{" +
            "isPriceChanged=" + isPriceChanged +
            ", isRRLEntity=" + isRRLEntity +
            ", isInventoryChanged=" + isInventoryChanged +
            ", inventory=" + inventory +
            '}';
      }

      @JsonAlias("isPriceChanged")
      private boolean isPriceChanged;
      @JsonAlias("isRRLEntity")
      private boolean isRRLEntity;
      private boolean isInventoryChanged;

      private ListingInventory inventory;

      @Getter
      @Setter
      @ToString
      @Jacksonized
      @JsonIgnoreProperties(ignoreUnknown = true)
      public static class ListingInventory {
        private String jiooCode;
        private String productCode;
        private String fulfillmentTypeOfSeller;
        private List<ListingPrice> price;
        private List<SellerPackVariantPrices> sellerPackVariantPrices;

        @Getter
        @Setter
        @ToString
        @Jacksonized
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class ListingPrice {
          private Double price;
          private String priceType;
          private Double discountValue;
          private String discountTypeCode;
          private String startDate;

          @Override
          public String toString() {
            return "ListingPrice{" +
                    "price=" + price +
                    ", priceType='" + priceType + '\'' +
                    ", discountValue=" + discountValue +
                    ", discountTypeCode='" + discountTypeCode + '\'' +
                    ", startDate='" + startDate + '\'' +
                    ", endDate='" + endDate + '\'' +
                    ", isOpted=" + isOpted +
                    ", pricingGroup=" + pricingGroup +
                    '}';
          }

          private String endDate;
          private Boolean isOpted;

          private PricingGroup pricingGroup;

          @Getter
          @Setter
          @ToString
          @Jacksonized
          @JsonIgnoreProperties(ignoreUnknown = true)
          public static class PricingGroup {
            private String groupId;
            private List<Location> locations;

            @Getter
            @Setter
            @ToString
            @Jacksonized
            @JsonIgnoreProperties(ignoreUnknown = true)
            public static class Location {
              private String stateCode;
            }

          }
        }

        @Getter
        @Setter
        @ToString
        @Jacksonized
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class SellerPackVariantPrices {
          private String jiooCode;
          private String productCode;
          private String fulfillmentTypeOfSeller;
          private List<ListingPrice> price;
        }

        @Override
        public String toString() {
          return "ListingInventory{" +
                  "jiooCode='" + jiooCode + '\'' +
                  ", productCode='" + productCode + '\'' +
                  ", fulfillmentTypeOfSeller='" + fulfillmentTypeOfSeller + '\'' +
                  ", price=" + price +
                  ", sellerPackVariantPrices=" + sellerPackVariantPrices +
                  '}';
        }
      }
    }

    @Getter
    @Setter
    @ToString
    @Jacksonized
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ListingHeader {
      private String requestId;
      private String actionType;
      private String target;
      private String timestamp;
      private String transactionId;
      private String version;

      @Override
      public String toString() {
        return "ListingHeader{" +
            "requestId='" + requestId + '\'' +
            ", actionType='" + actionType + '\'' +
            ", target='" + target + '\'' +
            ", timestamp='" + timestamp + '\'' +
            ", transactionId='" + transactionId + '\'' +
            ", version='" + version + '\'' +
            '}';
      }
    }
  }
}
