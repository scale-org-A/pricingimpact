package com.jio.dms.pricing.ajio.service.importer;

import com.fynd.dms.constants.CommonConstants;
import com.jio.dms.pricing.ajio.constant.CommonConstant;
import com.jio.dms.pricing.ajio.model.ErrorExcelFileDTO;
import com.jio.dms.pricing.ajio.processor.RecomputePriceOnNewRulesProcessor;
import com.jio.dms.pricing.ajio.service.dto.ExcelDates;
import com.jio.dms.pricing.ajio.service.dto.ExcelErrors;
import com.jio.dms.pricing.ajio.service.dto.RulesExcelDTO;
import com.jio.dms.pricing.platform.enums.*;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.importOrchestrator.BaseImportOrchestrator;
import com.jio.dms.pricing.platform.repository.*;
import com.jio.dms.pricing.platform.repository.model.*;
import com.jio.dms.pricing.platform.service.FileIdGeneratorService;
import com.jio.dms.pricing.platform.service.FyndFdkService;
import com.jio.dms.pricing.platform.service.impl.ExcelToDtoConverterServiceImpl;
import com.jio.dms.pricing.platform.util.CommonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public abstract class CommonAjioRuleImportHandler<T extends MultipartFile, E extends ExcelFileExtension>
    implements BaseImportOrchestrator<T, E> {
  protected static final Logger logger = LoggerFactory.getLogger(AjioRuleImportHandler.class.getName());
  protected static final long TWO_YEARS = 63113904000L;
  @Autowired
  private CustomBrandMappingRepository brandMappingRepository;
  @Autowired
  private ExcelToDtoConverterServiceImpl<RulesExcelDTO> excelToDtoConverterService;
  @Autowired
  private RecomputePriceOnNewRulesProcessor processor;
  @Qualifier("FyndFDKAjioServiceImpl")
  @Autowired
  private FyndFdkService ajioFdkService;
  @Autowired
  private ProductsRepository productsRepository;
  @Autowired
  private CustomProductsRepository customProductsRepository;
  @Autowired
  private CustomCategoryMappingRepository categoryMappingRepository;
  @Autowired
  private ImpactPromotionRulesRepository impactPromotionRulesRepository;
  @Autowired
  private FileDataRequestLogRepository fileDataRequestLogRepository;
  @Autowired
  protected FileIdGeneratorService fileIdGeneratorService;
  @Autowired
  protected AuditInfoRepository auditInfoRepository;

  abstract public FileUploadType getFileUploadType();

  abstract void createPromotionRules(RulesExcelDTO dto, String requestedBy, FileDataRequestLog fdrl);

  abstract String getBeanType();

  @Override
  public void uploadFile(String requestedBy, MultipartFile file, ExcelFileExtension excelType)
      throws IllegalArgumentException, OperationFailedException, IOException {
    boolean isExcelImproper;
    ExcelErrors excelErrors = null;
    String errorMessage = "";
    InputStream stream = file.getInputStream();
    checkInputFileType(stream, excelType);
    FileDataRequestLog fdrl = createLogObject(requestedBy);
    fdrl.setFileName(file.getOriginalFilename());
    List<RulesExcelDTO> mappingExcelDTOS =
        excelToDtoConverterService
            .convertToDto(stream, RulesExcelDTO.class, excelType)
            .stream()
            .distinct()
            .toList();
    uploadIncomingFileToCDN(fdrl, file);
    try {
      excelErrors = isExcelImproper(mappingExcelDTOS);
      isExcelImproper = excelErrors.isError();
      if (isExcelImproper)
        errorMessage = String.join(", ", excelErrors.getErrorMessage());
    } catch (Exception e) {
      logger.atError().log("Operation failed", e);
      isExcelImproper = true;
      errorMessage = "Operation Failed";
    }

    if (isExcelImproper) {
      String errorFileCdnUrl = createExcelFileAndUpload(excelErrors.getTotalRows());
      fdrl.setErrorFilePath(errorFileCdnUrl);
      fdrl.setStatus(FileProcessingStatus.ERROR);
      fileDataRequestLogRepository.save(fdrl);
      if (this.getClass().getName().equals(AjioImpactRuleImportHandler.class.getName())) {
        AuditInfo auditInfo = new AuditInfo(Tenant.AJIO_B2B.toString(), fdrl.getShortCode(), null, null, null, AuditSheetStatus.ExcelValidationFailed, errorMessage, null);
        auditInfoRepository.save(auditInfo);
      }
      throw new OperationFailedException(errorMessage);
    }
    process(mappingExcelDTOS, excelType, fdrl, requestedBy);
  }

  private void checkInputFileType(InputStream stream, ExcelFileExtension excelType) {
    if (stream == null || excelType == null) {
      throw new IllegalArgumentException("Input data and excel type are mandatory fields");
    }
  }

  private void process(List<RulesExcelDTO> mappingExcelDTOS, ExcelFileExtension ignoredExcelType, FileDataRequestLog fdrl, String requestedBy) {
    for (RulesExcelDTO dto : mappingExcelDTOS) {
      createPromotionRules(dto, requestedBy,fdrl);
    }

    try {
      processor.processRules(fdrl);
    } catch (OperationFailedException e) {
      throw new RuntimeException(e);
    }
    fdrl.setStatus(FileProcessingStatus.IMPACT_PROCESSING);
    Set<String> affectedJioCodeSet = getAffectedJioCodes(fdrl);
    fdrl.setAffectedJioCodeCount(affectedJioCodeSet.size());
    fileDataRequestLogRepository.save(fdrl);
  }

  public Set<String> getAffectedJioCodes(FileDataRequestLog fdrl) {
    Set<String> affectedJioCodes = new HashSet<>();
    List<ImpactPromotionRules> rules = impactPromotionRulesRepository.findBySheetId(fdrl.getShortCode());
    rules.forEach(rule -> {
      String brandName = null;
      if (!CommonUtil.isNullOrBlank(rule.getBrand())) {
        Optional<BrandMapping> brand = brandMappingRepository.findByBrandUID(rule.getBrand());
        if (brand.isPresent())
          brandName = brand.get().getBrandName();
      }
      Set<Products> affectedProducts = customProductsRepository.getJioCodesByStyleCodeBrandL1L2L3(
              rule.getL1(), rule.getL2(), rule.getL3(), brandName, rule.getStyle());
      Set<String> products = affectedProducts.stream().filter(product -> CommonConstants.AJIO_B2B_TENANT_NAME.equalsIgnoreCase(product.getTenant().getTenantName())).map(Products::getJioCode).collect(Collectors.toSet());
      affectedJioCodes.addAll(products);
    });
    return affectedJioCodes;
  }

  private FileDataRequestLog createLogObject(String requestedBy) {
    return FileDataRequestLog.builder()
        .requestedBy(requestedBy)
        .requestedAt(System.currentTimeMillis())
        .tenant(com.jio.dms.pricing.platform.constant.CommonConstant.AJIO_B2B)
        .actionType(getFileUploadType())
        .fileType("Price Mark up/Mark down")
        .status(FileProcessingStatus.UPLOADED)
        .shortCode(fileIdGeneratorService.generateUniqueFileId())
        .build();
  }

  private void uploadIncomingFileToCDN(FileDataRequestLog fdrl, MultipartFile file) {
    Path dir = Path.of("");
    Path filepath = Paths.get(dir.toString(), file.getOriginalFilename());
    try (OutputStream os = Files.newOutputStream(filepath)) {
      os.write(file.getBytes());
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
    File files = filepath.toFile();
    String cdn_url = uploadFileToFynd(
        ajioFdkService,
        files,
        file.getOriginalFilename(),
        com.jio.dms.pricing.platform.constant.CommonConstant.XLSX_MIME_TYPE
    );
    fdrl.setUploadedFilePath(cdn_url);
  }

  private ExcelErrors isExcelImproper(List<RulesExcelDTO> mappingExcelDTOS)
      throws NoSuchAlgorithmException {
    int row = 1;
    List<String> errorList = new ArrayList<>();
    List<Map<String, String>> totalRows = new ArrayList<>();
    Set<String> hashesWithoutDates = new HashSet<>();
    Set<String> hashesWithDates = new HashSet<>();
    Map<Integer, ExcelDates> ruleRowWithDatesMap = new HashMap<>();
    if (mappingExcelDTOS.isEmpty()) {
      errorList.add("Could not read the excel. Please check the name of the sheet. It should be 'Rules'");
      Map<String, String> rowInProcess = new HashMap<>();
      rowInProcess.put(CommonConstant.ERROR_COLUMN,
          "Could not read the excel. Please check the name of the sheet. It should be 'Rules'");
      totalRows.add(rowInProcess);
    }
    for (RulesExcelDTO dto : mappingExcelDTOS) {
      Map<String, String> rowInProcess = new HashMap<>();
      String errorMsg = "";
      addDetailsToExcel(dto, rowInProcess);
      if (!CommonUtil.isNullOrBlank(dto.getStartDate())) {
        if (!validateStartDate(dto.getStartDate())) {
          errorList.add("Start Date is not proper in row " + row + " Use format: MM/dd/yyyy hh:mm:ss a");
          errorMsg = "\n Start Date is not proper in row " + row + " Use format: MM/dd/yyyy hh:mm:ss a";
        }

        if (!validateDateBackdated(dto.getStartDate())) {
          errorList.add("Start Date is back dated in row " + row);
          errorMsg = "\n Start Date is back dated in row " + row;
        }
      }

      if (!CommonUtil.isNullOrBlank(dto.getUserGroupType())) {
        if (!validateMerchantType(dto.getUserGroupType())) {
          errorList.add("Invalid merchant type in row " + row);
          errorMsg = errorMsg + "\n Invalid merchant type in row " + row;
        }
      }

      if (!CommonUtil.isNullOrBlank(dto.getUserGroupType())) {
        if (CommonConstant.RETAILER.equalsIgnoreCase(dto.getUserGroupType())) {
          if (CommonUtil.isNullOrBlank(dto.getMarkUpDown())) {
            errorList.add("Markup / Markdown should be present for Retailers " + row);
            errorMsg = errorMsg + "\n Markup / Markdown should be present for Retailers in row + row";
          }
        }
      }

      if (!CommonUtil.isNullOrBlank(dto.getEndDate())) {
        if (!validateEndDate(dto.getEndDate())) {
          errorList.add("End Date is not proper in row " + row + " Use format: MM/dd/yyyy hh:mm:ss a");
          errorMsg =
              errorMsg + "\n End Date is not proper in row " + row + " Use format: MM/dd/yyyy hh:mm:ss a";
        }

        if (!validateDateBackdated(dto.getStartDate())) {
          errorList.add("End Date is back dated in row " + row);
          errorMsg = "\n End Date is back dated in row " + row;
        }
      }

      if (CommonUtil.isPresent(dto.getEndDate()) && CommonUtil.isPresent(dto.getStartDate())) {
        if (validateEndDate(dto.getEndDate()) && validateStartDate(dto.getStartDate())) {
          try {
            SimpleDateFormat df = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");
            Date parsedStartDate = df.parse(dto.getStartDate());

            Date parsedEndDate = df.parse(dto.getEndDate());

            if (parsedStartDate.toInstant().toEpochMilli() > parsedEndDate.toInstant().toEpochMilli()) {
              errorList.add("End Date is less than start date in row " + row);
              errorMsg = "\n End Date is less than start date in row " + row;
            }

          } catch (Exception e) {

          }
        }
      }

      if (CommonUtil.isNullOrBlank(dto.getL1())
          && CommonUtil.isNullOrBlank(dto.getL2())
          && CommonUtil.isNullOrBlank(dto.getL3())
          && CommonUtil.isNullOrBlank(dto.getBrand())
          && CommonUtil.isNullOrBlank(dto.getStyle())) {
        errorList.add("Either of L1, L2, L3, Brand, Style is required " + row);
        errorMsg = errorMsg + "\n Either of L1, L2, L3, Brand, Style is required " + row;
      }

      List<String> valid = Arrays.asList("State", "Pincode", "National", "Region");
      if (CommonUtil.isNullOrBlank(dto.getServiceabilityLevel())
          || !valid.contains(dto.getServiceabilityLevel())) {
        errorList.add("Serviceability level is incorrect in row " + row);
        errorMsg = errorMsg + "\n Serviceability level is incorrect in row " + row;
      }

      if (!CommonUtil.isNullOrBlank(dto.getServiceabilityLevel())
          && valid.contains(dto.getServiceabilityLevel())) {
        if (CommonUtil.isNullOrBlank(dto.getServiceabilityValue())) {
          errorList.add("Serviceability value is empty in row " + row);
          errorMsg = errorMsg + "\n Serviceability value is empty in row " + row;
        }
      }

      if (Objects.nonNull(dto.getUserGroupType()) && dto.getUserGroupType().equalsIgnoreCase(CommonConstant.RETAILER)) {
        if (CommonUtil.isNullOrBlank(dto.getMarkUpDown())) {
          errorList.add("Incorrect mark up markdown percentage in row " + row);
          errorMsg = errorMsg + "\n Incorrect mark up markdown percentage in row " + row;
        } else if (Double.parseDouble(dto.getMarkUpDown()) > 100
            || Double.parseDouble(dto.getMarkUpDown()) < -100) {
          errorList.add("Incorrect mark up markdown percentage in row " + row);
          errorMsg = errorMsg + "\n Incorrect mark up markdown percentage in row " + row;
        }
      }

      if (Objects.nonNull(dto.getUserGroupType()) && dto.getUserGroupType().equalsIgnoreCase(CommonConstant.DISTRIBUTOR)) {
        if (!CommonUtil.isNullOrBlank(dto.getRetailerMargin())) {
          if (Double.parseDouble(dto.getRetailerMargin()) > 100 ||
              Double.parseDouble(dto.getRetailerMargin()) < -100) {
            errorList.add("Incorrect retailer margin percentage in row " + row);
            errorMsg = errorMsg + "\n Incorrect retailer margin percentage in row " + row;
          }
        }

        if (!CommonUtil.isNullOrBlank(dto.getAdditionalScheme())) {
          if (Double.parseDouble(dto.getAdditionalScheme()) > 100 ||
              Double.parseDouble(dto.getAdditionalScheme()) < -100) {
            errorList.add("Incorrect additional scheme percentage in row " + row);
            errorMsg = errorMsg + "\n Incorrect additional scheme percentage in row " + row;
          }
        }

        if (!CommonUtil.isNullOrBlank(dto.getFinalDistributorMargin())) {
          if (Double.parseDouble(dto.getFinalDistributorMargin()) > 100 ||
              Double.parseDouble(dto.getFinalDistributorMargin()) < -100) {
            errorList.add("Incorrect final distributor margin percentage in row " + row);
            errorMsg = errorMsg + "\n Incorrect final distributor margin percentage in row " + row;
          }
        }
      }

      if (CommonConstant.DISTRIBUTOR.equalsIgnoreCase(dto.getUserGroupType())) {
        if (!CommonUtil.isNullOrBlank(dto.getStyle())) {
          if (!CommonUtil.isNullOrBlank(dto.getL1()) ||
              !CommonUtil.isNullOrBlank(dto.getL2()) ||
              !CommonUtil.isNullOrBlank(dto.getL3()) ||
              !CommonUtil.isNullOrBlank(dto.getBrand())) {
            errorList.add("All filters should be blank if style_id is present");
            errorMsg = errorMsg + "\n All filters should be blank if style_id is present";
          }
        }
      }

      if (!CommonUtil.isNullOrBlank(dto.getL3())) {
        if (!validateL3(dto.getL3())) {
          errorList.add("Incorrect L3 in row " + row);
          errorMsg = errorMsg + "\n Incorrect L3 in row " + row;
        }
      }
      if (!CommonUtil.isNullOrBlank(dto.getL2())) {
        if (!validateL2(dto.getL2())) {
          errorList.add("Incorrect L2 in row " + row);
          errorMsg = errorMsg + "\n Incorrect L2 in row " + row;
        }
      }
      if (!CommonUtil.isNullOrBlank(dto.getL1())) {
        if (!validateL1(dto.getL1())) {
          errorList.add("Incorrect L1 in row " + row);
          errorMsg = errorMsg + "\n Incorrect L1 in row " + row;
        }
      }
      if (!CommonUtil.isNullOrBlank(dto.getBrand())) {
        if (!validateBrand(dto.getBrand())) {
          errorList.add("Incorrect Brand Id in row " + row);
          errorMsg = errorMsg + "\n Incorrect Brand Id in row " + row;
        }
      }

      if (CommonConstant.DISTRIBUTOR.equalsIgnoreCase(dto.getUserGroupType())) {
        if (CommonUtil.isPresent(dto.getStyle())) {
          if (CommonUtil.isPresent(dto.getL1())
              || CommonUtil.isPresent(dto.getL2())
              || CommonUtil.isPresent(dto.getL3())
              || CommonUtil.isPresent(dto.getBrand())
          ) {
            errorList.add("L1, L2, L3, brand cannot be present if style_id is present in row " + row);
            errorMsg =
                errorMsg + "L1, L2, L3, brand cannot be present if style_id is present in row " + row;
          }
        }
      }

      if (!CommonUtil.isNullOrBlank(dto.getStyle())) {
        if (!validateStyle(dto.getStyle())) {
          errorList.add("Incorrect style Id in row " + row);
          errorMsg = errorMsg + "\n Incorrect style Id in row " + row;
        }
      }
      String stringToHash = dto.getUserGroupType() +dto.getServiceabilityLevel()+ dto.getServiceabilityValue()
              + dto.getL1()+ dto.getL2() + dto.getL3() + dto.getBrand() + dto.getStyle()
              + dto.getStartDate()+ dto.getEndDate();
      String hashWithDate = CommonUtil.hashTheString(stringToHash);
      if (hashesWithDates.contains(hashWithDate)) {
        errorList.add("Excel contains duplicate rows");
        errorMsg = errorMsg + "\n This row is duplicate";
      }
      hashesWithDates.add(hashWithDate);

      long epochStart = CommonUtil.parseDateOrDefault(dto.getStartDate(), System.currentTimeMillis());
      long epochEnd = CommonUtil.parseDateOrDefault(dto.getEndDate(), System.currentTimeMillis() + TWO_YEARS);
      String stringToHash2 = dto.getUserGroupType() +dto.getServiceabilityLevel()+ dto.getServiceabilityValue()
              + dto.getL1()+ dto.getL2() + dto.getL3() + dto.getBrand() + dto.getStyle();
      String hasWithoutDate = CommonUtil.hashTheString(stringToHash2);
      if (hashesWithoutDates.contains(hasWithoutDate)) {
        for (Map.Entry<Integer, ExcelDates> rule : ruleRowWithDatesMap.entrySet()) {
          if (CommonUtil.isDateRangeConflicting(rule.getValue().getStartDate(), rule.getValue().getEndDate(), epochStart, epochEnd)) {
            String conflictMessage = String.format("Row No : %d and Row No : %d are Conflicting. All parameters—such as user group, serviceability level, serviceability value, L1, L2, brand, and style—are identical, with the only difference being the start and end dates. Since these dates overlap, please retain the correct entry and re-upload the file.", row, rule.getKey());
            logger.atInfo().log(conflictMessage);
            errorList.add(conflictMessage);
            errorMsg += "\n" + conflictMessage;
          }
        }
      }
      hashesWithoutDates.add(hasWithoutDate);
      ruleRowWithDatesMap.put(row, ExcelDates.builder().startDate(epochStart).endDate(epochEnd).build());

      rowInProcess.put(CommonConstant.ERROR_COLUMN, errorMsg);
      totalRows.add(rowInProcess);
      row++;
    }
    if (!errorList.isEmpty())
      return ExcelErrors.builder().totalRows(totalRows).errorMessage(errorList).error(true).build();
    else return ExcelErrors.builder().totalRows(totalRows).error(false).build();
  }

  private boolean validateStyle(String style) {
    String[] s = {style};
    List<Products> products = productsRepository.findAnyOfTheseStyles(s);
    return products.size() > 0;
  }

  private boolean validateStartDate(String date) {
    try {
      SimpleDateFormat df = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");
      df.parse(date);
      String year = date.substring(date.lastIndexOf("/") + 1);
      if (year.substring(0, year.indexOf(" ")).length() < 4)
        throw new Exception("Wrong year format");
    } catch (Exception e) {
      return false;
    }
    return true;
  }

  private boolean validateDateBackdated(String date) {
    try {
      SimpleDateFormat df = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");
      Date startDate = df.parse(date);
      logger.atInfo()
          .addKeyValue("startDate", startDate)
          .log("START DATE VALIDATION");

      return startDate.toInstant().toEpochMilli() > System.currentTimeMillis();
    } catch (Exception e) {
      return false;
    }
  }

  private boolean validateMerchantType(String merchantType) {
    return CommonConstant.MERCHANT_TYPES.contains(merchantType);
  }

  private boolean validateEndDate(String date) {
    try {
      SimpleDateFormat df = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");
      df.parse(date);
      String year = date.substring(date.lastIndexOf("/") + 1);
      if (year.substring(0, year.indexOf(" ")).length() < 4)
        throw new Exception("Wrong year format");
    } catch (Exception e) {
      return false;
    }
    return true;
  }

  private boolean validateBrand(String brand) {
    Optional<BrandMapping> brandMappingOptional = brandMappingRepository.findByBrandUID(brand);
    return brandMappingOptional.isPresent();
  }

  private boolean validateL3(String l3) {
    if (CommonUtil.isCaseInSensitiveAll(l3)) return true;

    Optional<CategoryMapping> categoryMappingOptional = categoryMappingRepository.findByL3CategorySlug(l3);
    return categoryMappingOptional.isPresent();
  }

  private boolean validateL2(String l2) {
    if (CommonUtil.isCaseInSensitiveAll(l2)) return true;

    Optional<CategoryMapping> categoryMappingOptional = categoryMappingRepository.findByL2CategorySlug(l2);
    return categoryMappingOptional.isPresent();
  }

  private boolean validateL1(String l1) {
    if (CommonUtil.isCaseInSensitiveAll(l1)) return true;

    Optional<CategoryMapping> categoryMappingOptional = categoryMappingRepository.findByL1CategorySlug(l1);
    return categoryMappingOptional.isPresent();
  }

  private void addDetailsToExcel(RulesExcelDTO dto, Map<String, String> rowInProcess) {
    rowInProcess.put(CommonConstant.USER_GROUP_COLUMN, dto.getUserGroupType());
    rowInProcess.put(CommonConstant.SERVICEABILITY_LEVEL_COLUMN, dto.getServiceabilityLevel());
    rowInProcess.put(CommonConstant.SERVICEABILITY_VALUE_COLUMN, dto.getServiceabilityValue());
    rowInProcess.put(CommonConstant.L1_COLUMN, dto.getL1());
    rowInProcess.put(CommonConstant.L2_COLUMN, dto.getL2());
    rowInProcess.put(CommonConstant.L3_COLUMN, dto.getL3());
    rowInProcess.put(CommonConstant.BRAND_ID_COLUMN, dto.getBrand());
    rowInProcess.put(CommonConstant.STYLE_ID_COLUMN, dto.getStyle());
    rowInProcess.put(CommonConstant.RETAILER_MARGIN_COLUMN, dto.getRetailerMargin());
    rowInProcess.put(CommonConstant.ADDITIONAL_SCHEME_COLUMN, dto.getAdditionalScheme());
    rowInProcess.put(CommonConstant.FINAL_DISTRIBUTOR_MARGIN_COLUMN, dto.getFinalDistributorMargin());
    rowInProcess.put(CommonConstant.START_DATE_COLUMN, dto.getStartDate());
    rowInProcess.put(CommonConstant.END_DATE_COLUMN, dto.getEndDate());
    rowInProcess.put(CommonConstant.VALUE_COLUMN, dto.getMarkUpDown());
  }

  private String createExcelFileAndUpload(List<Map<String, String>> totalRows) {
    List<String> columns = CommonConstant.FILE_DETAILS_AJIO;
    String cdn = "";
    try {
      ErrorExcelFileDTO errorExcelFileDTO = ErrorExcelFileDTO.builder()
          .columns(columns)
          .fileName("ErrorFile-" + UUID.randomUUID())
          .data(totalRows)
          .build();
      File productFileForPriceUpdate =
          createFile(errorExcelFileDTO);
      cdn = uploadFileToFynd(ajioFdkService, productFileForPriceUpdate, errorExcelFileDTO.getFileName(),
          com.jio.dms.pricing.platform.constant.CommonConstant.XLSX_MIME_TYPE);
    } catch (Exception e) {
      logger.atError()
          .log("Failed to export", e);
    }
    return cdn;
  }

  private File createFile(ErrorExcelFileDTO excelFileDTO) throws OperationFailedException {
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
      for (Map<String, String> data : excelFileDTO.getData()) {
        row = sheet.createRow(rowId++);
        for (int columnCount = 0; columnCount < columns.size(); columnCount++) {
          XSSFCell cell = row.createCell(columnCount);
          if (data.containsKey(columns.get(columnCount))) {
            cell.setCellValue(data.get(columns.get(columnCount)));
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

  protected String allOrCategory(String category) {
    if (CommonUtil.isNullOrBlank(category) || !CommonUtil.isCaseInSensitiveAll(category)) return category;

    return category.toLowerCase();
  }

  @Override
  public String getType() {
    return getBeanType();
  }

  public Set<String> getServiceabilityValue(RulesExcelDTO dto) {
    Set<String> serviceabilityValue = new HashSet<>();
    if (!CommonUtil.isNullOrBlank(dto.getServiceabilityValue())
        && dto.getServiceabilityValue().contains(","))
      serviceabilityValue = new HashSet<>(Arrays.asList(dto.getServiceabilityValue().split(",")));
    else serviceabilityValue.add(dto.getServiceabilityValue());
    if (!CollectionUtils.isEmpty(serviceabilityValue)) {
      serviceabilityValue =
          serviceabilityValue.stream().map(String::trim).collect(Collectors.toSet());
    }
    return serviceabilityValue;
  }

}
