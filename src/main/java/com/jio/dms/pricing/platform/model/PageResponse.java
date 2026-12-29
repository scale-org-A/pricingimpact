package com.jio.dms.pricing.platform.model;

import java.util.List;
import lombok.Data;

@Data
public class PageResponse<T> {
  private List<T> data;
  private long totalCount;
  private long totalPages;
  private long totalUploaded;
  private long totalCompleted;
  private long totalErrored;
  private long totalProcessing;
}
