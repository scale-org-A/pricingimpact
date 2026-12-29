package com.jio.dms.pricing.platform.service;

import com.jio.dms.pricing.platform.exception.OperationFailedException;
import java.io.IOException;
import org.springframework.web.multipart.MultipartFile;

public interface MetadataService {

  void importTemplateTags(String tenant, MultipartFile file)
      throws OperationFailedException, IOException;
}
