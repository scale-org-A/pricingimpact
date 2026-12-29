package com.jio.dms.pricing.platform.repository.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Document(collection = "dlt_records")
@Getter
@Setter
@Builder
public class DLTRecord {
  @Id
  private String id;

  @Field("message")
  private Object message;

  @Field("source_topic")
  private String sourceTopic;

  @Field("created_at")
  private Long createdAt;

  @Field("redrove")
  private boolean redrove;
}
