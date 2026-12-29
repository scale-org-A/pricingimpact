package com.jio.dms.pricing.platform.repository.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.jio.dms.pricing.platform.enums.PriceStatus;
import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.repository.dto.PriceForJioCodeDTO;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Document(collection = "precomputed_data")
@Getter
@Setter
@Builder
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class PrecomputedData extends AuditMetadata {

  private static final long serialVersionUID = 1L;

  @Id
  private String id;

  @Field("data")
  private PriceForJioCodeDTO data;

  @Field("tenant")
  private Tenant tenant;

  @Field("pushed_at")
  private Long pushedAt;

  @Field("jio_code")
  private String jioCode;

  private PriceStatus status;

  private Long epochPush;

  private String coRelationId;
  private Double mrp;

}
