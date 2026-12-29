package com.jio.dms.pricing.ajio.processor;

import com.fynd.dms.entity.Tenant;
import com.jio.dms.pricing.ajio.service.dto.RulesExcelDTO;
import com.jio.dms.pricing.platform.dispatcher.BaseDispatcher;
import com.jio.dms.pricing.platform.enums.FileProcessingStatus;
import com.jio.dms.pricing.platform.enums.FileUploadType;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.handler.external.onboarding.client.OnboardingClient;
import com.jio.dms.pricing.platform.model.PricingDTO;
import com.jio.dms.pricing.platform.model.SearchDTO;
import com.jio.dms.pricing.platform.repository.*;
import com.jio.dms.pricing.platform.repository.model.FileDataRequestLog;
import com.jio.dms.pricing.platform.repository.model.Products;
import com.jio.dms.pricing.platform.repository.model.PromotionRules;
import com.mongodb.BasicDBObject;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ContextConfiguration(classes = {RecomputePriceOnNewRulesProcessor.class})
@ExtendWith(SpringExtension.class)
class RecomputePriceOnNewRulesProcessorTest {
  @MockBean private AjioPriceCalculationProcessor ajioPriceCalculationProcessor;

  @MockBean private FileDataRequestLogRepository fileDataRequestLogRepository;

  @MockBean private CustomProductsRepository customProductsRepository;

  @MockBean private RecomputePriceOnNewRulesProcessor recomputePriceOnNewRulesProcessor;

  @MockBean private OnboardingClient onboardingClient;

  @MockBean private PrecomputedDataRepository precomputedDataRepository;

  @MockBean private ProductsRepository productsRepository;

  @MockBean private PromotionRulesRepository promotionRulesRepository;

  @MockBean private BaseDispatcher<SearchDTO, Boolean> baseDispatcher;

  @MockBean private BrandMappingRedisRepository brandMappingRepository;

  /**
   * Method under test: {@link RecomputePriceOnNewRulesProcessor#processRules(List,
   * FileDataRequestLog)}
   */
  @Test
  void testProcessRules() throws OperationFailedException {
    ArrayList<RulesExcelDTO> mappingExcelDTOS = new ArrayList<>();

    FileDataRequestLog fdrl = new FileDataRequestLog();
    fdrl.setActionType(FileUploadType.ALL);
    fdrl.setErrorFilePath("An error occurred");
    fdrl.setFileType("File Type");
    fdrl.setId("42");
    fdrl.setRequestedAt(System.currentTimeMillis());
    fdrl.setRequestedBy("Requested By");
    fdrl.setStatus(FileProcessingStatus.ALL);
    fdrl.setTenant("Tenant");
    fdrl.setUploadedFilePath("/directory/foo.txt");
    recomputePriceOnNewRulesProcessor.processRules(mappingExcelDTOS, fdrl);
    assertEquals(FileUploadType.ALL, fdrl.getActionType());
    assertEquals("/directory/foo.txt", fdrl.getUploadedFilePath());
    assertEquals("Tenant", fdrl.getTenant());
    assertEquals(FileProcessingStatus.ALL, fdrl.getStatus());
    assertEquals("Requested By", fdrl.getRequestedBy());
    //assertEquals("Wed Nov 29 18:29:15 IST 2023", fdrl.getRequestedAt().toString());
    assertEquals("42", fdrl.getId());
    assertEquals("File Type", fdrl.getFileType());
    assertEquals("An error occurred", fdrl.getErrorFilePath());
  }

