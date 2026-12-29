package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.TenantDataConfiguration;
import com.jio.dms.pricing.platform.repository.model.TenantFileConfigurations;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface TenantDataConfigurationRepository extends MongoRepository<TenantDataConfiguration, String> {
	Optional<TenantDataConfiguration> findFirstByTenantAndInMigrationPeriod(
		String tenant, boolean inMigration);


	TenantDataConfiguration findFirstByTenant(String tenant);
}
