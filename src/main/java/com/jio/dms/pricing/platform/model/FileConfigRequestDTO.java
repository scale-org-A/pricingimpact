package com.jio.dms.pricing.platform.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.jio.dms.pricing.platform.enums.FileUploadType;
import java.util.List;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
@Getter
@Setter
public class FileConfigRequestDTO {
  private String tenant;
  private FileUploadType fileUploadType;
  private List<String> fileType;
  private String sampleFilePath;
  private String fileLabel;
  private FileUploadType fileUploadId;
}

