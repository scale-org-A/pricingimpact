package com.fynd.dms.repository;

import com.fynd.dms.entity.CronSync;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CronSyncRepository extends MongoRepository<CronSync, Long> {

  List<CronSync> findByCreatedDateLessThan(LocalDateTime dateTime);
}
