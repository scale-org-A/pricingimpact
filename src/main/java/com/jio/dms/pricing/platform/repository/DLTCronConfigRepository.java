package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.DLTCronConfig;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DLTCronConfigRepository extends MongoRepository<DLTCronConfig, String> {
  List<DLTCronConfig> findByRedriveMode(boolean redriveMode);
}
