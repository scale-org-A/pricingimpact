package com.jio.dms.pricing.platform.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ClientResponseDTO {

  private String clientId;
  private String clientAPIKey;
}
