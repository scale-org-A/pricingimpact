package com.jio.dms.pricing.platform.service.impl;

import com.jio.dms.pricing.platform.enums.ExcelFileExtension;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.service.FileToDtoConverterService;
import com.poiji.bind.Poiji;
import com.poiji.exception.PoijiExcelType;
import java.io.InputStream;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ExcelToDtoConverterServiceImpl<D> implements FileToDtoConverterService<D> {
  @Override
  public List<D> convertToDto(
      InputStream stream, Class<?> dtoClass, ExcelFileExtension excelExtension)
      throws IllegalArgumentException, OperationFailedException {
    if (stream == null || dtoClass == null || excelExtension == null)
      throw new IllegalArgumentException("File,classType, excelExtension are required");
    try (stream) {
      PoijiExcelType excelType = PoijiExcelType.valueOf(excelExtension.toString());
      return (List<D>) Poiji.fromExcel(stream, excelType, dtoClass);
    } catch (Exception e) {
      throw new OperationFailedException(
          "Something went wrong while converting the excel file to DTOs", e);
    }
  }
}
