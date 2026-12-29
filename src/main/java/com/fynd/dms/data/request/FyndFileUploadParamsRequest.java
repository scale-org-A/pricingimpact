package com.fynd.dms.data.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FyndFileUploadParamsRequest {
  private String extension_slug;
}

//public class FyndFileUploadParamsRequest extends FileStoragePlatformModels.Params {
//  private String extension_slug;
//}
