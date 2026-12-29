package com.fynd.dms.repository;

import com.fynd.dms.entity.Tenant;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TenantRepository extends MongoRepository<Tenant, String> {
  Tenant findByTenantName(String name);
}
