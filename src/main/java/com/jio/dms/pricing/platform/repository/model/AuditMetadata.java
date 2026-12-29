package com.jio.dms.pricing.platform.repository.model;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Field;

@Getter
@Setter
@Data
public abstract class AuditMetadata {
  @CreatedBy
  @Field("created_by")
  private String createdBy;

  @CreatedDate
  @Field("created_date")
  private Long createdDate;

  @LastModifiedBy
  @Field("last_modified_by")
  private String lastModifiedBy;

  @LastModifiedDate
  @Field("last_modified_date")
  private Long lastModifiedDate;
}