  /**
   * Method under test: {@link RecomputePriceOnNewRulesProcessor#processRules(List,
   * FileDataRequestLog)}
   */
  @Test
  @Disabled
  void testProcessRules2() throws OperationFailedException {
    when(productsRepository.findAnyOfTheseStyles(new String[] {Mockito.<String>any()}))
        .thenReturn(new ArrayList<>());

    FileDataRequestLog fileDataRequestLog = new FileDataRequestLog();
    fileDataRequestLog.setActionType(FileUploadType.ALL);
    fileDataRequestLog.setErrorFilePath("An error occurred");
    fileDataRequestLog.setFileType("File Type");
    fileDataRequestLog.setId("42");
    fileDataRequestLog.setRequestedAt(System.currentTimeMillis());
    fileDataRequestLog.setRequestedBy("Requested By");
    fileDataRequestLog.setStatus(FileProcessingStatus.ALL);
    fileDataRequestLog.setTenant("Tenant");
    fileDataRequestLog.setUploadedFilePath("/directory/foo.txt");
    when(fileDataRequestLogRepository.save(Mockito.<FileDataRequestLog>any()))
        .thenReturn(fileDataRequestLog);

    RulesExcelDTO rulesExcelDTO = new RulesExcelDTO();
    rulesExcelDTO.setBrand("Brand");
    rulesExcelDTO.setCohort("Cohort");
    rulesExcelDTO.setEndDate(String.valueOf(System.currentTimeMillis()));
    rulesExcelDTO.setL1("L1");
    rulesExcelDTO.setL2("L2");
    rulesExcelDTO.setL3("L3");
    rulesExcelDTO.setMarkUpDown("Mark Up Down");
    rulesExcelDTO.setServiceabilityLevel("Serviceability Level");
    rulesExcelDTO.setServiceabilityValue("42");
    rulesExcelDTO.setStartDate(String.valueOf(System.currentTimeMillis()));
    rulesExcelDTO.setStyle("Style");
    rulesExcelDTO.setUserGroupType("User Group Type");

    ArrayList<RulesExcelDTO> mappingExcelDTOS = new ArrayList<>();
    mappingExcelDTOS.add(rulesExcelDTO);

    FileDataRequestLog fdrl = new FileDataRequestLog();
    fdrl.setActionType(FileUploadType.ALL);
    fdrl.setErrorFilePath("An error occurred");
    fdrl.setFileType("File Type");
    fdrl.setId("42");
    fdrl.setRequestedAt(System.currentTimeMillis());
    fdrl.setRequestedBy("Requested By");
    fdrl.setStatus(FileProcessingStatus.ALL);
    fdrl.setTenant("Tenant");
    fdrl.setUploadedFilePath("/directory/foo.txt");
    recomputePriceOnNewRulesProcessor.processRules(mappingExcelDTOS, fdrl);
    verify(productsRepository).findAnyOfTheseStyles(new String[] {Mockito.<String>any()});
    verify(fileDataRequestLogRepository).save(Mockito.<FileDataRequestLog>any());
    assertEquals(FileProcessingStatus.COMPLETED, fdrl.getStatus());
  }

