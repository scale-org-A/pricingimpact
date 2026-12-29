package com.jio.dms.pricing.platform.repository.model;

import com.fynd.dms.entity.Tenant;
import com.jio.dms.pricing.platform.repository.dto.ScheduleDTO;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

@Document(collection = "base_discount")
@Getter
@Setter
@Builder
public class BaseDiscount {

  private static final long serialVersionUID = 1L;

  @Id private String id;

  @Field("user_type")
  private String userType;

  @Field("assignment")
  private String assignment;

  @Field("assignment_values")
  private List<String> assignmentValues;

  @Field("dpco")
  private Double dpco;

  @Field("schedules")
  private List<ScheduleDTO> schedules;

  @Field("start_date")
  private Long startDate;

  @Field("end_date")
  private Long endDate;

  @Field("updated_time")
  private Long updatedTime;

  private Tenant tenant;

  @Field("status")
  private boolean status;
}
