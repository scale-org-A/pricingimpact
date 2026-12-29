package com.fynd.dms.data.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class TenantDTO {


  private String id;

  @NotNull(message = "tenant name required")
  private String name;

  @NotNull(message = "tenantId required")
  private String tenantId;

  @JsonProperty(access = JsonProperty.Access.READ_ONLY)
  private String createdBy;

  @JsonProperty(access = JsonProperty.Access.READ_ONLY)
  private String updatedBy;
}
