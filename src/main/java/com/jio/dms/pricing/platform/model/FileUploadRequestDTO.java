package com.jio.dms.pricing.platform.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
@Getter
@Setter
public class FileUploadRequestDTO {

  private String tenant;
}
