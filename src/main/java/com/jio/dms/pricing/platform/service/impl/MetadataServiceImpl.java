package com.jio.dms.pricing.platform.service.impl;

import com.jio.dms.pricing.platform.enums.ExcelFileExtension;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.importOrchestrator.OrchestratorImportFactory;
import com.jio.dms.pricing.platform.service.MetadataService;
import com.jio.dms.pricing.platform.util.CommonUtil;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class MetadataServiceImpl implements MetadataService {

  private final OrchestratorImportFactory<MultipartFile, ExcelFileExtension>
      orchestratorImportFactory;
  private final Environment env;

  @Override
  public void importTemplateTags(String tenant, MultipartFile file)
      throws OperationFailedException, IOException {

    ExcelFileExtension excelExtension = CommonUtil.getExcelFileType(file);
    String templateTagImportInstnace =
        env.getProperty("instance.template-tag-import." + tenant.toLowerCase());
    orchestratorImportFactory
        .getOrchestratorInstance(templateTagImportInstnace)
        .uploadFile(tenant, file, excelExtension);
  }
}
