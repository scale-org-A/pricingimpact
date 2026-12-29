package com.fynd.dms.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fynd.dms.enums.CronType;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Document(collection = "cron_sync")
public class CronSync {

  @Id private String id;
  private CronType type;

  private String meta;

  @CreatedDate private LocalDateTime createdDate;
}
