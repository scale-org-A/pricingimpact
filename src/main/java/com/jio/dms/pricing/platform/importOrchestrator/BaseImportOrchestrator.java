package com.jio.dms.pricing.platform.importOrchestrator;

import com.jio.dms.pricing.platform.enums.ExcelFileExtension;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.service.FyndFdkService;
import com.sdk.common.model.FDKException;
import com.sdk.common.model.FDKServerResponseError;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.util.concurrent.ExecutionException;

import static com.fynd.dms.constants.CommonConstants.AWS_NAMESPACE;
import static com.fynd.dms.constants.CommonConstants.EXTENSION_SLUG;

public interface BaseImportOrchestrator<T extends MultipartFile, E extends ExcelFileExtension> {

  void uploadFile(String requestedBy, T stream, E excelType)
    throws IllegalArgumentException, OperationFailedException, IOException;

  String getType();

  default String uploadFileToFynd(FyndFdkService fdkService, File file, String filename, String fileMime) throws RuntimeException {
    try {
      return fdkService
        .fileUpload(
          com.jio.dms.pricing.platform.constant.CommonConstant.AJIO_B2B,
          filename,
          fileMime,
          (int) file.length(),
          AWS_NAMESPACE,
          Files.readAllBytes(file.toPath()),
          EXTENSION_SLUG,
          null)
        .get();
    } catch (IOException
             | InvocationTargetException
             | FDKException
             | IllegalAccessException
             | FDKServerResponseError
             | InterruptedException
             | OperationFailedException
             | ExecutionException e) {
      throw new RuntimeException(e);
    }
  }
}
