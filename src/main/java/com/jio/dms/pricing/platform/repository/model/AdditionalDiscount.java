package com.jio.dms.pricing.platform.repository.model;

import com.fynd.dms.entity.Tenant;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

@Document(collection = "additional_discount")
@Getter
@Setter
@Builder
public class AdditionalDiscount {

  private static final long serialVersionUID = 1L;

  @Id private String id;

  @Field("user_type")
  private String userType;

  @Field("assignment")
  private String assignment;

  @Field("assignment_values")
  private List<String> assignmentValues;

  @Field("item_code")
  private List<String> itemCode;

  @Field("brand_id")
  private List<String> brandId;

  @Field("l1")
  private List<String> l1;

  @Field("l2")
  private List<String> l2;

  @Field("l3")
  private List<String> l3;

  @Field("discount")
  private Double discount;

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
