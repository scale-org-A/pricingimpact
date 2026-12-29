package com.jio.dms.pricing.platform.ingestor.dto;

import lombok.*;
import lombok.extern.jackson.Jacksonized;

@Getter
@Setter
@Builder
@Jacksonized
@Data
@ToString
public class CohortToSellerLocDTO {
	private String tenant;
	private Long cohortId;
	private String cohortName;
	private String locationName;
	private String locationCode;
	private Long locationId;
}