  /**
   * Method under test: {@link RecomputePriceOnNewRulesProcessor#processRules(List,
   * FileDataRequestLog)}
   */
  @Test
  @Disabled
  void testProcessRules3() throws OperationFailedException {
    Tenant tenant = new Tenant();
    tenant.setAdminEmailId("42");
    tenant.setAdminMobile("Admin Mobile");
    tenant.setAdminName("Admin Name");
    tenant.setCreatedAt(new Date());
    tenant.setCreatedBy("Jan 1, 2020 8:00am GMT+0100");
    tenant.setDmsThemeMap(new BasicDBObject());
    tenant.setId("42");
    tenant.setMeta("Meta");
    tenant.setTenantName("Tenant Name");
    tenant.setUpdatedAt(new Date());
    tenant.setUpdatedBy("2020-03-01");
    Products buildResult =
        Products.builder()
            .brand("Brand")
            .department("Department")
            .hsnCode("Hsn Code")
            .id("42")
            .itemUID("1234")
            .jioCode("Jio Code")
            .l1("L1")
            .l2("L2")
            .l3("L3")
            .name("Name")
            .styleCodes(List.of("Style Code"))
            .tenant(tenant)
            .build();

    ArrayList<Products> productsList = new ArrayList<>();
    productsList.add(buildResult);
    when(productsRepository.findAnyOfTheseStyles(new String[] {Mockito.<String>any()}))
        .thenReturn(productsList);

    FileDataRequestLog fileDataRequestLog = new FileDataRequestLog();
    fileDataRequestLog.setActionType(FileUploadType.ALL);
    fileDataRequestLog.setErrorFilePath("An error occurred");
    fileDataRequestLog.setFileType("File Type");
    fileDataRequestLog.setId("42");
    fileDataRequestLog.setRequestedAt(System.currentTimeMillis());
    fileDataRequestLog.setRequestedBy("Requested By");
    fileDataRequestLog.setStatus(FileProcessingStatus.ALL);
    fileDataRequestLog.setTenant("Tenant");
    fileDataRequestLog.setUploadedFilePath("/directory/foo.txt");
    when(fileDataRequestLogRepository.save(Mockito.<FileDataRequestLog>any()))
        .thenReturn(fileDataRequestLog);
    doNothing().when(ajioPriceCalculationProcessor).process(Mockito.<PricingDTO>any());

    RulesExcelDTO rulesExcelDTO = new RulesExcelDTO();
    rulesExcelDTO.setBrand("Brand");
    rulesExcelDTO.setCohort("Cohort");
    rulesExcelDTO.setEndDate(String.valueOf(System.currentTimeMillis()));
    rulesExcelDTO.setL1("L1");
    rulesExcelDTO.setL2("L2");
    rulesExcelDTO.setL3("L3");
    rulesExcelDTO.setMarkUpDown("Mark Up Down");
    rulesExcelDTO.setServiceabilityLevel("Serviceability Level");
    rulesExcelDTO.setServiceabilityValue("42");
    rulesExcelDTO.setStartDate(String.valueOf(System.currentTimeMillis()));
    rulesExcelDTO.setStyle("Style");
    rulesExcelDTO.setUserGroupType("User Group Type");

    ArrayList<RulesExcelDTO> mappingExcelDTOS = new ArrayList<>();
    mappingExcelDTOS.add(rulesExcelDTO);

    FileDataRequestLog fdrl = new FileDataRequestLog();
    fdrl.setActionType(FileUploadType.ALL);
    fdrl.setErrorFilePath("An error occurred");
    fdrl.setFileType("File Type");
    fdrl.setId("42");
    fdrl.setRequestedAt(System.currentTimeMillis());
    fdrl.setRequestedBy("Requested By");
    fdrl.setStatus(FileProcessingStatus.ALL);
    fdrl.setTenant("Tenant");
    fdrl.setUploadedFilePath("/directory/foo.txt");
    recomputePriceOnNewRulesProcessor.processRules(mappingExcelDTOS, fdrl);
    verify(productsRepository).findAnyOfTheseStyles(new String[] {Mockito.<String>any()});
    verify(fileDataRequestLogRepository).save(Mockito.<FileDataRequestLog>any());
    verify(ajioPriceCalculationProcessor).process(Mockito.<PricingDTO>any());
    assertEquals(FileProcessingStatus.COMPLETED, fdrl.getStatus());
  }

