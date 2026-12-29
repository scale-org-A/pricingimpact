package com.jio.dms.pricing.platform.repository.dto;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RuleParametersDTO {
	private String id;
	private String name;
	private String level;
}
