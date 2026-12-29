package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.RulesAuditLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RuleAuditLogRepository extends MongoRepository<RulesAuditLog, String> {


}
