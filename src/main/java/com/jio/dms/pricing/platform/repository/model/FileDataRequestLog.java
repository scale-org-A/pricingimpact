package com.jio.dms.pricing.platform.repository.model;

import com.jio.dms.pricing.platform.enums.FileProcessingStatus;
import com.jio.dms.pricing.platform.enums.FileUploadType;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Document(collection = "file_data_request_log")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FileDataRequestLog extends AuditMetadata{

  private static final long serialVersionUID = 1L;

  @Id private String id;

  @Field("short_code")
  private String shortCode;

  @Field("tenant")
  private String tenant;

  @Field("status")
  private FileProcessingStatus status;

  @Field("file_type")
  private String fileType;

  @Field("action_type")
  private FileUploadType actionType;

  @Field("requested_by")
  private String requestedBy;

  @Field("requested_at")
  private Long requestedAt = System.currentTimeMillis();

  @Field("uploaded_file_path")
  private String uploadedFilePath;

  @Field("file_name")
  private String fileName;

  @Field("error_file_path")
  private String errorFilePath;

  @Field("impact_file_path")
  private String impactFilePath;

  @Field("affectedJioCodeCount")
  private long affectedJioCodeCount;

  @Field("isPortico")
  private boolean isPortico;
}
