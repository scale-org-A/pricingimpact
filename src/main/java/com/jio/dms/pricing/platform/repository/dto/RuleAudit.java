package com.jio.dms.pricing.platform.repository.dto;

import lombok.*;

import java.util.Set;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RuleAudit {
    public String jioCode;
    public Set<String> processedRules;
    public boolean priceProcessed;
    public boolean pushedToFynd;

}
