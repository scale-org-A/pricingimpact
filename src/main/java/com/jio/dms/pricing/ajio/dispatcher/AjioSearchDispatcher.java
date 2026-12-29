package com.jio.dms.pricing.ajio.dispatcher;

import static com.fynd.dms.constants.CommonConstants.AWS_NAMESPACE;
import static com.fynd.dms.constants.CommonConstants.EXTENSION_SLUG;

import com.fynd.dms.config.FyndClientConfig;
import com.fynd.dms.service.FyndFDKService;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.dispatcher.BaseDispatcher;
import com.jio.dms.pricing.platform.model.SearchDTO;
import com.jio.dms.pricing.platform.model.file.ExcelFileDTO;
import com.jio.dms.pricing.platform.util.FileUtil;
import com.sdk.common.model.FDKException;
import com.sdk.common.model.FDKServerResponseError;
import com.sdk.platform.catalog.CatalogPlatformModels;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component("ajioSearchDispatcher")
@RequiredArgsConstructor
public class AjioSearchDispatcher<A extends SearchDTO> implements BaseDispatcher<A, Boolean> {

  private final FyndFDKService fdkService;
  private final FileUtil fileUtil;
  private final FyndClientConfig platformClientConfig;

  private static final Logger logger = LoggerFactory.getLogger(AjioFyndSearchDispatcher.class.getName());

  @Value("${ext.ajio_company_id}")
  private String companyId;

  @Override
  public Boolean dispatch(SearchDTO data) {
    try {
      String filePathUrl = createProductFile(data);
      updateProduct(filePathUrl);
    } catch (FDKServerResponseError | FDKException | IOException e) {
      throw new RuntimeException(e);
    }
    return true;
  }

  private String createProductFile(SearchDTO data) throws IOException {

    ExcelFileDTO fileDTO =
        ExcelFileDTO.builder()
            .fileName(UUID.randomUUID().toString())
            .columns(List.of())
            .data(data.getData())
            .build();
    File productFileForPriceUpdate = fileUtil.createProductFileForPriceUpdate(fileDTO);
    try {
      return fdkService
          .fileUpload(
              "ajio-tenant-id",
              UUID.randomUUID().toString(),
              CommonConstant.TEXT_CSV_TYPE,
              (int) productFileForPriceUpdate.length(),
              AWS_NAMESPACE,
              Files.readAllBytes(productFileForPriceUpdate.toPath()),
              EXTENSION_SLUG,
              null)
          .get();

    } catch (IOException
        | InvocationTargetException
        | FDKException
        | IllegalAccessException
        | FDKServerResponseError
        | InterruptedException
        | ExecutionException e) {
      throw new RuntimeException(e);
    }
  }

  private void updateProduct(String filePathUrl) throws FDKServerResponseError, FDKException {
    CatalogPlatformModels.BulkJob bulkJob = new CatalogPlatformModels.BulkJob();
    bulkJob.setFilePath(filePathUrl);
    bulkJob.setCompanyId(Integer.valueOf(companyId));
    platformClientConfig
        .getAjioCompanyFyndClient()
        .getPlatformClient()
        .catalog
        .createBulkProductUploadJob(bulkJob);
  }
}
