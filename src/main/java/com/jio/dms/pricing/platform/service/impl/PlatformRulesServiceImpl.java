package com.jio.dms.pricing.platform.service.impl;

import com.fynd.dms.util.CommonUtils;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.repository.PromotionRulesRepository;
import com.jio.dms.pricing.platform.repository.impl.AjioDistPromotionRulesRepositoryImpl;
import com.jio.dms.pricing.platform.repository.impl.AjioRetailerPromotionRulesRepositoryImpl;
import com.jio.dms.pricing.platform.repository.model.PromotionRules;
import com.jio.dms.pricing.platform.service.PlatformRulesService;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
public class PlatformRulesServiceImpl implements PlatformRulesService {

  private static final Logger logger = Logger.getLogger(PlatformRulesService.class.getName());
  @Autowired
  private PromotionRulesRepository rulesRepository;
  @Autowired
  private AjioRetailerPromotionRulesRepositoryImpl ajioRetailerPromotionRulesRepository;
  @Autowired
  private AjioDistPromotionRulesRepositoryImpl ajioDistPromotionRulesRepository;
  @Autowired
  private MongoTemplate mongoTemplate;

  @Override
  public File downloadActiveRules(String tenant) throws OperationFailedException {
    List<PromotionRules> rules;
    if (Tenant.AJIO_B2B.name().equalsIgnoreCase(tenant)) {
      rules = ajioRetailerPromotionRulesRepository.findRulesGroupedByValues(true);

      return convertToRetailerExcel(rules, CommonConstant.EXISTING_RULES_EXCEL_NAME);
    } else if (Tenant.AJIO_DIST.name().equalsIgnoreCase(tenant)) {
      rules = ajioDistPromotionRulesRepository.findRulesGroupedByValues(true);
      return convertToDistExcel(rules, CommonConstant.EXISTING_RULES_EXCEL_NAME);
    }

    return null;
  }

  @Override
  public File downloadExpiredRules(String tenant) throws OperationFailedException {
    List<PromotionRules> rules = new ArrayList<>();
    if (Tenant.AJIO_B2B.name().equalsIgnoreCase(tenant)) {
      rules = ajioRetailerPromotionRulesRepository.findRulesGroupedByValues(false);
      return convertToRetailerExcel(rules, CommonConstant.EXPIRED_RULES_EXCEL_NAME);
    } else if (Tenant.AJIO_DIST.name().equalsIgnoreCase(tenant)) {
      rules = ajioDistPromotionRulesRepository.findRulesGroupedByValues(false);
      return convertToDistExcel(rules, CommonConstant.EXPIRED_RULES_EXCEL_NAME);
    }

    return null;
  }

  private File convertToRetailerExcel(List<PromotionRules> rules, String filename) throws OperationFailedException {
    Workbook workbook = new XSSFWorkbook();
    Sheet sheet = workbook.createSheet(filename);

    Row header = sheet.createRow(0);
    List<String> headers =
      Arrays.asList(
        com.jio.dms.pricing.ajio.constant.CommonConstant.USER_GROUP_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.SERVICEABILITY_LEVEL_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.SERVICEABILITY_VALUE_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.L1_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.L2_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.L3_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.BRAND_ID_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.STYLE_ID_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.START_DATE_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.END_DATE_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.VALUE_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.CB_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.CA_COLUMN
      );

    for (int i = 0; i < headers.size(); i++) {
      Cell headerCell = header.createCell(i);
      headerCell.setCellValue(headers.get(i));
    }

    int rowIdx = 1;

    for (PromotionRules rule : rules) {
      Row row = sheet.createRow(rowIdx++);
      Instant startEpoch = Instant.ofEpochMilli(rule.getStartDate());
      Instant endEpoch = Instant.ofEpochMilli(rule.getEndDate());
      Instant uploadEpoch = Instant.ofEpochMilli(rule.getUpdatedTime());

      Date startDate = Date.from(startEpoch);
      Date endDate = Date.from(endEpoch);
      Date uploadDate = Date.from(uploadEpoch);

      SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");
      String formattedStartDate = formatter.format(startDate);
      String formattedEndDate = formatter.format(endDate);
      String formattedUploadDate = formatter.format(uploadDate);
      row.createCell(1).setCellValue(rule.getUserGroup());
      row.createCell(2).setCellValue(rule.getServiceabilityLevel());
      row.createCell(3)
        .setCellValue(rule.getServiceabilityValue().stream().collect(Collectors.joining(",")));
      row.createCell(4).setCellValue(rule.getL1());
      row.createCell(5).setCellValue(rule.getL2());
      row.createCell(6).setCellValue(rule.getL3());
      row.createCell(7).setCellValue(rule.getBrand());
      row.createCell(8).setCellValue(rule.getStyle());
      row.createCell(9).setCellValue(formattedStartDate);
      row.createCell(10).setCellValue(formattedEndDate);
      row.createCell(11).setCellValue(rule.getValue());
      row.createCell(12).setCellValue(rule.getRuleCreatedBy());
      row.createCell(13).setCellValue(formattedUploadDate);
    }

    ByteArrayOutputStream out = new ByteArrayOutputStream();

    try {
      workbook.write(out);
      ByteArrayInputStream inputStream = new ByteArrayInputStream(out.toByteArray());
      out.close();

      return CommonUtils.convertToXlsFile(inputStream, filename);
    } catch (IOException e) {
      logger.log(Level.SEVERE, e.getMessage());
      throw new OperationFailedException("Unable to write rules download excel file");
    }
  }

