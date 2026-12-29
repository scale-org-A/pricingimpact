package com.jio.dms.pricing.ajio.service.dto;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class ExcelDates {
    public Long startDate;
    private Long endDate;
}