  /**
   * Method under test: {@link RecomputePriceOnNewRulesProcessor#processRules(List,
   * FileDataRequestLog)}
   */
  @Test
  @Disabled
  void testProcessRules4() throws OperationFailedException {
    Tenant tenant = new Tenant();
    tenant.setAdminEmailId("42");
    tenant.setAdminMobile("Admin Mobile");
    tenant.setAdminName("Admin Name");
    tenant.setCreatedAt(new Date());
    tenant.setCreatedBy("Jan 1, 2020 8:00am GMT+0100");
    tenant.setDmsThemeMap(new BasicDBObject());
    tenant.setId("42");
    tenant.setMeta("Meta");
    tenant.setTenantName("Tenant Name");
    tenant.setUpdatedAt(new Date());
    tenant.setUpdatedBy("2020-03-01");
    Products buildResult =
        Products.builder()
            .brand("Brand")
            .department("Department")
            .hsnCode("Hsn Code")
            .id("42")
            .itemUID("1234")
            .jioCode("Jio Code")
            .l1("L1")
            .l2("L2")
            .l3("L3")
            .name("Name")
            .styleCodes(List.of("Style Code"))
            .tenant(tenant)
            .build();

    ArrayList<Products> productsList = new ArrayList<>();
    productsList.add(buildResult);
    when(productsRepository.findAnyOfTheseStyles(new String[] {Mockito.<String>any()}))
        .thenReturn(productsList);

    FileDataRequestLog fileDataRequestLog = new FileDataRequestLog();
    fileDataRequestLog.setActionType(FileUploadType.ALL);
    fileDataRequestLog.setErrorFilePath("An error occurred");
    fileDataRequestLog.setFileType("File Type");
    fileDataRequestLog.setId("42");
    fileDataRequestLog.setRequestedAt(System.currentTimeMillis());
    fileDataRequestLog.setRequestedBy("Requested By");
    fileDataRequestLog.setStatus(FileProcessingStatus.ALL);
    fileDataRequestLog.setTenant("Tenant");
    fileDataRequestLog.setUploadedFilePath("/directory/foo.txt");
    when(fileDataRequestLogRepository.save(Mockito.<FileDataRequestLog>any()))
        .thenReturn(fileDataRequestLog);
    doNothing().when(ajioPriceCalculationProcessor).process(Mockito.<PricingDTO>any());

    RulesExcelDTO rulesExcelDTO = new RulesExcelDTO();
    rulesExcelDTO.setBrand("Brand");
    rulesExcelDTO.setCohort("Cohort");
    rulesExcelDTO.setEndDate(String.valueOf(System.currentTimeMillis()));
    rulesExcelDTO.setL1("L1");
    rulesExcelDTO.setL2("L2");
    rulesExcelDTO.setL3("L3");
    rulesExcelDTO.setMarkUpDown("Mark Up Down");
    rulesExcelDTO.setServiceabilityLevel("Serviceability Level");
    rulesExcelDTO.setServiceabilityValue("42");
    rulesExcelDTO.setStartDate(String.valueOf(System.currentTimeMillis()));
    rulesExcelDTO.setStyle("Style");
    rulesExcelDTO.setUserGroupType("User Group Type");

    RulesExcelDTO rulesExcelDTO2 = new RulesExcelDTO();
    rulesExcelDTO2.setBrand("42");
    rulesExcelDTO2.setCohort("42");
    rulesExcelDTO2.setEndDate(String.valueOf(System.currentTimeMillis()));
    rulesExcelDTO2.setL1("42");
    rulesExcelDTO2.setL2("42");
    rulesExcelDTO2.setL3("42");
    rulesExcelDTO2.setMarkUpDown("42");
    rulesExcelDTO2.setServiceabilityLevel("42");
    rulesExcelDTO2.setServiceabilityValue("Serviceability Value");
    rulesExcelDTO2.setStartDate(String.valueOf(System.currentTimeMillis()));
    rulesExcelDTO2.setStyle("42");
    rulesExcelDTO2.setUserGroupType("42");

    ArrayList<RulesExcelDTO> mappingExcelDTOS = new ArrayList<>();
    mappingExcelDTOS.add(rulesExcelDTO2);
    mappingExcelDTOS.add(rulesExcelDTO);

    FileDataRequestLog fdrl = new FileDataRequestLog();
    fdrl.setActionType(FileUploadType.ALL);
    fdrl.setErrorFilePath("An error occurred");
    fdrl.setFileType("File Type");
    fdrl.setId("42");
    fdrl.setRequestedAt(System.currentTimeMillis());
    fdrl.setRequestedBy("Requested By");
    fdrl.setStatus(FileProcessingStatus.ALL);
    fdrl.setTenant("Tenant");
    fdrl.setUploadedFilePath("/directory/foo.txt");
    recomputePriceOnNewRulesProcessor.processRules(mappingExcelDTOS, fdrl);
    verify(productsRepository, atLeast(1))
        .findAnyOfTheseStyles(new String[] {Mockito.<String>any()});
    verify(fileDataRequestLogRepository, atLeast(1)).save(Mockito.<FileDataRequestLog>any());
    verify(ajioPriceCalculationProcessor, atLeast(1)).process(Mockito.<PricingDTO>any());
    assertEquals(FileProcessingStatus.COMPLETED, fdrl.getStatus());
  }

