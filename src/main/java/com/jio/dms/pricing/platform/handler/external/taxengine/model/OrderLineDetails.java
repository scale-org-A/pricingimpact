package com.jio.dms.pricing.platform.handler.external.taxengine.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderLineDetails {

  private String fromState;
  private String toState;
  private String orderedQuantity;
  private String unitPrice;
  private String hsncode;
  private String newUnitPrice;
  private String linePrice;
  private String invoiceDate;
  private List<LineTaxDetails> lineTax;
}
