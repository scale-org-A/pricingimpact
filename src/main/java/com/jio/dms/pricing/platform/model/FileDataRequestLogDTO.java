package com.jio.dms.pricing.platform.model;

import com.jio.dms.pricing.platform.enums.FileProcessingStatus;
import com.jio.dms.pricing.platform.enums.FileUploadType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FileDataRequestLogDTO {
  private String id;
  private String shortCode;
  private String tenant;
  private FileProcessingStatus status;
  private String fileType;
  private FileUploadType actionType;
  private String requestedBy;
  private String requestedAt;
  private String uploadedFilePath;
  private String errorFilePath;
  private String fileName;
  private String impactFilePath;
}