  /** Method under test: {@link RecomputePriceOnNewRulesProcessor reComputePriceForRulesCron(List)} */
  @Test
  @Disabled
  void testReProcessRules() throws OperationFailedException {
    when(productsRepository.findAnyOfTheseStyles(new String[] {Mockito.<String>any()}))
        .thenReturn(new ArrayList<>());

    Tenant tenant = new Tenant();
    tenant.setAdminEmailId("42");
    tenant.setAdminMobile("Admin Mobile");
    tenant.setAdminName("Admin Name");
    tenant.setCreatedAt(new Date());
    tenant.setCreatedBy("Jan 1, 2020 8:00am GMT+0100");
    tenant.setDmsThemeMap(new BasicDBObject());
    tenant.setId("42");
    tenant.setMeta("Meta");
    tenant.setTenantName("Tenant Name");
    tenant.setUpdatedAt(new Date());
    tenant.setUpdatedBy("2020-03-01");
    PromotionRules.PromotionRulesBuilder serviceabilityLevelResult =
        PromotionRules.builder()
            .active(true)
            .brand("Brand")
            .endDate(1L)
            .id("42")
            .l1("L1")
            .l2("L2")
            .l3("L3")
            .merchantCohort("Merchant Cohort")
            .promotionType("Promotion Type")
            .serviceabilityLevel("Serviceability Level");
    PromotionRules.PromotionRulesBuilder tenantResult =
        serviceabilityLevelResult
            .serviceabilityValue(new HashSet<>())
            .startDate(1L)
            .style("Style")
            .tenant(tenant);
    PromotionRules buildResult =
        tenantResult
            .updatedTime(System.currentTimeMillis())
            .userGroup("User Group")
            .value(10.0d)
            .build();

    Set<PromotionRules> rules = new HashSet<>();
    rules.add(buildResult);
    recomputePriceOnNewRulesProcessor.reComputePriceForRulesCron(rules);
    verify(productsRepository).findAnyOfTheseStyles(new String[] {Mockito.<String>any()});
  }

  /** Method under test: {@link RecomputePriceOnNewRulesProcessor reComputePriceForRulesCron(List)} */
  @Test
  @Disabled
  void testReProcessRules2() throws OperationFailedException {
    Tenant tenant = new Tenant();
    tenant.setAdminEmailId("42");
    tenant.setAdminMobile("Admin Mobile");
    tenant.setAdminName("Admin Name");
    tenant.setCreatedAt(new Date());
    tenant.setCreatedBy("Jan 1, 2020 8:00am GMT+0100");
    tenant.setDmsThemeMap(new BasicDBObject());
    tenant.setId("42");
    tenant.setMeta("Meta");
    tenant.setTenantName("Tenant Name");
    tenant.setUpdatedAt(new Date());
    tenant.setUpdatedBy("2020-03-01");
    Products buildResult =
        Products.builder()
            .brand("Brand")
            .department("Department")
            .hsnCode("Hsn Code")
            .id("42")
            .itemUID("1234")
            .jioCode("Jio Code")
            .l1("L1")
            .l2("L2")
            .l3("L3")
            .name("Name")
            .styleCodes(List.of("Style Code"))
            .tenant(tenant)
            .build();

    ArrayList<Products> productsList = new ArrayList<>();
    productsList.add(buildResult);
    when(productsRepository.findAnyOfTheseStyles(new String[] {Mockito.<String>any()}))
        .thenReturn(productsList);
    doNothing().when(ajioPriceCalculationProcessor).process(Mockito.<PricingDTO>any());

    Tenant tenant2 = new Tenant();
    tenant2.setAdminEmailId("42");
    tenant2.setAdminMobile("Admin Mobile");
    tenant2.setAdminName("Admin Name");
    tenant2.setCreatedAt(new Date());
    tenant2.setCreatedBy("Jan 1, 2020 8:00am GMT+0100");
    tenant2.setDmsThemeMap(new BasicDBObject());
    tenant2.setId("42");
    tenant2.setMeta("Meta");
    tenant2.setTenantName("Tenant Name");
    tenant2.setUpdatedAt(new Date());
    tenant2.setUpdatedBy("2020-03-01");
    PromotionRules.PromotionRulesBuilder serviceabilityLevelResult =
        PromotionRules.builder()
            .active(true)
            .brand("Brand")
            .endDate(1L)
            .id("42")
            .l1("L1")
            .l2("L2")
            .l3("L3")
            .merchantCohort("Merchant Cohort")
            .promotionType("Promotion Type")
            .serviceabilityLevel("Serviceability Level");
    PromotionRules.PromotionRulesBuilder tenantResult =
        serviceabilityLevelResult
            .serviceabilityValue(new HashSet<>())
            .startDate(1L)
            .style("Style")
            .tenant(tenant2);
    PromotionRules buildResult2 =
        tenantResult
            .updatedTime(System.currentTimeMillis())
            .userGroup("User Group")
            .value(10.0d)
            .build();

    Set<PromotionRules> rules = new HashSet<>();
    rules.add(buildResult2);
    recomputePriceOnNewRulesProcessor.reComputePriceForRulesCron(rules);
    verify(productsRepository).findAnyOfTheseStyles(new String[] {Mockito.<String>any()});
    verify(ajioPriceCalculationProcessor).process(Mockito.<PricingDTO>any());
  }

