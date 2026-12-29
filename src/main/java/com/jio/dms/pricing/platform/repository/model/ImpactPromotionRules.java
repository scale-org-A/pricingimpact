package com.jio.dms.pricing.platform.repository.model;

import com.jio.dms.pricing.platform.enums.Tenant;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.Set;

@Document(collection = "impact_promotion_rules")
@Getter
@Builder
public class ImpactPromotionRules extends AuditMetadata {
    private static final long serialVersionUID = 1L;

    @Id
    private String id;

    @Field("promotion_type")
    private String promotionType;

    @Field("merchant_cohort")
    private String merchantCohort;

    @Field("user_group")
    private String userGroup;

    @Field("serviceability_level")
    private String serviceabilityLevel;

    @Field("serviceability_value")
    private Set<String> serviceabilityValue;

    @Field("l1")
    private String l1;

    @Field("l2")
    private String l2;

    @Field("l3")
    private String l3;

    @Field("brand")
    private String brand;

    @Field("style")
    private String style;

    @Field("articleId")
    private String articleId;

    @Field("retailerMargin")
    private Double retailerMargin;

    @Field("additionalScheme")
    private Double additionalScheme;

    @Field("finalDistributorMargin")
    private Double finalDistributorMargin;

    @Field("startDate")
    private Long startDate;

    @Field("endDate")
    private Long endDate;

    @Field("updatedTime")
    private Long updatedTime;

    @Field("absolutePrice")
    private Double absolutePrice;

    @Field("value")
    private Double value;

    @Field("tenant")
    private Tenant tenant;

    @Field("active")
    @Setter
    private boolean active;

    @Field("ruleCreatedBy")
    private String ruleCreatedBy;

    @Field("sheet_id")
    private String sheetId;
}
