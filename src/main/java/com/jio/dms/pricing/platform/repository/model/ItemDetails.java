package com.jio.dms.pricing.platform.repository.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

// Products saved from netmeds fynd catalogue
@Document(collection = "item_details")
@Getter
@Setter
@Builder
public class ItemDetails extends AuditMetadata {

    private static final long serialVersionUID = 1L;

    @Id
    private String id;

    @Field("item_code")
    private String itemCode;

    @Field("item_uid")
    private String itemUid;

    @Field("department")
    private String department;
    
    @Field("brand_id")
    private String brandId;

    @Field("l1")
    private String l1;

    @Field("l2")
    private String l2;

    @Field("l3")
    private String l3;

    @Field("dpco_status")
    private boolean dpcoStatus;

    @Field("schedule")
    private String schedule;

    @Field("mrp")
    private Double mrp;

    @Field("ptr")
    private Double ptr;

}