  /** Method under test: {@link RecomputePriceOnNewRulesProcessor reComputePriceForRulesCron(List)} */
  @Test
  @Disabled
  void testReProcessRules3() throws OperationFailedException {
    Tenant tenant = new Tenant();
    tenant.setAdminEmailId("42");
    tenant.setAdminMobile("Admin Mobile");
    tenant.setAdminName("Admin Name");
    tenant.setCreatedAt(new Date());
    tenant.setCreatedBy("Jan 1, 2020 8:00am GMT+0100");
    tenant.setDmsThemeMap(new BasicDBObject());
    tenant.setId("42");
    tenant.setMeta("Meta");
    tenant.setTenantName("Tenant Name");
    tenant.setUpdatedAt(new Date());
    tenant.setUpdatedBy("2020-03-01");
    Products buildResult =
        Products.builder()
            .brand("Brand")
            .department("Department")
            .hsnCode("Hsn Code")
            .id("42")
            .itemUID("1234")
            .jioCode("Jio Code")
            .l1("L1")
            .l2("L2")
            .l3("L3")
            .name("Name")
            .styleCodes(List.of("Style Code"))
            .tenant(tenant)
            .build();

    ArrayList<Products> productsList = new ArrayList<>();
    productsList.add(buildResult);
    when(productsRepository.findAnyOfTheseStyles(new String[] {Mockito.<String>any()}))
        .thenReturn(productsList);
    doNothing().when(ajioPriceCalculationProcessor).process(Mockito.<PricingDTO>any());

    Tenant tenant2 = new Tenant();
    tenant2.setAdminEmailId("42");
    tenant2.setAdminMobile("Admin Mobile");
    tenant2.setAdminName("Admin Name");
    tenant2.setCreatedAt(new Date());
    tenant2.setCreatedBy("Jan 1, 2020 8:00am GMT+0100");
    tenant2.setDmsThemeMap(new BasicDBObject());
    tenant2.setId("42");
    tenant2.setMeta("Meta");
    tenant2.setTenantName("Tenant Name");
    tenant2.setUpdatedAt(new Date());
    tenant2.setUpdatedBy("2020-03-01");
    PromotionRules.PromotionRulesBuilder serviceabilityLevelResult =
        PromotionRules.builder()
            .active(true)
            .brand("Brand")
            .endDate(1L)
            .id("42")
            .l1("L1")
            .l2("L2")
            .l3("L3")
            .merchantCohort("Merchant Cohort")
            .promotionType("Promotion Type")
            .serviceabilityLevel("Serviceability Level");
    PromotionRules.PromotionRulesBuilder tenantResult =
        serviceabilityLevelResult
            .serviceabilityValue(new HashSet<>())
            .startDate(1L)
            .style("Style")
            .tenant(tenant2);
    PromotionRules buildResult2 =
        tenantResult
            .updatedTime(System.currentTimeMillis())
            .userGroup("User Group")
            .value(10.0d)
            .build();

    Tenant tenant3 = new Tenant();
    tenant3.setAdminEmailId("42");
    tenant3.setAdminMobile("Admin Mobile");
    tenant3.setAdminName("Admin Name");
    tenant3.setCreatedAt(new Date());
    tenant3.setCreatedBy("Jan 1, 2020 8:00am GMT+0100");
    tenant3.setDmsThemeMap(new BasicDBObject());
    tenant3.setId("42");
    tenant3.setMeta("Meta");
    tenant3.setTenantName("Tenant Name");
    tenant3.setUpdatedAt(new Date());
    tenant3.setUpdatedBy("2020-03-01");
    PromotionRules.PromotionRulesBuilder serviceabilityLevelResult2 =
        PromotionRules.builder()
            .active(true)
            .brand("Brand")
            .endDate(1L)
            .id("42")
            .l1("L1")
            .l2("L2")
            .l3("L3")
            .merchantCohort("Merchant Cohort")
            .promotionType("Promotion Type")
            .serviceabilityLevel("Serviceability Level");
    PromotionRules.PromotionRulesBuilder tenantResult2 =
        serviceabilityLevelResult2
            .serviceabilityValue(new HashSet<>())
            .startDate(1L)
            .style("Style")
            .tenant(tenant3);
    PromotionRules buildResult3 =
        tenantResult2
            .updatedTime(System.currentTimeMillis())
            .userGroup("User Group")
            .value(10.0d)
            .build();

    Set<PromotionRules> rules = new HashSet<>();
    rules.add(buildResult3);
    rules.add(buildResult2);
    recomputePriceOnNewRulesProcessor.reComputePriceForRulesCron(rules);
    verify(productsRepository, atLeast(1))
        .findAnyOfTheseStyles(new String[] {Mockito.<String>any()});
    verify(ajioPriceCalculationProcessor, atLeast(1)).process(Mockito.<PricingDTO>any());
  }

