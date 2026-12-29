package com.fynd.dms.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.mongodb.BasicDBObject;
import jakarta.persistence.*;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Document(collection = "tenant")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Tenant {

  private String id;

  @Field("tenant_name")
  @Column(unique = true)
  private String tenantName;

  @Field("is_price_injection")
  private Boolean isPriceInjection;

  @Field("tenant_id")
  private String tenantId;

  @Field("admin_name")
  private String adminName;

  @Field("admin_emailId")
  private String adminEmailId;

  @Field("admin_mobile")
  private String adminMobile;

  @Field("created_by")
  private String createdBy;

  @Field("updated_by")
  private String updatedBy;

  @Lob
  @Field("meta")
  private String meta;

  @Field("dms_theme_map")
  private BasicDBObject dmsThemeMap;

  @JsonProperty(access = JsonProperty.Access.READ_ONLY)
  @CreatedDate
  private Date createdAt;

  @JsonProperty(access = JsonProperty.Access.READ_ONLY)
  @LastModifiedDate
  private Date updatedAt;
}
