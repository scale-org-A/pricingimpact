package com.jio.dms.pricing.platform.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;

@Slf4j
public class ExcelValidationUtil {
    public static void validateUploadedExcel(MultipartFile file) throws IOException {
        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {

            for (Sheet sheet : workbook) {
                for (Row row : sheet) {
                    for (Cell cell : row) {
                        String cellValue = getCellValue(cell);
                        if (startsWithDangerousCharacter(cellValue)) {
                            log.error("Potential formula injection risk detected in cell: {}", cellValue);
                            throw new IllegalArgumentException("Excel file contains formula injection risk: " + cellValue);
                        }
                    }
                }
            }
        }
    }

    private static String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                return String.valueOf(cell.getNumericCellValue()).trim();
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue()).trim();
            case FORMULA:
                return "=" + cell.getCellFormula();
            default:
                return "";
        }
    }

    private static boolean startsWithDangerousCharacter(String value) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }

        // Remove all non-printable and invisible characters
        value = value.replaceAll("[^\\x20-\\x7E]", "").trim();

        if (value.isEmpty()) {
            return false;
        }

        char firstChar = value.charAt(0);
        return firstChar == '=' || firstChar == '@';
    }
}
