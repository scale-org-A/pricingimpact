package com.jio.dms.pricing.platform.repository.model;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;

@Getter
@Setter
@Builder
@Document("cohort_selling_location_mapping")
@NoArgsConstructor
@AllArgsConstructor
public class CohortToSellingLocation extends AuditMetadata implements Serializable {
	@Id
	@Column(name = "brand_mapping_id", unique = true)
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private String id;
	private String tenant;
	private Long cohortId;
	private String cohortName;
	private String locationName;
	private String locationCode;
	private Long locationId;
}
