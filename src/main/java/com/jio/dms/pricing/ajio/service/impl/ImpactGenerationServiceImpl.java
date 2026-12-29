package com.jio.dms.pricing.ajio.service.impl;

import com.jio.dms.pricing.ajio.service.ImpactGenerationService;
import com.jio.dms.pricing.platform.repository.FileDataRequestLogRepository;
import com.jio.dms.pricing.platform.repository.ImpactPrecomputedDataRepository;
import com.jio.dms.pricing.platform.repository.model.FileDataRequestLog;
import com.jio.dms.pricing.platform.repository.model.ImpactPrecomputedData;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ImpactGenerationServiceImpl implements ImpactGenerationService {
  private final ImpactPrecomputedDataRepository impactPrecomputedDataRepository;
  private final FileDataRequestLogRepository fileDataRequestLogRepository;

  @Override
  public boolean isComputionComplete(String shortCode) {
    Optional<FileDataRequestLog> fdrl = fileDataRequestLogRepository.findByShortCode(shortCode);
    return impactPrecomputedDataRepository.countBySheetId(shortCode) >= fdrl.get().getAffectedJioCodeCount();
  }

  @Override
  public void generateReport(String shortCode, FileDataRequestLog fdrl, String missingJioCodes) throws IOException {
    try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      Sheet sheet = workbook.createSheet("Sample Data");

      // Header row
      Row headerRow = sheet.createRow(0);
      String[] columns = {
          "Merchant Type",
          "Serviceability Level",
          "Serviceability Value",
          "L1(Family)",
          "L2(Class)",
          "L3(Brick)",
          "Brand ID",
          "Style ID",
          "startdate",
          "enddate",
          "Mark up/down %age",
          "No of Products Impacted",
          "No of Brands / Brand Name",
          "Article Name",
          "Current Price",
          "System Computed Price",
          "TD",
          "Rule Id"
      };
      for (int i = 0; i < columns.length; i++) {
        Cell cell = headerRow.createCell(i);
        cell.setCellValue(columns[i]);
      }

      List<ImpactPrecomputedData> impact = impactPrecomputedDataRepository.findBySheetId(shortCode);

//      int rowNum = 1;
//      for (ImpactPrecomputedData rowData : impact) {
//        Row row = sheet.createRow(rowNum++);
//      }

      workbook.write(out);
    }
  }
}
