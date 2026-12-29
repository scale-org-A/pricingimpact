package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.AuditInfo;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditInfoRepository extends MongoRepository<AuditInfo, String> {
    AuditInfo findBySheetIdAndRuleIdAndJioCode(String sheetId, String ruleId, String jioCode);
}
