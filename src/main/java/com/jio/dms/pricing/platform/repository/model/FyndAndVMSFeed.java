package com.jio.dms.pricing.platform.repository.model;

import lombok.Builder;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document(collection = "fynd_and_vms_feed")
@Setter
@Builder
public class FyndAndVMSFeed {
    @Id
    private String id;
    private String jioCode;
    private String tenant;
    private String event;
    private Object data;
    @CreatedDate
    private Date createdDate;
}
