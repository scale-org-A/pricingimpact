package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.RuleProcessAudit;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RuleProcessAuditRepository extends MongoRepository<RuleProcessAudit, String> {


}
