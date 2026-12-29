package com.jio.dms.pricing.platform.service;

import com.jio.dms.pricing.platform.enums.ExcelFileExtension;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import java.io.InputStream;
import java.util.List;

public interface FileToDtoConverterService<D> {
  List<D> convertToDto(InputStream stream, Class<?> type, ExcelFileExtension excelExtension)
      throws IllegalArgumentException, OperationFailedException;
}
