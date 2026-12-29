package com.jio.dms.pricing.platform.repository.model;

import com.jio.dms.pricing.platform.enums.FileProcessingStatus;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Document(collection = "impact_sheet_partial_completion_info")
@Data
@Builder
public class ImpactSheetPartialCompletionInfo extends AuditMetadata {
    @Id
    private String id;
    @Field("sheetId")
    private String sheetId;
    @Field("tenant")
    private String tenant;
    @Field("status")
    private FileProcessingStatus status;
    @Field("errorJioCodes")
    private String errorJioCodes;
}
