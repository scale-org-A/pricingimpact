package com.jio.dms.pricing.netmeds.service.dto;

import com.poiji.annotation.ExcelCellName;
import com.poiji.annotation.ExcelSheet;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.redis.core.index.Indexed;

@Getter
@Setter
public class CategoryMappingDTO {
	@ExcelCellName("l1CategorySlug")
	private String l1CategorySlug;
	@ExcelCellName("l2CategorySlug")
	private String l2CategorySlug;
	@ExcelCellName("l3CategorySlug")

	private String l3CategorySlug;
	@ExcelCellName("department")
	private String department;
}
