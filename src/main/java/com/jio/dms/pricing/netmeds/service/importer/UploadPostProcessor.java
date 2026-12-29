package com.jio.dms.pricing.netmeds.service.importer;

import com.jio.dms.pricing.netmeds.constant.CommonConstant;
import com.jio.dms.pricing.netmeds.service.dto.ErrorExcelFileDTO;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.service.FyndFdkService;
import lombok.RequiredArgsConstructor;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.fynd.dms.constants.CommonConstants.AWS_NAMESPACE;
import static com.fynd.dms.constants.CommonConstants.EXTENSION_SLUG;

@Component
@RequiredArgsConstructor
public class UploadPostProcessor {

    private static final Logger logger = LoggerFactory.getLogger(NetmedsRuleImportHandler.class.getName());

    @Autowired
    @Qualifier("FyndFDKNetmedsServiceImpl")
    private FyndFdkService fdkService;

    public String createExcelFileAndUpload(List<Map<String, String>> bd, List<Map<String, String>> ad) {
        List<String> bdColumns = CommonConstant.FILE_DETAILS_NETMEDS_BD;
        List<String> adColumns = CommonConstant.FILE_DETAILS_NETMEDS_AD;
        String cdn = "";
        try {
            File productFileForPriceUpdate =
                    createFile(
                            ErrorExcelFileDTO.builder()
                                    .bdColumns(bdColumns)
                                    .adColumns(adColumns)
                                    .fileName("ErrorFile-" + LocalDateTime.now())
                                    .adErrors(ad)
                                    .bdErrors(bd)
                                    .build());
            cdn = uploadFileToFynd(productFileForPriceUpdate);
        } catch (Exception e) {
            logger.atError()
                .log("Failed to export", e);
        }
        return cdn;
    }

    public File createFile(ErrorExcelFileDTO excelFileDTO) throws OperationFailedException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet("Base Discount Errors");
            XSSFRow row;
            int rowId = 0;
            row = sheet.createRow(rowId++);
            List<String> columns = excelFileDTO.getBdColumns();
            for (int columnCount = 0; columnCount < columns.size(); columnCount++) {
                XSSFCell cell = row.createCell(columnCount);
                cell.setCellValue(columns.get(columnCount));
            }
            for (Map<String, String> data : excelFileDTO.getBdErrors()) {
                row = sheet.createRow(rowId++);
                for (int columnCount = 0; columnCount < columns.size(); columnCount++) {
                    XSSFCell cell = row.createCell(columnCount);
                    if (data.containsKey(columns.get(columnCount))) {
                        cell.setCellValue(data.get(columns.get(columnCount)));
                    }
                }
            }

            XSSFSheet sheet1 = workbook.createSheet("Additional Discount Errors");
            XSSFRow row1;
            int rowId1 = 0;
            row1 = sheet1.createRow(rowId1++);
            List<String> columns1 = excelFileDTO.getAdColumns();
            for (int columnCount = 0; columnCount < columns1.size(); columnCount++) {
                XSSFCell cell = row1.createCell(columnCount);
                cell.setCellValue(columns1.get(columnCount));
            }
            for (Map<String, String> data : excelFileDTO.getAdErrors()) {
                row1 = sheet1.createRow(rowId1++);
                for (int columnCount = 0; columnCount < columns1.size(); columnCount++) {
                    XSSFCell cell = row1.createCell(columnCount);
                    if (data.containsKey(columns1.get(columnCount))) {
                        cell.setCellValue(data.get(columns1.get(columnCount)));
                    }
                }
            }

            FileOutputStream fos = new FileOutputStream(excelFileDTO.getFileName() + ".xlsx");
            workbook.write(fos);
            fos.close();
        } catch (Exception e) {
            throw new OperationFailedException(e.getMessage());
        }
        Path path = Paths.get(excelFileDTO.getFileName() + ".xlsx");
        return path.toFile();
    }

    public String uploadFileToFynd(File file) {
        try {
            String cdn_url =
                    fdkService
                            .fileUpload(
                                    com.jio.dms.pricing.platform.constant.CommonConstant.NETMEDS,
                                    UUID.randomUUID().toString(),
                                    com.jio.dms.pricing.platform.constant.CommonConstant.TEXT_CSV_TYPE,
                                    (int) file.length(),
                                    AWS_NAMESPACE,
                                    Files.readAllBytes(file.toPath()),
                                    EXTENSION_SLUG,
                                    null)
                            .get();
            logger.atInfo().addKeyValue("cdnUrl", cdn_url).log("File uploaded");
            return cdn_url;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
