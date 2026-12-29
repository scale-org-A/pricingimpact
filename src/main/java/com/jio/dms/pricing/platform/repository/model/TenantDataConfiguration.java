package com.jio.dms.pricing.platform.repository.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Document(collection = "tenant_data_configuration")
@Getter
@Setter
@Builder
public class TenantDataConfiguration extends AuditMetadata{

	private static final long serialVersionUID = 1L;

	@Id
	private String id;

	@Field("tenant")
	private String tenant;
	@Field("inMigrationPeriod")
	private boolean inMigrationPeriod;
	@Field("impactSheetThreshold")
	private Integer impactSheetThreshold;

}
