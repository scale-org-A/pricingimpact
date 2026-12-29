package com.jio.dms.pricing.platform.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
@Getter
@Setter
public class PricesRequestDTO {

  private String type;
  private String merchantId;
  private String jioCode;
  private String packJioCode;
  private String tenant;
}
