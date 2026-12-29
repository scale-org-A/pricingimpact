package com.jio.dms.pricing.platform.repository.model;

import com.jio.dms.pricing.platform.repository.dto.RuleParametersDTO;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

@Document(collection = "rules_audit_log")
@Getter
@Setter
@Builder
public class RulesAuditLog {

  private static final long serialVersionUID = 1L;

  @Id
  private String id;

  @Field("rule_id")
  private String ruleId;

  @Field("batch")
  private int batch;

  @Field("user_group")
  private String userGroup;

  @Field("categories")
  private List<RuleParametersDTO> categories;

  @Field("brands")
  private List<RuleParametersDTO> brands;

  @Field("style")
  private String style;

  @Field("mark_up_down")
  private Double markUpDown;

  @Field("retailerMargin")
  private Double retailerMargin;

  @Field("additionalScheme")
  private Double additionalScheme;

  @Field("finalDistributorMargin")
  private Double finalDistributorMargin;

  @Field("rule_ran_at")
  private Long ruleRanAt;

  @Field("jioCodes")
  private List<String> jioCodes;

  @Field("error")
  private String error;


}
