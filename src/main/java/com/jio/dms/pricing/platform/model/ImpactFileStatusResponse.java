package com.jio.dms.pricing.platform.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.jio.dms.pricing.platform.enums.FileProcessingStatus;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Field;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public class ImpactFileStatusResponse {
    private FileProcessingStatus status;
    @Field("uploaded_file_path")
    private String uploadedFilePath;
    @Field("error_file_path")
    private String errorFilePath;
    @Field("impact_file_path")
    private String impactFilePath;
}
