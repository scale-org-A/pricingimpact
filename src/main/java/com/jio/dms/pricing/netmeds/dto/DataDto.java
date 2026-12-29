package com.jio.dms.pricing.netmeds.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class DataDto {

    private Double mrp;
    private Double ptr;
    private List<SellingPriceDto> baseDiscount;
    public List<SellingPriceDto> addDiscount;

}
