package com.jio.dms.pricing.netmeds.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class SellingPriceDto {

    private String cohortType;
    private List<String> cohortValue;
    private Double discount;
    private Long startDate;
    private Long endDate;
    private Long createdDate;


}
