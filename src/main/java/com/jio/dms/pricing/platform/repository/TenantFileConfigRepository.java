package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.enums.FileUploadType;
import com.jio.dms.pricing.platform.repository.model.TenantFileConfigurations;

import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TenantFileConfigRepository
  extends MongoRepository<TenantFileConfigurations, String> {
  Optional<TenantFileConfigurations> findFirstByTenantAndFileUploadType(
    String tenant, FileUploadType type);

  List<TenantFileConfigurations> findByTenant(String tenant);
}
