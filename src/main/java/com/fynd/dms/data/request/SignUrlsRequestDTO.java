package com.fynd.dms.data.request;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Data;

@Data
public class SignUrlsRequestDTO {
  @NotNull(message = "urls required")
  private List<String> urls;

  @NotNull(message = "expiry required")
  private Integer expiry;
}
