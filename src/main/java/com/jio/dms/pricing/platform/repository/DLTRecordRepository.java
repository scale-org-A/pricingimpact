package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.DLTRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DLTRecordRepository extends MongoRepository<DLTRecord, String> {
  void deleteDLTMessageByCreatedAtLessThan(Long epochInMillis);
  Page<DLTRecord> findByRedroveAndSourceTopicAndCreatedAtBetween(
    boolean redrove,
    String sourceTopic,
    Long startDate,
    Long endDate,
    Pageable page
  );
}
