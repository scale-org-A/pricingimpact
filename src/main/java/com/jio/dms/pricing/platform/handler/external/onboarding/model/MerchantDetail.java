package com.jio.dms.pricing.platform.handler.external.onboarding.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.ArrayList;
import java.util.List;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class MerchantDetail {
  private int id;
  private String tenant;
  private String partnerAssociation;
  private String channelType;
  private boolean isActive;
//  private String partnerType;
  private ArrayList<MerchantAddress> addresses;
  private List<MerchantCohort> cohorts;
  private boolean deleted;
  private String merchantType;
  private CustomAttributes customAttributes;
}
