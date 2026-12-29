package com.jio.dms.pricing.ajio.processor;

import com.fynd.dms.entity.Tenant;
import com.jio.dms.pricing.platform.enums.ProductType;
import com.jio.dms.pricing.platform.model.RuleEntryDTO;
import com.jio.dms.pricing.platform.repository.model.ProductPrice;
import com.jio.dms.pricing.platform.repository.model.PromotionRules;
import com.mongodb.BasicDBObject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ContextConfiguration(classes = {RuleEntryProcessor.class})
@ExtendWith(SpringExtension.class)
class RuleEntryProcessorTest {
  @Autowired private RuleEntryProcessor ruleEntryProcessor;

  /** Method under test: {@link RuleEntryProcessor#process(RuleEntryDTO)} */
  @Test
  void testProcess() {
    Tenant tenant = new Tenant();
    tenant.setAdminEmailId("42");
    tenant.setAdminMobile("Admin Mobile");
    tenant.setAdminName("Admin Name");
    tenant.setCreatedAt(
        Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
    tenant.setCreatedBy("Jan 1, 2020 8:00am GMT+0100");
    tenant.setDmsThemeMap(new BasicDBObject());
    tenant.setId("42");
    tenant.setMeta("Meta");
    tenant.setTenantName("Tenant Name");
    tenant.setUpdatedAt(
        Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
    tenant.setUpdatedBy("2020-03-01");
    ProductPrice buildResult =
        ProductPrice.builder()
            .id("42")
            .jioCode("Jio Code")
            .productType(ProductType.PACK)
            .tenant(tenant)
            .wspListPrice(10.0d)
            .build();

    Tenant tenant2 = new Tenant();
    tenant2.setAdminEmailId("42");
    tenant2.setAdminMobile("Admin Mobile");
    tenant2.setAdminName("Admin Name");
    tenant2.setCreatedAt(
        Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
    tenant2.setCreatedBy("Jan 1, 2020 8:00am GMT+0100");
    tenant2.setDmsThemeMap(new BasicDBObject());
    tenant2.setId("42");
    tenant2.setMeta("Meta");
    tenant2.setTenantName("Tenant Name");
    tenant2.setUpdatedAt(
        Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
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
    RuleEntryDTO data = mock(RuleEntryDTO.class);
    when(data.getProductPrice()).thenReturn(buildResult);
    when(data.getRule()).thenReturn(buildResult2);
    when(data.getTaxValue()).thenReturn(10.0d);
    when(data.getCashDiscount()).thenReturn(10.0d);
    when(data.getJiocode()).thenReturn("Jiocode");
    when(data.getSellingPrices()).thenReturn(new HashMap<>());
    when(data.getHashKeys()).thenReturn(new HashSet<>());
    when(data.getStateCodes()).thenReturn(new HashSet<>());
    ruleEntryProcessor.process(data);
    verify(data).getProductPrice();
    verify(data).getRule();
    verify(data).getTaxValue();
    verify(data).getCashDiscount();
    verify(data).getJiocode();
    verify(data).getSellingPrices();
    verify(data).getHashKeys();
    verify(data).getStateCodes();
  }

  /**
   * Method under test: {@link RuleEntryProcessor#calculatePriceValuePercentageChange(Double,
   * Double)}
   */
  @Test
  void testCalculatePriceValuePercentageChange() {
    assertEquals(
        1.0d, ruleEntryProcessor.calculatePriceValuePercentageChange(10.0d, 10.0d).doubleValue());
    assertEquals(
        10.0d, ruleEntryProcessor.calculatePriceValuePercentageChange(100.0d, 10.0d).doubleValue());
    assertEquals(
        0.05d, ruleEntryProcessor.calculatePriceValuePercentageChange(0.5d, 10.0d).doubleValue());
    assertEquals(
        -0.05d, ruleEntryProcessor.calculatePriceValuePercentageChange(-0.5d, 10.0d).doubleValue());
  }
}
