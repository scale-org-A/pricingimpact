package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.repository.model.ImpactPrecomputedData;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ImpactPrecomputedDataRepository extends MongoRepository<ImpactPrecomputedData, String> {
    Optional<ImpactPrecomputedData> findFirstByJioCodeAndTenant(String jio, Tenant tenant);

    Optional<ImpactPrecomputedData> findFirstByJioCodeAndTenantAndSheetId(String jio, Tenant tenant, String sheetId);

    Optional<ImpactPrecomputedData> findFirstByJioCode(String jio);

    List<ImpactPrecomputedData> findByJioCode(String jio);

    List<ImpactPrecomputedData> findBySheetId(String shortCode);

    long countBySheetId(String sheet_id);
}
