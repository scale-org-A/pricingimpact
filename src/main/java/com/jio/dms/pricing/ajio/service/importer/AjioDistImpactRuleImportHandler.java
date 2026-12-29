package com.jio.dms.pricing.ajio.service.importer;

import com.fynd.dms.constants.CommonConstants;
import com.jio.dms.pricing.ajio.constant.CommonConstant;
import com.jio.dms.pricing.ajio.model.ErrorExcelFileDTO;
import com.jio.dms.pricing.ajio.processor.RecomputePriceOnNewRulesProcessor;
import com.jio.dms.pricing.ajio.repository.PackVariantRepository;
import com.jio.dms.pricing.ajio.repository.model.PackVariant;
import com.jio.dms.pricing.ajio.service.dto.DistRulesExcelDTO;
import com.jio.dms.pricing.ajio.service.dto.ExcelDates;
import com.jio.dms.pricing.ajio.service.dto.ExcelErrors;
import com.jio.dms.pricing.platform.enums.*;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.importOrchestrator.BaseImportOrchestrator;
import com.jio.dms.pricing.platform.ingestor.ProcessPriceImpactProducer;
import com.jio.dms.pricing.platform.ingestor.dto.ProcessPriceDTO;
import com.jio.dms.pricing.platform.repository.*;
import com.jio.dms.pricing.platform.repository.model.*;
import com.jio.dms.pricing.platform.service.FileIdGeneratorService;
import com.jio.dms.pricing.platform.service.FyndFdkService;
import com.jio.dms.pricing.platform.service.ProductService;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class AjioDistImpactRuleImportHandler<T extends MultipartFile, E extends ExcelFileExtension>
        implements BaseImportOrchestrator<T, E> {
    private static final Logger logger = LoggerFactory.getLogger(AjioRuleImportHandler.class.getName());
    protected static final long TWO_YEARS = 63113904000L;
    @Autowired
    private final CustomBrandMappingRepository brandMappingRepository;
    @Autowired
    private ExcelToDtoConverterServiceImpl<DistRulesExcelDTO> excelToDtoConverterService;
    @Autowired
    private ImpactPromotionRulesRepository impactPromotionRulesRepository;
    @Autowired
    private RecomputePriceOnNewRulesProcessor processor;
    @Qualifier("FyndFDKAjioServiceImpl")
    @Autowired
    private FyndFdkService ajioFdkService;
    @Autowired
    private CustomProductsRepository customProductsRepository;
    @Autowired
    private ProductsRepository productsRepository;
    @Autowired
    private CustomCategoryMappingRepository categoryMappingRepository;
    @Autowired
    private FileDataRequestLogRepository fileDataRequestLogRepository;
    @Autowired
    private FileIdGeneratorService fileIdGeneratorService;
    private final ProductService productService;

    @Autowired
    private AuditInfoRepository auditInfoRepository;
    @Autowired
    private PackVariantRepository packVariantRepository;

    @Autowired
    private final ProcessPriceImpactProducer processPriceImpactProducer;

    @Override
    public void uploadFile(String requestedBy, MultipartFile file, ExcelFileExtension excelType)
            throws IllegalArgumentException, OperationFailedException, IOException {
        boolean isExcelImproper;
        ExcelErrors excelErrors = null;
        String errorMessage = "";
        AtomicBoolean isPorticoExcel = new AtomicBoolean(false);
        InputStream stream = file.getInputStream();
        checkInputFileType(stream, excelType);
        FileDataRequestLog fdrl = createLogObject(requestedBy);
        fdrl.setFileName(file.getOriginalFilename());
        List<DistRulesExcelDTO> mappingExcelDTOS = excelToDtoConverterService
                .convertToDto(stream, DistRulesExcelDTO.class, excelType)
                .stream()
                .distinct()
                .toList();
        uploadIncomingFileToCDN(fdrl, file);
        try {
            excelErrors = isExcelImproper(mappingExcelDTOS, isPorticoExcel, fdrl);
            isExcelImproper = excelErrors.isError();
            if (isExcelImproper)
                errorMessage = String.join(", ", excelErrors.getErrorMessage());
        } catch (Exception e) {
            logger.atError().log("Operation failed", e);
            isExcelImproper = true;
            errorMessage = "Operation Failed";
        }
        if (isExcelImproper) {
            String errorFileCdnUrl = createExcelFileAndUpload(excelErrors);
            fdrl.setErrorFilePath(errorFileCdnUrl);
            fdrl.setStatus(FileProcessingStatus.ERROR);
            fileDataRequestLogRepository.save(fdrl);
            AuditInfo auditInfo = new AuditInfo(Tenant.AJIO_DIST.toString(), fdrl.getShortCode(), null, null, null, AuditSheetStatus.ExcelValidationFailed, errorMessage, null);
            auditInfoRepository.save(auditInfo);
            throw new OperationFailedException(errorMessage);
        }
        saveRuleAndProcessPrice(mappingExcelDTOS, excelType, fdrl, requestedBy, isPorticoExcel);
    }

    private void checkInputFileType(InputStream stream, ExcelFileExtension excelType) {
        if (stream == null || excelType == null) {
            throw new IllegalArgumentException("Input data and excel type are mandatory fields");
        }
    }

    private void saveRuleAndProcessPrice(List<DistRulesExcelDTO> mappingExcelDTOS, ExcelFileExtension ignoredExcelType, FileDataRequestLog fdrl, String requestedBy, AtomicBoolean isPorticoExcel) {
        for (DistRulesExcelDTO dto : mappingExcelDTOS) {
            Set<String> states = new HashSet<>();
            if (!CommonUtil.isNullOrBlank(dto.getServiceabilityValue()) && dto.getServiceabilityValue().contains(","))
                states = new HashSet<>(Arrays.asList(dto.getServiceabilityValue().split(",")));
            else states.add(dto.getServiceabilityValue());
            saveRuleAndTriggerPriceProcessForAffectedJioCodes(dto, states, requestedBy, fdrl.getShortCode(), isPorticoExcel);
        }
        fdrl.setStatus(FileProcessingStatus.IMPACT_PROCESSING);
        Set<String> affectedJioCodeSet = getExpectedAffectedJioCodes(fdrl);
        fdrl.setAffectedJioCodeCount(affectedJioCodeSet.size());
        fileDataRequestLogRepository.save(fdrl);
    }

    public Set<String> getExpectedAffectedJioCodes(FileDataRequestLog fdrl) {
        Set<String> affectedJioCodeSet;
        if (fdrl.isPortico() == Boolean.FALSE) {
            affectedJioCodeSet = getAffectedJioCodes(fdrl);
        } else {
            affectedJioCodeSet = getAffectedJioCodesForPortico(fdrl);
        }
        return affectedJioCodeSet;
    }

    private Set<String> getAffectedJioCodes(FileDataRequestLog fdrl) {
        Set<String> totalAffectedJioCodes = new HashSet<>();
        List<ImpactPromotionRules> rulesInTheSheet = impactPromotionRulesRepository.findBySheetId(fdrl.getShortCode());
        for (ImpactPromotionRules rule : rulesInTheSheet) {
            String brandName = null;
            if (!CommonUtil.isNullOrBlank(rule.getBrand())) {
                Optional<BrandMapping> brand = brandMappingRepository.findByBrandUID(rule.getBrand());
                if (brand.isPresent())
                    brandName = brand.get().getBrandName();
            }
            Set<Products> affectedJioCodesByRule = customProductsRepository.getJioCodesByStyleCodeBrandL1L2L3(
                    rule.getL1(), rule.getL2(), rule.getL3(), brandName, rule.getStyle());
            Set<String> products = affectedJioCodesByRule.stream().filter(product -> CommonConstants.AJIO_DIST.equalsIgnoreCase(product.getTenant().getTenantName())).map(Products::getJioCode).collect(Collectors.toSet());
            for (String jioCode : products) {
                if (productService.isRRLEntity(jioCode) || productService.isVirtual(jioCode)) {
                    totalAffectedJioCodes.add(jioCode);
                }
            }
        }
        return totalAffectedJioCodes;
    }

    private Set<String> getAffectedJioCodesForPortico(FileDataRequestLog fdrl) {
        Set<String> totalAffectedJioCodes = new HashSet<>();
        List<ImpactPromotionRules> rulesInTheSheet = impactPromotionRulesRepository.findBySheetId(fdrl.getShortCode());
        for (ImpactPromotionRules rule : rulesInTheSheet) {
            List<PackVariant> packVariants = packVariantRepository.findByVariantJioCode(rule.getArticleId());
            List<String> jioCodes = packVariants.stream().map(PackVariant::getPackJioCode).filter(productService::isVirtualByPackJioCode).collect(Collectors.toList());
            totalAffectedJioCodes.addAll(jioCodes);
            if (!jioCodes.isEmpty()) {
                totalAffectedJioCodes.add(rule.getArticleId());
            }
        }
        return totalAffectedJioCodes;
    }

    private FileDataRequestLog createLogObject(String requestedBy) {
        return FileDataRequestLog.builder()
                .requestedBy(requestedBy)
                .requestedAt(System.currentTimeMillis())
                .tenant(Tenant.AJIO_DIST.name())
                .actionType(FileUploadType.DISTRIBUTOR_RULES_IMPACT_UPLOAD)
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

    private void saveRuleAndTriggerPriceProcessForAffectedJioCodes(DistRulesExcelDTO dto, Set<String> serviceabilityValue, String requestedBy, String sheet_id, AtomicBoolean isPorticoExcel) {
        try {
            if (!CollectionUtils.isEmpty(serviceabilityValue)) {
                serviceabilityValue =
                        serviceabilityValue.stream().map(String::trim).collect(Collectors.toSet());
            }
            long epochStart = CommonUtil.parseDateOrDefault(dto.getStartDate(), System.currentTimeMillis());
            long epochEnd = CommonUtil.parseDateOrDefault(dto.getEndDate(), System.currentTimeMillis() + TWO_YEARS);

            ImpactPromotionRules incomingRule = ImpactPromotionRules.builder()
                    .l2(allOrCategory(dto.getL2()))
                    .l1(allOrCategory(dto.getL1()))
                    .l3(allOrCategory(dto.getL3()))
                    .style(dto.getStyle())
                    .brand(dto.getBrand())
                    .articleId(dto.getArticleId())
                    .userGroup(CommonUtil.convertToSnakeCase(dto.getMerchantType().toUpperCase()))
                    .serviceabilityLevel(dto.getServiceabilityLevel())
                    .serviceabilityValue(serviceabilityValue)
                    .startDate(epochStart)
                    .endDate(epochEnd)
                    .updatedTime(System.currentTimeMillis())
                    .active(false)
                    .ruleCreatedBy(requestedBy)
                    .retailerMargin(CommonUtil.isNullOrBlank(dto.getRetailerMargin()) ? 0.0 :
                            Double.parseDouble(
                                    dto.getRetailerMargin().charAt(dto.getRetailerMargin().length() - 1) == '%'
                                            ? dto.getRetailerMargin().substring(0, dto.getRetailerMargin().length() - 1)
                                            : dto.getRetailerMargin())
                    )
                    .additionalScheme(CommonUtil.isNullOrBlank(dto.getAdditionalScheme()) ? 0.0 :
                            Double.parseDouble(
                                    dto.getAdditionalScheme().charAt(dto.getAdditionalScheme().length() - 1) == '%'
                                            ? dto.getAdditionalScheme().substring(0, dto.getAdditionalScheme().length() - 1)
                                            : dto.getAdditionalScheme())
                    )
                    .finalDistributorMargin(CommonUtil.isNullOrBlank(dto.getDistributorMargin()) ? 0.0 :
                            Double.parseDouble(
                                    dto.getDistributorMargin().charAt(dto.getDistributorMargin().length() - 1) == '%'
                                            ? dto.getDistributorMargin().substring(0, dto.getDistributorMargin().length() - 1)
                                            : dto.getDistributorMargin()
                            )
                    )
                    .absolutePrice(dto.getAbsolutePrice() == null ? 0.0 : Double.parseDouble(dto.getAbsolutePrice()))
                    .promotionType("MarkupMarkDownRulesPercentage")
                    .tenant(Tenant.AJIO_DIST)
                    .sheetId(sheet_id)
                    .build();
            impactPromotionRulesRepository.save(incomingRule);

            triggerPriceProcessForAffectedJioCodes(incomingRule, isPorticoExcel);
        }catch (Exception e){
            logger.atError().log("ERROR: saveRuleAndTriggerPriceProcessForAffectedJioCodes : ", e);
            AuditInfo auditInfo = new AuditInfo(Tenant.AJIO_DIST.toString(), sheet_id, null, null, null, AuditSheetStatus.RuleProcessingFailed,e.getMessage(), dto);
            auditInfoRepository.save(auditInfo);
        }
    }

    private void triggerPriceProcessForAffectedJioCodes(ImpactPromotionRules rule, AtomicBoolean isPorticoExcel) {
        if (isPorticoExcel.get() == Boolean.FALSE) {
            String brandName = null;
            if (!CommonUtil.isNullOrBlank(rule.getBrand())) {
                Optional<BrandMapping> brand = brandMappingRepository.findByBrandUID(rule.getBrand());
                if (brand.isPresent())
                    brandName = brand.get().getBrandName();
            }
            final int pageLimit = 1000;
            int pageNumber = 0;
            Pageable pageable = PageRequest.of(pageNumber, pageLimit);
            Page<Products> page = getProductsByStyleCodeBrandL1L2L3Pageable(rule.getStyle(), brandName
                    , rule.getL1(), rule.getL2(), rule.getL3(), pageable);
            while (page.hasNext()) {
                List<String> jioCodes = page.getContent().stream().filter(product -> CommonConstants.AJIO_DIST.equalsIgnoreCase(product.getTenant().getTenantName())).map(Products::getJioCode).collect(Collectors.toList());
                batchPushAffectedJioCodesToPriceKafka(jioCodes, rule, false);
                pageable = PageRequest.of(++pageNumber, pageLimit);
                page = getProductsByStyleCodeBrandL1L2L3Pageable(
                        rule.getStyle(),
                        brandName,
                        rule.getL1(),
                        rule.getL2(),
                        rule.getL3(),
                        pageable
                );
            }
            List<String> jioCodes = page.getContent().stream().filter(product -> CommonConstants.AJIO_DIST.equalsIgnoreCase(product.getTenant().getTenantName())).map(Products::getJioCode).collect(Collectors.toList());
            batchPushAffectedJioCodesToPriceKafka(jioCodes, rule, false);
        } else {
            List<PackVariant> packVariants = packVariantRepository.findByVariantJioCode(rule.getArticleId());
            List<String> jioCodes = packVariants.stream().map(PackVariant::getPackJioCode).filter(productService::isVirtualByPackJioCode).collect(Collectors.toList());
            if (!jioCodes.isEmpty()) {
                jioCodes.add(rule.getArticleId());
            }
            batchPushAffectedJioCodesToPriceKafka(jioCodes, rule, true);
        }
    }

    private Page<Products> getProductsByStyleCodeBrandL1L2L3Pageable(
            String styleCode, String brand, String l1, String l2, String l3, Pageable pageable) {
        return customProductsRepository.getProductsByStyleCodeBrandL1L2L3Pageable(
                l1, l2, l3, brand, styleCode, pageable
        );
    }

    private void batchPushAffectedJioCodesToPriceKafka(List<String> jioCodes, ImpactPromotionRules rule, Boolean isPorticoRule) {
        for (String jioCode : jioCodes) {
            String tenant = Tenant.AJIO_DIST.toString();
            try {
                processPriceImpactProducer.sendMessage(
                        ProcessPriceDTO.builder()
                                .jioCode(jioCode)
                                .tenant(tenant)
                                .sheetId(rule.getSheetId())
                                .ruleId(rule.getId())
                                .isPorticoRule(isPorticoRule)
                                .build(),
                        String.valueOf(System.currentTimeMillis())
                );
                JioCodeAuditInfo jioCodeAuditInfo = JioCodeAuditInfo.builder().state(AuditJioCodeState.PushedToKafka).build();
                AuditInfo auditInfo = new AuditInfo(Tenant.AJIO_DIST.toString(), rule.getSheetId(), rule.getId(), jioCode, jioCodeAuditInfo, null, null, null);
                auditInfoRepository.save(auditInfo);

            } catch (Exception e) {
                logger.atError()
                        .addKeyValue("jiocode", jioCode)
                        .log("Could not compute impact price for jioCode", e);
                JioCodeAuditInfo jioCodeAuditInfo = JioCodeAuditInfo.builder().state(AuditJioCodeState.UnableToPushtoKafka).build();
                AuditInfo auditInfo = new AuditInfo(Tenant.AJIO_DIST.toString(), rule.getSheetId(), rule.getId(), jioCode, jioCodeAuditInfo, null, null, null);
                auditInfoRepository.save(auditInfo);
            }
        }
    }

    private ExcelErrors isExcelImproper(List<DistRulesExcelDTO> mappingExcelDTOS, AtomicBoolean isPorticoExcel, FileDataRequestLog fdrl)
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
            rowInProcess.put(CommonConstant.ERROR_COLUMN, "Could not read the excel. Please check the name of the sheet. It should be 'Rules'");
            totalRows.add(rowInProcess);
        }
        boolean containsArticleId = mappingExcelDTOS.stream().anyMatch(dto -> CommonUtil.isPresent(dto.getArticleId()));
        if (containsArticleId) {
            isPorticoExcel.set(true);
            fdrl.setPortico(true);
        }

        for (DistRulesExcelDTO dto : mappingExcelDTOS) {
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

            if (!CommonUtil.isNullOrBlank(dto.getMerchantType())) {
                if (!validateMerchantType(dto.getMerchantType())) {
                    errorList.add("Invalid merchant type in row " + row);
                    errorMsg = errorMsg + "\n Invalid merchant type in row " + row;
                }
            }


            if (CommonUtil.isPresent(dto.getAbsolutePrice())) {
                if (CommonUtil.isPresent(dto.getDistributorMargin()) || CommonUtil.isPresent(dto.getRetailerMargin()) || CommonUtil.isPresent(dto.getAdditionalScheme())) {
                    errorList.add("Margins should not be applicable when an absolute price is defined");
                    errorMsg = errorMsg + "\n Margins should not be applicable when an absolute price is defined";
                }
                /*if (CommonUtil.isNullOrBlank(dto.getStyle())) {
                    errorList.add("Please provide the styleId for absolute price");
                    errorMsg = errorMsg + "\n Please provide the styleId for absolute price";
                }*/

                if (CommonUtil.isPresent(dto.getL1()) || CommonUtil.isPresent(dto.getL2()) || CommonUtil.isPresent(dto.getL3()) || CommonUtil.isPresent(dto.getBrand())) {
                    errorList.add("L1, L2, L3 and Brands are not applicable for absolute price");
                    errorMsg = errorMsg + "\n L1, L2, L3 and Brands are not applicable for absolute price";
                }
            }

            // TODO: Add valid cohort validation

            if (!CommonUtil.isNullOrBlank(dto.getEndDate())) {
                if (!validateEndDate(dto.getEndDate())) {
                    errorList.add("End Date is not proper in row " + row + " Use format: MM/dd/yyyy hh:mm:ss a");
                    errorMsg = errorMsg + "\n End Date is not proper in row " + row + " Use format: MM/dd/yyyy hh:mm:ss a";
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

            if (!containsArticleId && CommonUtil.isNullOrBlank(dto.getL1())
                    && CommonUtil.isNullOrBlank(dto.getL2())
                    && CommonUtil.isNullOrBlank(dto.getL3())
                    && CommonUtil.isNullOrBlank(dto.getBrand())
                    && CommonUtil.isNullOrBlank(dto.getStyle())) {
                errorList.add("Either of L1, L2, L3, Brand, Style is required " + row);
                errorMsg = errorMsg + "\n Either of L1, L2, L3, Brand, Style is required " + row;
            }

            List<String> valid = Arrays.asList("State", "Pincode", "National", "Region", "Merchant Cohort");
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

            if (CommonUtil.isPresent(dto.getRetailerMargin())) {
                Double retailerMargin = Double.parseDouble(CommonUtil.stripPercentageFromString(dto.getRetailerMargin()));
                if (retailerMargin > 100 || retailerMargin < -100) {
                    errorList.add("Incorrect Retailer Margin percentage in row " + row);
                    errorMsg = errorMsg + "\n Incorrect Retailer percentage in row " + row;
                }
            }


            if (CommonUtil.isPresent(dto.getAdditionalScheme())) {
                Double additionalScheme = Double.parseDouble(CommonUtil.stripPercentageFromString(dto.getAdditionalScheme()));
                if (additionalScheme > 100 || additionalScheme < -100) {
                    errorList.add("Incorrect additional scheme percentage in row " + row);
                    errorMsg = errorMsg + "\n Incorrect additional scheme percentage in row " + row;
                }
            }

            if (CommonUtil.isPresent(dto.getDistributorMargin())) {
                Double distributorMargin = Double.parseDouble(CommonUtil.stripPercentageFromString(dto.getDistributorMargin()));
                if (distributorMargin > 100 || distributorMargin < -100) {
                    errorList.add("Incorrect final distributor margin percentage in row " + row);
                    errorMsg = errorMsg + "\n Incorrect final distributor margin percentage in row " + row;
                }
            }

            if (CommonUtil.isPresent(dto.getL3())) {
                if (!validateL3(dto.getL3())) {
                    errorList.add("Incorrect L3 in row " + row);
                    errorMsg = errorMsg + "\n Incorrect L3 in row " + row;
                }
            }
            if (CommonUtil.isPresent(dto.getL2())) {
                if (!validateL2(dto.getL2())) {
                    errorList.add("Incorrect L2 in row " + row);
                    errorMsg = errorMsg + "\n Incorrect L2 in row " + row;
                }
            }
            if (CommonUtil.isPresent(dto.getL1())) {
                if (!validateL1(dto.getL1())) {
                    errorList.add("Incorrect L1 in row " + row);
                    errorMsg = errorMsg + "\n Incorrect L1 in row " + row;
                }
            }
            if (CommonUtil.isPresent(dto.getBrand())) {
                if (!validateBrand(dto.getBrand())) {
                    errorList.add("Incorrect Brand Id in row " + row);
                    errorMsg = errorMsg + "\n Incorrect Brand Id in row " + row;
                }
            }

            if (CommonConstant.DISTRIBUTOR.equalsIgnoreCase(dto.getMerchantType())) {
                if (CommonUtil.isPresent(dto.getStyle())) {
                    if (CommonUtil.isPresent(dto.getL1())
                            || CommonUtil.isPresent(dto.getL2())
                            || CommonUtil.isPresent(dto.getL3())
                            || CommonUtil.isPresent(dto.getBrand())
                    ) {
                        errorList.add("L1, L2, L3, brand cannot be present if style_id is present in row " + row);
                        errorMsg = errorMsg + "L1, L2, L3, brand cannot be present if style_id is present in row " + row;
                    }
                }
            }

            if (!CommonUtil.isNullOrBlank(dto.getStyle())) {
                if (!validateStyle(dto.getStyle())) {
                    errorList.add("Incorrect style Id in row " + row);
                    errorMsg = errorMsg + "\n Incorrect style Id in row " + row;
                }
            }

            if (containsArticleId) {
                if (CommonUtil.isNullOrBlank(dto.getArticleId())) {
                    errorList.add("All rows must contain Article ID if any row contains it. Missing in row " + row);
                    errorMsg = errorMsg + "\nAll rows must contain Article ID if any row contains it. Missing in row " + row;
                }
                else {
                    List<PackVariant> packVariants = packVariantRepository.findByVariantJioCode(dto.getArticleId());
                    if(packVariants.isEmpty()){
                        errorList.add("ArticleId " + dto.getArticleId() + " mentioned in row " + row + " isn't present in DB");
                        errorMsg = errorMsg + "\nArticleId " + dto.getArticleId() + " mentioned in row " + row + " isn't present in DB";
                    }
                }

                if (!CommonUtil.isNullOrBlank(dto.getArticleId()) && (CommonUtil.isPresent(dto.getL1()) || CommonUtil.isPresent(dto.getL2()) ||
                        CommonUtil.isPresent(dto.getL3()) || CommonUtil.isPresent(dto.getBrand()) ||
                        CommonUtil.isPresent(dto.getStyle()))) {
                    errorList.add("Rows containing Article ID should not have L1, L2, L3, Brand, or Style. Issue in row " + row);
                    errorMsg = errorMsg + "\nRows containing Article ID should not have L1, L2, L3, Brand, or Style. Issue in row " + row;
                }
            }

            String stringToHash1 = dto.getMerchantType() + dto.getServiceabilityLevel() + dto.getServiceabilityValue()
                    + dto.getL1() + dto.getL2() + dto.getL3() + dto.getBrand() + dto.getStyle() + dto.getArticleId()
                    + dto.getStartDate() + dto.getEndDate();
            String hashWithDate = CommonUtil.hashTheString(stringToHash1);
            if (hashesWithDates.contains(hashWithDate)) {
                errorList.add("Excel contains duplicate rows");
                errorMsg = errorMsg + "\n This row is duplicate";
            }
            hashesWithDates.add(hashWithDate);

            long epochStart = CommonUtil.parseDateOrDefault(dto.getStartDate(), System.currentTimeMillis());
            long epochEnd = CommonUtil.parseDateOrDefault(dto.getEndDate(), System.currentTimeMillis() + TWO_YEARS);
            String stringToHash2 = dto.getMerchantType() + dto.getServiceabilityLevel() + dto.getServiceabilityValue()
                    + dto.getL1() + dto.getL2() + dto.getL3() + dto.getBrand() + dto.getStyle() + dto.getArticleId();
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
        return CommonConstant.AJIO_DIST_MERCHANT_TYPES.contains(merchantType);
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

        Optional<CategoryMapping> categoryMappingOptional =
                categoryMappingRepository.findByL3CategorySlug(l3);
        return categoryMappingOptional.isPresent();
    }

    private boolean validateL2(String l2) {
        if (CommonUtil.isCaseInSensitiveAll(l2)) return true;

        Optional<CategoryMapping> categoryMappingOptional =
                categoryMappingRepository.findByL2CategorySlug(l2);
        return categoryMappingOptional.isPresent();
    }

    private boolean validateL1(String l1) {
        if (CommonUtil.isCaseInSensitiveAll(l1)) return true;

        Optional<CategoryMapping> categoryMappingOptional =
                categoryMappingRepository.findByL1CategorySlug(l1);
        return categoryMappingOptional.isPresent();
    }

    private void addDetailsToExcel(DistRulesExcelDTO dto, Map<String, String> rowInProcess) {
        rowInProcess.put(CommonConstant.USER_GROUP_COLUMN, dto.getMerchantType());
        rowInProcess.put(CommonConstant.SERVICEABILITY_LEVEL_COLUMN, dto.getServiceabilityLevel());
        rowInProcess.put(CommonConstant.SERVICEABILITY_VALUE_COLUMN, dto.getServiceabilityValue());
        rowInProcess.put(CommonConstant.L1_COLUMN, dto.getL1());
        rowInProcess.put(CommonConstant.L2_COLUMN, dto.getL2());
        rowInProcess.put(CommonConstant.L3_COLUMN, dto.getL3());
        rowInProcess.put(CommonConstant.BRAND_ID_COLUMN, dto.getBrand());
        rowInProcess.put(CommonConstant.STYLE_ID_COLUMN, dto.getStyle());
        rowInProcess.put(CommonConstant.ARTICLE_ID_COLUMN, dto.getArticleId());
        rowInProcess.put(CommonConstant.ABSOLUTE_PRICING_COLUMN, dto.getAbsolutePrice());
        rowInProcess.put(CommonConstant.RETAILER_MARGIN_COLUMN, dto.getRetailerMargin());
        rowInProcess.put(CommonConstant.ADDITIONAL_SCHEME_COLUMN, dto.getAdditionalScheme());
        rowInProcess.put(CommonConstant.DISTRIBUTOR_MARGIN_COLUMN, dto.getDistributorMargin());
        rowInProcess.put(CommonConstant.START_DATE_COLUMN, dto.getStartDate());
        rowInProcess.put(CommonConstant.END_DATE_COLUMN, dto.getEndDate());
    }

    private String createExcelFileAndUpload(ExcelErrors excelErrors) {
        List<String> columns = CommonConstant.FILE_DETAILS_AJIO_DIST;
        String cdn = "";
        List<Map<String, String>> totalRows;
        if(Objects.isNull(excelErrors)){
            totalRows = new ArrayList<>();
        }
        else{
            totalRows = excelErrors.getTotalRows();
        }
        try {
            ErrorExcelFileDTO errorExcelFileDTO = ErrorExcelFileDTO.builder()
                    .columns(columns)
                    .fileName("ErrorFile-" + UUID.randomUUID())
                    .data(totalRows)
                    .build();
            File productFileForPriceUpdate =
                    createFile(errorExcelFileDTO);
            cdn = uploadFileToFynd(ajioFdkService, productFileForPriceUpdate, errorExcelFileDTO.getFileName(), com.jio.dms.pricing.platform.constant.CommonConstant.XLSX_MIME_TYPE);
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

    private String allOrCategory(String category) {
        if (CommonUtil.isNullOrBlank(category) || !CommonUtil.isCaseInSensitiveAll(category)) return category;

        return category.toLowerCase();
    }

    @Override
    public String getType() {
        return "AjioDistImpactRuleImportHandler";
    }
}
