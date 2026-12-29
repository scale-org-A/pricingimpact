package com.jio.dms.pricing.ajio.service.impl;

import com.fynd.dms.constants.CommonConstants;
import com.jio.dms.pricing.ajio.service.ImpactGenerationService;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.repository.*;
import com.jio.dms.pricing.platform.repository.dto.DistSellingPriceDTO;
import com.jio.dms.pricing.platform.repository.model.*;
import com.jio.dms.pricing.platform.service.FyndFdkService;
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
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AjioDistImpactGenerationServiceImpl implements ImpactGenerationService {
    private final ImpactPrecomputedDataRepository impactPrecomputedDataRepository;
    private final FileDataRequestLogRepository fileDataRequestLogRepository;
    private final PromotionRulesRepository promotionRulesRepository;
    private final ImpactPromotionRulesRepository impactPromotionRulesRepository;
    private final TenantDataConfigurationRepository tenantDataConfigurationRepository;
    private final ProductsRepository productsRepository;
    private final PrecomputedDataRepository precomputedDataRepository;

    private static final Logger logger = LoggerFactory.getLogger(AjioDistImpactGenerationServiceImpl.class.getName());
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
                    "Article ID",
                    "Start Date",
                    "End Date",
                    "Absolute Price",
                    "Retailer Margin",
                    "Additional Scheme",
                    "Distributor Margin",
                    "No of Products Impacted",
                    "Brand Name",
                    "Jiocode",
                    "System Computed Price",
                    "Rule Id"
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

    private void generateImpactReportByTruncatingJioCodesAtBrandLevel(List<ImpactPrecomputedData> jioCodesThatAreImpacted, Sheet sheet, Workbook workbook, ByteArrayOutputStream out, String shortCode, FileDataRequestLog fdrl, String missingJioCodes)throws IOException, OperationFailedException {
        Map<String, Map<String, Integer>> ruleIdBrandNameArticleMap = new HashMap<>(); // ruleId -> brandName -> noOfArticles
        jioCodesThatAreImpacted.forEach(impactPrecomputedData -> {
            String jioCode = impactPrecomputedData.getJioCode();
            Optional<Products> productOptional = productsRepository.findByJioCodeAndTenant_TenantName(jioCode, CommonConstant.AJIO_DIST);
            if(productOptional.isPresent()){
                Products product = productOptional.get();
                if(Objects.nonNull(impactPrecomputedData.getData()) && Objects.nonNull(impactPrecomputedData.getData().getDistPrices())){
                    List<DistSellingPriceDTO> distPrices = impactPrecomputedData.getData().getDistPrices();
                    distPrices.forEach(sellingPriceDTO -> {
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
                    row.createCell(8).setCellValue(rule.getArticleId());
                    row.createCell(9).setCellValue(rule.getStartDate());
                    row.createCell(10).setCellValue(rule.getEndDate());
                    row.createCell(11).setCellValue(rule.getAbsolutePrice());
                    row.createCell(12).setCellValue(rule.getRetailerMargin());
                    row.createCell(13).setCellValue(rule.getAdditionalScheme());
                    row.createCell(14).setCellValue(rule.getFinalDistributorMargin());
                    row.createCell(15).setCellValue(articlesCount);
                    row.createCell(16).setCellValue(brandName);
                    row.createCell(17).setCellValue("");
                    row.createCell(18).setCellValue("");
                    row.createCell(19).setCellValue(ruleId);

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

    private void generateImpactReport(List<ImpactPrecomputedData> jioCodesThatAreImpacted, Sheet sheet, Workbook workbook, ByteArrayOutputStream out, String shortCode, FileDataRequestLog fdrl, String missingJioCodes) throws IOException, OperationFailedException{
        jioCodesThatAreImpacted.forEach(jioCode -> {

            if (jioCode != null && jioCode.getData() != null && jioCode.getData().getDistPrices() != null) {
                // Optional<PrecomputedData> existingPrice = precomputedDataRepository.findFirstByJioCode(jioCode.getJioCode());
                // List<DistSellingPriceDTO> distPrices;
                // if(existingPrice.isPresent()){
                //     PriceForJioCodeDTO data = existingPrice.get().getData();
                //    distPrices = data.getDistPrices();
                // } else {
                //     distPrices = null;
                // }

                jioCode.getData().getDistPrices().forEach(eachPrice -> {
                    String ruleId = null;
                    if (eachPrice.getAppliedRules() != null && eachPrice.getAppliedRules().size() > 0) {
                        ruleId = eachPrice.getAppliedRules().iterator().next();
                    }
                    if (ruleId != null) {
                        Optional<ImpactPromotionRules> rule = impactPromotionRulesRepository.findByIdAndSheetId(ruleId, shortCode);
                        if (rule.isPresent()) {
                            // Double currentPrice = 0.0;
                            // if(distPrices!=null && distPrices.size()>0){
                            //     for(DistSellingPriceDTO price : distPrices){
                            //         if(price.getUserGroup().equalsIgnoreCase(eachPrice.getUserGroup()) &&
                            //                 price.getServLevel()!=null && price.getServLevel().name().equals(eachPrice.getServLevel().name())){
                            //             currentPrice = price.getPtdWithScaledGST();
                            //         }
                            //     }
                            // }
                            Row row = sheet.createRow(sheet.getLastRowNum() + 1);
                            row.createCell(0).setCellValue(eachPrice.getUserGroup());
                            row.createCell(1).setCellValue(rule.get().getServiceabilityLevel());
                            row.createCell(2).setCellValue(String.join(",", rule.get().getServiceabilityValue()));
                            row.createCell(3).setCellValue(rule.get().getL1());
                            row.createCell(4).setCellValue(rule.get().getL2());
                            row.createCell(5).setCellValue(rule.get().getL3());
                            row.createCell(6).setCellValue(rule.get().getBrand());
                            row.createCell(7).setCellValue(rule.get().getStyle());
                            row.createCell(8).setCellValue(rule.get().getArticleId());

                            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z");
                            long epochStartDate = rule.get().getStartDate();
                            long epochEndDate = rule.get().getEndDate();
                            ZonedDateTime zonedStartDate = Instant.ofEpochMilli(epochStartDate).atZone(ZoneId.systemDefault());
                            ZonedDateTime zonedEndDate = Instant.ofEpochMilli(epochEndDate).atZone(ZoneId.systemDefault());
                            String formattedStartDate = zonedStartDate.format(formatter);
                            String formattedEndDate = zonedEndDate.format(formatter);

                            row.createCell(9).setCellValue(formattedStartDate);
                            row.createCell(10).setCellValue(formattedEndDate);
                            row.createCell(11).setCellValue(rule.get().getAbsolutePrice());
                            row.createCell(12).setCellValue(rule.get().getRetailerMargin());
                            row.createCell(13).setCellValue(rule.get().getAdditionalScheme());
                            row.createCell(14).setCellValue(rule.get().getFinalDistributorMargin());
                            row.createCell(15).setCellValue(1);
                            row.createCell(16).setCellValue(eachPrice.getBrand());
                            row.createCell(17).setCellValue(jioCode.getJioCode());
                            row.createCell(18).setCellValue(eachPrice.getPtdWithCorrectGST());
                            row.createCell(19).setCellValue(ruleId);
                            row.createCell(20).setCellValue(eachPrice.getPackJioCode());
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

    private boolean checkIfImpactedJiocodesExceedsThreshold(List<ImpactPrecomputedData> jioCodesThatAreImpacted, String sheetId) {
        int impactedPricesCount = 0;
        for (ImpactPrecomputedData impactPrecomputedData : jioCodesThatAreImpacted) {
            if (Objects.nonNull(impactPrecomputedData.getData()) && Objects.nonNull(impactPrecomputedData.getData().getDistPrices())) {
                List<DistSellingPriceDTO> distPrices = impactPrecomputedData.getData().getDistPrices();
                for (DistSellingPriceDTO distSellingPriceDTO : distPrices) {
                    if (!ObjectUtils.isEmpty(distSellingPriceDTO.getAppliedRules())) {
                        String ruleId = distSellingPriceDTO.getAppliedRules().stream().toList().get(0);
                        Optional<ImpactPromotionRules> ruleOptional = impactPromotionRulesRepository.findByIdAndSheetId(ruleId, sheetId);
                        if (ruleOptional.isPresent()) {
                            impactedPricesCount++;
                        }
                    }
                }
            }
        }
        TenantDataConfiguration thresholdConfig = tenantDataConfigurationRepository.findFirstByTenant(CommonConstant.AJIO_DIST);
        return impactedPricesCount > thresholdConfig.getImpactSheetThreshold();
    }
}
