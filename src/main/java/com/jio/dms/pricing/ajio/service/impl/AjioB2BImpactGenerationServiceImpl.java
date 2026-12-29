package com.jio.dms.pricing.ajio.service.impl;

import com.fynd.dms.constants.CommonConstants;
import com.jio.dms.pricing.ajio.service.ImpactGenerationService;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.repository.*;
import com.jio.dms.pricing.platform.repository.dto.SellingPriceDTO;
import com.jio.dms.pricing.platform.repository.model.*;
import com.jio.dms.pricing.platform.service.FyndFdkService;
import com.jio.dms.pricing.platform.util.CommonUtil;
import com.sdk.common.model.FDKException;
import com.sdk.common.model.FDKServerResponseError;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AjioB2BImpactGenerationServiceImpl implements ImpactGenerationService {
    private final ImpactPrecomputedDataRepository impactPrecomputedDataRepository;
    private final FileDataRequestLogRepository fileDataRequestLogRepository;
    private final ImpactPromotionRulesRepository impactPromotionRulesRepository;
    private final TenantDataConfigurationRepository tenantDataConfigurationRepository;
    private final ProductsRepository productsRepository;

    private static final Logger logger = LoggerFactory.getLogger(AjioB2BImpactGenerationServiceImpl.class.getName());
    @Qualifier("FyndFDKAjioServiceImpl")
    @Autowired
    private FyndFdkService fdkService;

    @Override
    public boolean isComputionComplete(String shortCode) {
        Optional<FileDataRequestLog> fdrl = fileDataRequestLogRepository.findByShortCode(shortCode);
        return impactPrecomputedDataRepository.countBySheetId(shortCode) >= fdrl.get().getAffectedJioCodeCount();
    }

    @Override
    public void generateReport(String shortCode, FileDataRequestLog fdrl, String missingJioCodes) throws IOException, OperationFailedException, FDKServerResponseError, FDKException, InvocationTargetException, IllegalAccessException {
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
                    "Jio Code",
                    "startdate",
                    "enddate",
                    "Mark up/down %age",
                    "No of Products Impacted",
                    "No of Brands / Brand Name",
                    "Article Name",
                    "Current Price",
                    "System Computed Price",
                    "TD",
                    "Rule Id",
                    "Pack Jio Code"
            };
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
            }

            List<ImpactPrecomputedData> jioCodesThatAreImpacted = impactPrecomputedDataRepository.findBySheetId(shortCode);
            boolean isImpactedJiocodesExceedsThreshold = checkIfImpactedJiocodesExceedsThreshold(jioCodesThatAreImpacted, shortCode);
            if(isImpactedJiocodesExceedsThreshold){
                generateImpactReportByTruncatingJioCodesAtBrandLevel(jioCodesThatAreImpacted, sheet, workbook, out, shortCode, fdrl, missingJioCodes);
            }
            else{
                generateImpactReport(jioCodesThatAreImpacted, sheet, workbook, out, shortCode, fdrl, missingJioCodes);
            }

            try {
                String cdn_url = fdkService.fileUpload(
                        CommonConstant.AJIO_B2B,
                        "Impact report" + shortCode,
                        CommonConstant.XLSX_MIME_TYPE,
                        out.size(),
                        CommonConstants.AWS_NAMESPACE,
                        out.toByteArray(),
                        CommonConstants.EXTENSION_SLUG,
                        null
                ).get();

                fdrl.setImpactFilePath(cdn_url);

            } catch (Exception e) {
                throw new OperationFailedException("Error while uploading impact report");
            }
        }
    }

    private void generateImpactReport(List<ImpactPrecomputedData> jioCodesThatAreImpacted, Sheet sheet, Workbook workbook, ByteArrayOutputStream out, String shortCode, FileDataRequestLog fdrl, String missingJioCodes) throws IOException, OperationFailedException{
        jioCodesThatAreImpacted.forEach(jioCode -> {

            if (jioCode != null && jioCode.getData() != null && jioCode.getData().getSellingPrices() != null) {
                jioCode.getData().getSellingPrices().forEach(eachPrice -> {
                    String ruleId = null;
                    if (eachPrice.getAppliedRules() != null && eachPrice.getAppliedRules().size() > 0) {
                        ruleId = eachPrice.getAppliedRules().iterator().next();
                    }
                    if (ruleId != null) {
                        Optional<ImpactPromotionRules> rule = impactPromotionRulesRepository.findByIdAndSheetId(ruleId, shortCode);
                        if (rule.isPresent()) {
                            Row row = sheet.createRow(sheet.getLastRowNum() + 1);
                            row.createCell(0).setCellValue(eachPrice.getUserGroup());
                            row.createCell(1).setCellValue(rule.get().getServiceabilityLevel());
                            row.createCell(2).setCellValue(String.join(",", rule.get().getServiceabilityValue()));
                            row.createCell(3).setCellValue(rule.get().getL1());
                            row.createCell(4).setCellValue(rule.get().getL2());
                            row.createCell(5).setCellValue(rule.get().getL3());
                            row.createCell(6).setCellValue(rule.get().getBrand());
                            row.createCell(7).setCellValue(rule.get().getStyle());
                            row.createCell(8).setCellValue(eachPrice.getJioCode());
                            row.createCell(9).setCellValue(CommonUtil.formatDate(rule.get().getStartDate()));
                            row.createCell(10).setCellValue(CommonUtil.formatDate(rule.get().getEndDate()));
                            row.createCell(11).setCellValue(rule.get().getValue());
                            row.createCell(12).setCellValue("");
                            row.createCell(13).setCellValue("");
                            row.createCell(14).setCellValue("");
                            row.createCell(15).setCellValue(eachPrice.getWsp());
                            row.createCell(16).setCellValue(eachPrice.getRevisedWsp());
                            row.createCell(17).setCellValue(eachPrice.getTradeDiscount());
                            row.createCell(18).setCellValue(ruleId);
                            row.createCell(19).setCellValue(eachPrice.getPackJioCode());
                        }
                    }
                });
            }
        });
        if (Objects.nonNull(missingJioCodes)) {
            Row failedRow = sheet.createRow(sheet.getLastRowNum() + 1);
            failedRow.createCell(0).setCellValue("FailedJioCodes");
            failedRow.createCell(1).setCellValue(missingJioCodes);
        }
        workbook.write(out);
    }

    private void generateImpactReportByTruncatingJioCodesAtBrandLevel(List<ImpactPrecomputedData> jioCodesThatAreImpacted, Sheet sheet, Workbook workbook, ByteArrayOutputStream out, String shortCode, FileDataRequestLog fdrl, String missingJioCodes) throws IOException, OperationFailedException{
        Map<String, Map<String, Integer>> ruleIdBrandNameArticleMap = new HashMap<>(); // ruleId -> brandName -> noOfArticles
        jioCodesThatAreImpacted.forEach(impactPrecomputedData -> {
            String jioCode = impactPrecomputedData.getJioCode();
            Optional<Products> productOptional = productsRepository.findByJioCodeAndTenant_TenantName(jioCode, CommonConstant.AJIO_B2B);
            if(productOptional.isPresent()){
                Products product = productOptional.get();
                if(Objects.nonNull(impactPrecomputedData.getData()) && Objects.nonNull(impactPrecomputedData.getData().getSellingPrices())){
                    Set<SellingPriceDTO> sellingPrices = impactPrecomputedData.getData().getSellingPrices();
                    sellingPrices.forEach(sellingPriceDTO -> {
                        if(Objects.nonNull(sellingPriceDTO.getAppliedRules())){
                            String ruleId = sellingPriceDTO.getAppliedRules().stream().toList().get(0);
                            ruleIdBrandNameArticleMap
                                    .computeIfAbsent(ruleId, k -> new HashMap<>())
                                    .merge(product.getBrand(), 1, Integer::sum);
                        }
                    });
                }
            }
        });

        ruleIdBrandNameArticleMap.forEach((ruleId, brandNameArticleMap) -> {
            Optional<ImpactPromotionRules> ruleOptional = impactPromotionRulesRepository.findByIdAndSheetId(ruleId, shortCode);
            if(ruleOptional.isPresent()){
                ImpactPromotionRules rule = ruleOptional.get();
                brandNameArticleMap.forEach((brandName, articlesCount) -> {
                    Row row = sheet.createRow(sheet.getLastRowNum() + 1);
                    row.createCell(0).setCellValue(rule.getUserGroup());
                    row.createCell(1).setCellValue(rule.getServiceabilityLevel());
                    row.createCell(2).setCellValue(String.join(",", rule.getServiceabilityValue()));
                    row.createCell(3).setCellValue(rule.getL1());
                    row.createCell(4).setCellValue(rule.getL2());
                    row.createCell(5).setCellValue(rule.getL3());
                    row.createCell(6).setCellValue(rule.getBrand());
                    row.createCell(7).setCellValue(rule.getStyle());
                    row.createCell(8).setCellValue("");
                    row.createCell(9).setCellValue(CommonUtil.formatDate(rule.getStartDate()));
                    row.createCell(10).setCellValue(CommonUtil.formatDate(rule.getEndDate()));
                    row.createCell(11).setCellValue(rule.getValue());
                    row.createCell(12).setCellValue(articlesCount);
                    row.createCell(13).setCellValue(brandName);
                    row.createCell(14).setCellValue("");
                    row.createCell(15).setCellValue("");
                    row.createCell(16).setCellValue("");
                    row.createCell(17).setCellValue("");
                    row.createCell(18).setCellValue(ruleId);
                    row.createCell(19).setCellValue("");

                });
            }
        });
        if (Objects.nonNull(missingJioCodes)) {
            Row failedRow = sheet.createRow(sheet.getLastRowNum() + 1);
            failedRow.createCell(0).setCellValue("FailedJioCodes");
            failedRow.createCell(1).setCellValue(missingJioCodes);
        }
        workbook.write(out);
    }

    private boolean checkIfImpactedJiocodesExceedsThreshold(List<ImpactPrecomputedData> jioCodesThatAreImpacted, String sheetId) {
        int impactedPricesCount = 0;
        for (ImpactPrecomputedData impactPrecomputedData : jioCodesThatAreImpacted) {
            if (Objects.nonNull(impactPrecomputedData.getData()) && Objects.nonNull(impactPrecomputedData.getData().getSellingPrices())) {
                Set<SellingPriceDTO> sellingPrices = impactPrecomputedData.getData().getSellingPrices();
                for (SellingPriceDTO sellingPriceDTO : sellingPrices) {
                    if (!ObjectUtils.isEmpty(sellingPriceDTO.getAppliedRules())) {
                        String ruleId = sellingPriceDTO.getAppliedRules().stream().toList().get(0);
                        Optional<ImpactPromotionRules> ruleOptional = impactPromotionRulesRepository.findByIdAndSheetId(ruleId, sheetId);
                        if (ruleOptional.isPresent()) {
                            impactedPricesCount++;
                        }
                    }
                }
            }
        }
        TenantDataConfiguration thresholdConfig = tenantDataConfigurationRepository.findFirstByTenant(CommonConstant.AJIO_B2B);
        return impactedPricesCount > thresholdConfig.getImpactSheetThreshold();
    }
}
