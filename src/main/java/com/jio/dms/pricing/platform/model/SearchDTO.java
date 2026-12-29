package com.jio.dms.pricing.platform.model;

import java.io.Serializable;
import java.util.Map;

import lombok.*;
import lombok.extern.jackson.Jacksonized;

@Getter
@Setter
@Builder
@Jacksonized
public class SearchDTO implements Serializable {

  private String jioCode;

  private Map<String, Map<String, Object>> data;
}
