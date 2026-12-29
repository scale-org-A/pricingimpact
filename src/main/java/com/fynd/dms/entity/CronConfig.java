package com.fynd.dms.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Document(collection = "cron_config")
public class CronConfig {

  @Id private String id;

  @Field("job_name")
  private String jobName;

  @Field("active")
  private boolean active;

  @Field("tenant_id")
  private String tenantId;

  private Integer limit;
}
