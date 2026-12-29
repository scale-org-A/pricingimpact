package com.jio.dms.pricing.platform.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApproveImpactPromotionRulesRequestDTO {

    @JsonAlias("ruleId")
    private String sheetId;

    private String approvedBy;
    private String approvedOn;

}
