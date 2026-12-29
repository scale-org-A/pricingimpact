package com.jio.dms.pricing.platform.repository.dto;

import com.poiji.annotation.ExcelCellName;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BrandMappingDTO {
	@ExcelCellName("brandName")
	private String brandName;
	@ExcelCellName("slug")
	private String slug;
	@ExcelCellName("brandUID")
	private String brandUID;
}
