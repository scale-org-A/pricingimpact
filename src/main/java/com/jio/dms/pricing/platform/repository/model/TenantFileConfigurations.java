package com.jio.dms.pricing.platform.repository.model;

import com.jio.dms.pricing.platform.enums.FileUploadType;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Document(collection = "tenant_file_configurations")
@Getter
@Setter
@Builder
public class TenantFileConfigurations extends AuditMetadata{

  private static final long serialVersionUID = 1L;

  @Id private String id;

  @Field("tenant")
  private String tenant;

  @Field("file_upload_type")
  public FileUploadType fileUploadType;

  @Field("file_upload_id")
  public FileUploadType fileUploadID;

  @Field("file_label")
  private String fileLabel;

  @Field("file_type")
  private List<String> fileType;

  @Field("sample_file_path")
  private String sampleFilePath;
}