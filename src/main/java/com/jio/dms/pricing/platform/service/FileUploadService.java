package com.jio.dms.pricing.platform.service;

import com.jio.dms.pricing.platform.exception.OperationFailedException;

public interface FileUploadService<A, B, C> {
  void uploadFile(String requestedBy, A file, B type, C req) throws IllegalArgumentException, OperationFailedException;
}