  /** Method under test: {@link RecomputePriceOnNewRulesProcessor reComputePriceForRulesCron(List)} */
  @Test
  @Disabled
  void testReProcessRules4() throws OperationFailedException {
    when(productsRepository.findByBrand(Mockito.<String>any())).thenReturn(new ArrayList<>());

    Tenant tenant = new Tenant();
    tenant.setAdminEmailId("42");
    tenant.setAdminMobile("Admin Mobile");
    tenant.setAdminName("Admin Name");
    tenant.setCreatedAt(new Date());
    tenant.setCreatedBy("Jan 1, 2020 8:00am GMT+0100");
    tenant.setDmsThemeMap(new BasicDBObject());
    tenant.setId("42");
    tenant.setMeta("Meta");
    tenant.setTenantName("Tenant Name");
    tenant.setUpdatedAt(new Date());
    tenant.setUpdatedBy("2020-03-01");
    PromotionRules.PromotionRulesBuilder serviceabilityLevelResult =
        PromotionRules.builder()
            .active(true)
            .brand("Brand")
            .endDate(1L)
            .id("42")
            .l1("L1")
            .l2("L2")
            .l3("L3")
            .merchantCohort("Merchant Cohort")
            .promotionType("Promotion Type")
            .serviceabilityLevel("Serviceability Level");
    PromotionRules.PromotionRulesBuilder tenantResult =
        serviceabilityLevelResult
            .serviceabilityValue(new HashSet<>())
            .startDate(1L)
            .style("")
            .tenant(tenant);
    PromotionRules buildResult =
        tenantResult
            .updatedTime(System.currentTimeMillis())
            .userGroup("User Group")
            .value(10.0d)
            .build();

    Set<PromotionRules> rules = new HashSet<>();
    rules.add(buildResult);
    recomputePriceOnNewRulesProcessor.reComputePriceForRulesCron(rules);
    verify(productsRepository).findByBrand(Mockito.<String>any());
  }
}
