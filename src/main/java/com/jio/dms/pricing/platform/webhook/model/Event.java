package com.jio.dms.pricing.platform.webhook.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class Event {
  @JsonProperty("trace_id")
  private List<String> traceIds;

  private String name;
  private String type;
  private String version;

  @JsonProperty("created_timestamp")
  private Long createdTimeStamp;

  private String id;
  private String category;
}
