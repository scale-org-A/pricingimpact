package com.jio.dms.pricing.platform.repository.model;

import com.jio.dms.pricing.platform.enums.PriceStatus;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

@RedisHash("dms:pricing:departmentMapping")
@Getter
@Builder
public class DepartmentMapping extends AuditMetadata{

  @Id
  @Column(name = "department_mapping_id", unique = true)
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private String id;

  @Indexed
  private Integer departmentUID;
  @Indexed
  private String departmentSlug;
  @Indexed private String departmentName;
  private PriceStatus status;
  private String tenantName;
}
