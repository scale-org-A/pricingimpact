package com.jio.dms.pricing.platform.repository.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.jio.dms.pricing.netmeds.dto.DataDto;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Document(collection = "precomputed_item_prices")
@Getter
@Setter
@Builder
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class PrecomputedItemPrices extends AuditMetadata {

    private static final long serialVersionUID = 1L;

    @Id
    private String id;

    @Field("data")
    private DataDto data;

    @Field("pushed_at")
    private Long pushedAt;

    @Field("item_code")
    private String itemCode;

}
