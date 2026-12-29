package com.jio.dms.pricing.platform.util;

import com.fynd.dms.enums.ErrorCode;
import com.fynd.dms.exception.DmsException;
import com.jio.dms.pricing.platform.model.file.ExcelFileDTO;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class FileUtil {

  public File createProductFileForPriceUpdate(ExcelFileDTO excelFileDTO) throws IOException {
    try (XSSFWorkbook workbook = new XSSFWorkbook()) {
      XSSFSheet sheet = workbook.createSheet();
      XSSFRow row;
      int rowId = 0;
      row = sheet.createRow(rowId++);
      List<String> columns = excelFileDTO.getColumns();
      for (int columnCount = 0; columnCount < columns.size(); columnCount++) {
        XSSFCell cell = row.createCell(columnCount);
        cell.setCellValue(columns.get(columnCount));
      }
      for (Map<String, Object> data : excelFileDTO.getData().values()) {
        row = sheet.createRow(rowId++);
        for (int columnCount = 0; columnCount < columns.size(); columnCount++) {
          XSSFCell cell = row.createCell(columnCount);
          if (data.containsKey(columns.get(columnCount))) {
            cell.setCellValue((String) data.get(columns.get(columnCount)));
          }
        }
      }
      FileOutputStream fos = new FileOutputStream(excelFileDTO.getFileName() + ".xlsx");
      workbook.write(fos);
      fos.close();
    } catch (RuntimeException | IOException e) {
      throw new DmsException("Error while creating product file", ErrorCode.BAD_REQUEST);
    }
    Path path = Paths.get(excelFileDTO.getFileName() + ".xlsx");
    return Files.createFile(path).toFile();
  }

  public File getFileFromMultipartFile(MultipartFile multipartFile) {
    Path dir = Path.of("");
    Path filepath = Paths.get(dir.toString(), multipartFile.getOriginalFilename());
    try (OutputStream os = Files.newOutputStream(filepath)) {
      os.write(multipartFile.getBytes());
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
    return filepath.toFile();
  }
}
