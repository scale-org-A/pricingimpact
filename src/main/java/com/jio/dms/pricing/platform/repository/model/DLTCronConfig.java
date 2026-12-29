package com.jio.dms.pricing.platform.repository.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;


 /*
  DLT Cron config
  if any document in this collection is in **redriveMode**,
  DLTProcessorCron will query all the messages from **DLTRecord** collection
  and redrive them to source topics
  takes before, after times that are used as filters on DLTRecord collection createdAt column
 */
@Document(collection = "dlt_cron_config")
@Getter
@Setter
@Builder
public class DLTCronConfig {
  @Id
  private String id;

  @Field("topic")
  private String topic;

  // Epoch in milliseconds
  @Field("before")
  private Long before;

  @Field("after")
  private Long after;

  @Field("redrive_mode")
  private boolean redriveMode;
}
