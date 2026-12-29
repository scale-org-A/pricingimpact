package com.jio.dms.pricing.platform.repository.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@Builder
public class Discount implements Serializable {

  private String type;
  private Double value;
}
