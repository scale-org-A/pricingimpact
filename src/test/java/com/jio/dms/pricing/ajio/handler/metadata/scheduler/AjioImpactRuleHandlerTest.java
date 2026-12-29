package com.jio.dms.pricing.ajio.handler.metadata.scheduler;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jio.dms.pricing.ajio.service.dto.RulesExcelDTO;
import com.jio.dms.pricing.ajio.service.importer.AjioImpactRuleImportHandler;
import com.jio.dms.pricing.platform.repository.ImpactPromotionRulesRepository;
import com.jio.dms.pricing.platform.service.FileIdGeneratorService;
import com.jio.dms.pricing.platform.util.CommonUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AjioImpactRuleHandlerTest {

    @InjectMocks
    private AjioImpactRuleImportHandler ajioImpactRuleImportHandler;
    @Mock
    private ImpactPromotionRulesRepository impactPromotionRulesRepository;

    @Mock
    private FileIdGeneratorService fileIdGeneratorService;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private RulesExcelDTO dto;
    protected static final long TWO_YEARS = 63113904000L;

    @BeforeEach
    void setUp() throws JsonProcessingException {
        dto = getRulesExcessDTO();
    }

    private RulesExcelDTO getRulesExcessDTO() throws JsonProcessingException {
        String rulesExcessDTOString = "{\n" +
                                              "  \"userGroupType\": \"Retailer\",\n" +
                                              "  \"serviceabilityLevel\": \"National\",\n" +
                                              "  \"serviceabilityValue\": \"100\",\n" +
                                              "  \"l1\": \"Electronics\",\n" +
                                              "  \"l2\": \"Home Appliances\",\n" +
                                              "  \"l3\": \"Washing Machines\",\n" +
                                              "  \"brand\": \"Samsung\",\n" +
                                              "  \"style\": \"WM1234\",\n" +
                                              "  \"retailerMargin\": \"10.5\",\n" +
                                              "  \"additionalScheme\": \"2.0\",\n" +
                                              "  \"finalDistributorMargin\": \"15000\",\n" +
                                              "  \"markUpDown\": \"5\",\n" +
                                              "  \"startDate\": \"2024-09-01\",\n" +
                                              "  \"endDate\": \"2024-12-31\"\n" +
                                              "}\n";
        RulesExcelDTO rulesExcelDTO = objectMapper.readValue(rulesExcessDTOString, RulesExcelDTO.class);
        return rulesExcelDTO;

    }

    @Test
    public void testCreatePromotionRules() throws JsonProcessingException {
        Set<String> mockedServiceabilityValue = new HashSet<>();
        mockedServiceabilityValue.add("TestValue");
        long mockedEpochStart = 1625097600L; // Sample epoch start
        long mockedEpochEnd = 1627689600L;   // Sample epoch end
        String mockedFileId = "file123";
        String requestedBy = "TestUser";

        // Mock utility calls and dependent methods
        when(ajioImpactRuleImportHandler.getServiceabilityValue(dto)).thenReturn(mockedServiceabilityValue);
        when(CommonUtil.parseDateOrDefault(dto.getStartDate(), System.currentTimeMillis())).thenReturn(mockedEpochStart);
        when(CommonUtil.parseDateOrDefault(dto.getEndDate(), System.currentTimeMillis() + TWO_YEARS)).thenReturn(mockedEpochEnd);
        when(fileIdGeneratorService.generateUniqueFileId()).thenReturn(mockedFileId);

        // Execute the method
        ajioImpactRuleImportHandler.createPromotionRules(dto, requestedBy);

        // Verify the ImpactPromotionRules object is constructed and saved
        verify(impactPromotionRulesRepository, times(1)).save(any());

        // Additional verifications if required
        verify(fileIdGeneratorService, times(1)).generateUniqueFileId();
    }

    @Test
    void testGetServiceabilityValue_singleValue() {
        dto.setServiceabilityValue("value1");

        Set<String> result = ajioImpactRuleImportHandler.getServiceabilityValue(dto);

        Set<String> expected = new HashSet<>();
        expected.add("value1");

        Assertions.assertEquals(expected, result);
    }

    @Test
    void testGetServiceabilityValue_multipleValues() {
        dto.setServiceabilityValue("value1, value2 , value3");

        Set<String> result = ajioImpactRuleImportHandler.getServiceabilityValue(dto);

        Set<String> expected = new HashSet<>(Arrays.asList("value1", "value2", "value3"));

        Assertions.assertEquals(expected, result);
    }

    @Test
    void testGetServiceabilityValue_nullValue() {
        dto.setServiceabilityValue(null);

        Set<String> result = ajioImpactRuleImportHandler.getServiceabilityValue(dto);

        Set<String> expected = new HashSet<>();

        Assertions.assertEquals(expected, result);
    }

    @Test
    void testGetServiceabilityValue_emptyValue() {
        dto.setServiceabilityValue("");

        Set<String> result = ajioImpactRuleImportHandler.getServiceabilityValue(dto);

        Set<String> expected = new HashSet<>();

        Assertions.assertEquals(expected, result);
    }

    @Test
    void testGetEpochStart_validDate() throws Exception {
        dto.setStartDate("10/02/2023 10:15:30 AM");

        SimpleDateFormat df = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");
        Date expectedDate = df.parse(dto.getStartDate());
        long expectedEpochStart = expectedDate.toInstant().toEpochMilli();

        long result = CommonUtil.parseDateOrDefault(dto.getStartDate(), System.currentTimeMillis());

        Assertions.assertEquals(expectedEpochStart, result);
    }

    @Test
    void testGetEpochStart_nullDate() {
        dto.setStartDate(null);

        long currentTime = System.currentTimeMillis();
        when(System.currentTimeMillis()).thenReturn(currentTime);

        long result = CommonUtil.parseDateOrDefault(dto.getStartDate(), System.currentTimeMillis());

        Assertions.assertEquals(currentTime, result);
    }

    @Test
    void testGetEpochStart_emptyDate() {
        dto.setStartDate("");

        long currentTime = System.currentTimeMillis();
        when(System.currentTimeMillis()).thenReturn(currentTime);

        long result = CommonUtil.parseDateOrDefault(dto.getStartDate(), System.currentTimeMillis());

        Assertions.assertEquals(currentTime, result);
    }

    @Test
    void testGetEpochStart_invalidDate() {
        dto.setStartDate("invalid date format");

        long currentTime = System.currentTimeMillis();
        when(System.currentTimeMillis()).thenReturn(currentTime);

        long result =CommonUtil.parseDateOrDefault(dto.getStartDate(), System.currentTimeMillis());

        Assertions.assertEquals(currentTime, result);
    }

    @Test
    void testGetEpochEnd_validDate() throws Exception {
        dto.setEndDate("10/02/2023 10:15:30 AM");

        SimpleDateFormat df = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");
        Date expectedDate = df.parse(dto.getEndDate());
        long expectedEpochEnd = expectedDate.toInstant().toEpochMilli();

        long result = CommonUtil.parseDateOrDefault(dto.getEndDate(), System.currentTimeMillis() + TWO_YEARS);

        Assertions.assertEquals(expectedEpochEnd, result);
    }

    @Test
    void testGetEpochEnd_nullDate() {
        dto.setEndDate(null);

        long expectedEpochEnd = System.currentTimeMillis() + TWO_YEARS;

        long result = CommonUtil.parseDateOrDefault(dto.getEndDate(), System.currentTimeMillis() + TWO_YEARS);

        Assertions.assertEquals(expectedEpochEnd, result, 1000); // Allowing some buffer for time difference
    }

    @Test
    void testGetEpochEnd_emptyDate() {
        dto.setEndDate("");

        long expectedEpochEnd = System.currentTimeMillis() + TWO_YEARS;

        long result = CommonUtil.parseDateOrDefault(dto.getEndDate(), System.currentTimeMillis() + TWO_YEARS);

        Assertions.assertEquals(expectedEpochEnd, result, 1000); // Allowing some buffer for time difference
    }

    @Test
    void testGetEpochEnd_invalidDate() {
        dto.setEndDate("invalid date format");

        long expectedEpochEnd = System.currentTimeMillis() + TWO_YEARS;

        long result = CommonUtil.parseDateOrDefault(dto.getEndDate(), System.currentTimeMillis() + TWO_YEARS);

        Assertions.assertEquals(expectedEpochEnd, result, 1000); // Allowing some buffer for time difference
    }
}