  private File convertToDistExcel(List<PromotionRules> rules, String filename) throws OperationFailedException {
    Workbook workbook = new XSSFWorkbook();
    Sheet sheet = workbook.createSheet(filename);

    Row header = sheet.createRow(0);
    List<String> headers =
      Arrays.asList(
        com.jio.dms.pricing.ajio.constant.CommonConstant.USER_GROUP_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.SERVICEABILITY_LEVEL_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.SERVICEABILITY_VALUE_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.L1_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.L2_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.L3_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.BRAND_ID_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.STYLE_ID_COLUMN,
              com.jio.dms.pricing.ajio.constant.CommonConstant.ARTICLE_ID_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.ABSOLUTE_PRICING_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.RETAILER_MARGIN_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.ADDITIONAL_SCHEME_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.DISTRIBUTOR_MARGIN_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.START_DATE_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.END_DATE_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.CB_COLUMN,
        com.jio.dms.pricing.ajio.constant.CommonConstant.CA_COLUMN
      );

    for (int i = 0; i < headers.size(); i++) {
      Cell headerCell = header.createCell(i);
      headerCell.setCellValue(headers.get(i));
    }

    int rowIdx = 1;

    for (PromotionRules rule : rules) {
      Row row = sheet.createRow(rowIdx++);

      Instant startEpoch = Instant.ofEpochMilli(rule.getStartDate());
      Instant endEpoch = Instant.ofEpochMilli(rule.getEndDate());
      Instant uploadEpoch = Instant.ofEpochMilli(rule.getUpdatedTime());

      Date startDate = Date.from(startEpoch);
      Date endDate = Date.from(endEpoch);
      Date uploadDate = Date.from(uploadEpoch);

      SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");
      String formattedStartDate = formatter.format(startDate);
      String formattedEndDate = formatter.format(endDate);
      String formattedUploadDate = formatter.format(uploadDate);

      row.createCell(0).setCellValue(rule.getUserGroup());
      row.createCell(1).setCellValue(rule.getServiceabilityLevel());
      row.createCell(2)
        .setCellValue(rule.getServiceabilityValue().stream().collect(Collectors.joining(",")));
      row.createCell(3).setCellValue(rule.getL1());
      row.createCell(4).setCellValue(rule.getL2());
      row.createCell(5).setCellValue(rule.getL3());
      row.createCell(6).setCellValue(rule.getBrand());
      row.createCell(7).setCellValue(rule.getStyle());
      row.createCell(8).setCellValue(rule.getArticleId());
      row.createCell(9).setCellValue(rule.getAbsolutePrice());
      row.createCell(10).setCellValue(rule.getRetailerMargin());
      row.createCell(11).setCellValue(rule.getAdditionalScheme());
      row.createCell(12).setCellValue(rule.getFinalDistributorMargin());
      row.createCell(13).setCellValue(formattedStartDate);
      row.createCell(14).setCellValue(formattedEndDate);
      row.createCell(15).setCellValue(rule.getRuleCreatedBy());
      row.createCell(16).setCellValue(formattedUploadDate);
    }

    ByteArrayOutputStream out = new ByteArrayOutputStream();

    try {
      workbook.write(out);
      ByteArrayInputStream inputStream = new ByteArrayInputStream(out.toByteArray());
      out.close();

      return CommonUtils.convertToXlsFile(inputStream, filename);
    } catch (IOException e) {
      logger.log(Level.SEVERE, e.getMessage());
      throw new OperationFailedException("Unable to write rules download excel file");
    }
  }
}
