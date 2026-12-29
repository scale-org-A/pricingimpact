package com.fynd.dms.repository;

import com.fynd.dms.entity.CronConfig;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CronConfigRepository extends MongoRepository<CronConfig, String> {
  CronConfig findByJobName(String jobName);

  CronConfig findByJobNameAndTenantId(String jobName, String tenantId);
}
