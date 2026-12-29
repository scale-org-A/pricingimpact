package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.ImpactSheetPartialCompletionInfo;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ImpactSheetPartialCompletionInfoRepository extends MongoRepository<ImpactSheetPartialCompletionInfo, String> {

    Optional<ImpactSheetPartialCompletionInfo> findBySheetIdAndTenant(String sheetId, String tenant);

}
