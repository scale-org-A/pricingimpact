package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.JioCodePriceComputationLog;
import com.jio.dms.pricing.platform.repository.model.PrecomputedData;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface JioCodePriceComputationLogRepository extends MongoRepository<JioCodePriceComputationLog, String> {
}
