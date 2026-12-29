package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.enums.FileProcessingStatus;
import com.jio.dms.pricing.platform.enums.FileUploadType;
import com.jio.dms.pricing.platform.repository.model.FileDataRequestLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FileDataRequestLogRepository extends MongoRepository<FileDataRequestLog, String> {
  Page<FileDataRequestLog> findByTenantAndActionTypeAndStatusInOrderByRequestedAtDesc(
      String tenant,
      FileUploadType uploadType,
      List<FileProcessingStatus> status,
      Pageable pageable);

  @Query(value = "{tenant: ?0, action_type: ?1}", count = true)
  Long countByTenantAndActionType(String tenant, FileUploadType uploadType);

  @Query(value = "{tenant: ?0, action_type: ?1, status: ?2}", count = true)
  Long countByTenantAndActionTypeAndStatus(String tenant, FileUploadType uploadType, FileProcessingStatus status);

  FileDataRequestLog findByShortCodeAndTenant(String shortCode, String tenant);

  Optional<FileDataRequestLog> findByShortCode(String shortCode);

  List<FileDataRequestLog> findByStatus(FileProcessingStatus status);

  List<FileDataRequestLog> findByStatusAndLastModifiedDateLessThanEqual(FileProcessingStatus status, long expiryTime);
}
