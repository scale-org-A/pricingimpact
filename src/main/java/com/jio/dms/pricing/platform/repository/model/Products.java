package com.jio.dms.pricing.platform.repository.model;

import com.fynd.dms.entity.Tenant;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

@Document(collection = "products")
@Getter
@Setter
@Builder
public class Products extends AuditMetadata {

  private static final long serialVersionUID = 1L;

  @Id
  private String id;

  @Field("jio_code")
  private String jioCode; //In case of distributor and virtual pack, this will contain item_code(which is style_id + colour). So, pack_jioCode will be considered for fynd updation.

  @Field("item_uid")
  private String itemUID;

  @Field("name")
  private String name;

  @Field("hsn_code")
  private String hsnCode;
  @Field("reporting_hsn")
  private String reportingHsnCode;

  //  @Field("style_code")
  //  private String styleCode;

  @Field("style_codes")
  private List<String> styleCodes;

  @Field("brand")
  private String brand;

  @Field("l1")
  private String l1;

  @Field("l2")
  private String l2;

  @Field("l3")
  private String l3;

  @Field("department")
  private String department;
  @Field("pack_jio_code")
  private String packJioCode;

  @Field("pack_category")
  private String packCategory;

  private Tenant tenant;
}
