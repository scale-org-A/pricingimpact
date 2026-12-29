package com.jio.dms.pricing.netmeds.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class PrecomputedDataDto {

    private String id;

    private DataDto data;

    private Long pushedAt;

    private String itemDetails;

}
