package com.jio.dms.pricing.ajio.util;

import com.jio.dms.pricing.platform.enums.PriceStatus;
import com.jio.dms.pricing.platform.enums.ValueType;
import com.jio.dms.pricing.platform.repository.dto.SellingPriceDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

@ContextConfiguration(classes = {PriceUtil.class})
@ExtendWith(SpringExtension.class)
class PriceUtilTest {
  @Autowired private PriceUtil priceUtil;

  /**
   * Method under test: {@link PriceUtil# buildSellingPriceDTO(SellingPriceDTO, Set, Double, Set,
   * Double, Double)}
   */
  @Test
  void testBuildSellingPriceDTO() {
    SellingPriceDTO sellingPriceDTO = new SellingPriceDTO();
    HashSet<SellingPriceDTO> sellingPriceDTOS = new HashSet<>();
    priceUtil.buildSellingPriceDTO(
        sellingPriceDTO, sellingPriceDTOS, 10.0d, new HashSet<>(), 10.0d, 10.0d, null);
    assertNull(sellingPriceDTO.getAppliedRules());
    assertNull(sellingPriceDTO.getWsp());
    assertNull(sellingPriceDTO.getUserGroup());
    assertNull(sellingPriceDTO.getUpdatedTime());
    assertNull(sellingPriceDTO.getTradeDiscountType());
    assertNull(sellingPriceDTO.getTradeDiscount());
    assertNull(sellingPriceDTO.getTaxType());
    assertNull(sellingPriceDTO.getTax());
    assertNull(sellingPriceDTO.getStatus());
    assertNull(sellingPriceDTO.getState());
    assertNull(sellingPriceDTO.getSellingPrice());
    assertNull(sellingPriceDTO.getRevisedWsp());
    assertNull(sellingPriceDTO.getPincode());
    assertNull(sellingPriceDTO.getMerchantCohort());
    assertNull(sellingPriceDTO.getMarkUpMarkDownType());
    assertNull(sellingPriceDTO.getMarkUpMarkDown());
    assertNull(sellingPriceDTO.getJioCode());
    assertNull(sellingPriceDTO.getCashDiscountType());
    assertNull(sellingPriceDTO.getCashDiscount());
  }

  /**
   * Method under test: {@link PriceUtil# buildSellingPriceDTO(SellingPriceDTO, Set, Double, Set,
   * Double, Double)}
   */
  @Test
  void testBuildSellingPriceDTO2() {
    SellingPriceDTO sellingPriceDTO = new SellingPriceDTO();

    HashSet<SellingPriceDTO> sellingPriceDTOS = new HashSet<>();
    SellingPriceDTO.SellingPriceDTOBuilder builderResult = SellingPriceDTO.builder();
    SellingPriceDTO.SellingPriceDTOBuilder merchantCohortResult =
        builderResult
            .appliedRules(new HashSet<>())
            .cashDiscount(10.0d)
            .cashDiscountType(ValueType.PERCENTAGE)
            .jioCode("Jio Code")
            .markUpMarkDown(10.0d)
            .markUpMarkDownType(ValueType.PERCENTAGE)
            .merchantCohort("Merchant Cohort");
    SellingPriceDTO.SellingPriceDTOBuilder sellingPriceResult =
        merchantCohortResult.pincode(new HashSet<>()).revisedWsp(10.0d).sellingPrice(10.0d);
    SellingPriceDTO.SellingPriceDTOBuilder tradeDiscountTypeResult =
        sellingPriceResult
            .state(new HashSet<>())
            .status(PriceStatus.SUCCESS)
            .tax(10.0d)
            .taxType(ValueType.PERCENTAGE)
            .tradeDiscount(10.0d)
            .tradeDiscountType(ValueType.PERCENTAGE);
    sellingPriceDTOS.add(
        tradeDiscountTypeResult.updatedTime(System.currentTimeMillis()).userGroup("User Group").wsp(10.0d).build());
    priceUtil.buildSellingPriceDTO(
        sellingPriceDTO, sellingPriceDTOS, 10.0d, new HashSet<>(), 10.0d, 10.0d, null);
    assertNull(sellingPriceDTO.getAppliedRules());
    assertNull(sellingPriceDTO.getWsp());
    assertNull(sellingPriceDTO.getUserGroup());
    assertNull(sellingPriceDTO.getUpdatedTime());
    assertNull(sellingPriceDTO.getTradeDiscountType());
    assertNull(sellingPriceDTO.getTradeDiscount());
    assertNull(sellingPriceDTO.getTaxType());
    assertNull(sellingPriceDTO.getTax());
    assertNull(sellingPriceDTO.getStatus());
    assertNull(sellingPriceDTO.getState());
    assertNull(sellingPriceDTO.getSellingPrice());
    assertNull(sellingPriceDTO.getRevisedWsp());
    assertNull(sellingPriceDTO.getPincode());
    assertNull(sellingPriceDTO.getMerchantCohort());
    assertNull(sellingPriceDTO.getMarkUpMarkDownType());
    assertNull(sellingPriceDTO.getMarkUpMarkDown());
    assertNull(sellingPriceDTO.getJioCode());
    assertNull(sellingPriceDTO.getCashDiscountType());
    assertNull(sellingPriceDTO.getCashDiscount());
  }

  /**
   * Method under test: {@link PriceUtil# buildSellingPriceDTO(SellingPriceDTO, Set, Double, Set,
   * Double,Double)}
   */
  @Test
  void testBuildSellingPriceDTO3() {
    SellingPriceDTO sellingPriceDTO = new SellingPriceDTO();

    HashSet<SellingPriceDTO> sellingPriceDTOS = new HashSet<>();
    SellingPriceDTO.SellingPriceDTOBuilder builderResult = SellingPriceDTO.builder();
    SellingPriceDTO.SellingPriceDTOBuilder merchantCohortResult =
        builderResult
            .appliedRules(new HashSet<>())
            .cashDiscount(10.0d)
            .cashDiscountType(ValueType.PERCENTAGE)
            .jioCode("Jio Code")
            .markUpMarkDown(10.0d)
            .markUpMarkDownType(ValueType.PERCENTAGE)
            .merchantCohort("Merchant Cohort");
    SellingPriceDTO.SellingPriceDTOBuilder sellingPriceResult =
        merchantCohortResult.pincode(new HashSet<>()).revisedWsp(10.0d).sellingPrice(10.0d);
    SellingPriceDTO.SellingPriceDTOBuilder tradeDiscountTypeResult =
        sellingPriceResult
            .state(new HashSet<>())
            .status(PriceStatus.SUCCESS)
            .tax(10.0d)
            .taxType(ValueType.PERCENTAGE)
            .tradeDiscount(10.0d)
            .tradeDiscountType(ValueType.PERCENTAGE);
    sellingPriceDTOS.add(
        tradeDiscountTypeResult.updatedTime(System.currentTimeMillis()).userGroup("User Group").wsp(10.0d).build());
    SellingPriceDTO.SellingPriceDTOBuilder builderResult2 = SellingPriceDTO.builder();
    SellingPriceDTO.SellingPriceDTOBuilder merchantCohortResult2 =
        builderResult2
            .appliedRules(new HashSet<>())
            .cashDiscount(10.0d)
            .cashDiscountType(ValueType.PERCENTAGE)
            .jioCode("Jio Code")
            .markUpMarkDown(10.0d)
            .markUpMarkDownType(ValueType.PERCENTAGE)
            .merchantCohort("Merchant Cohort");
    SellingPriceDTO.SellingPriceDTOBuilder sellingPriceResult2 =
        merchantCohortResult2.pincode(new HashSet<>()).revisedWsp(10.0d).sellingPrice(10.0d);
    SellingPriceDTO.SellingPriceDTOBuilder tradeDiscountTypeResult2 =
        sellingPriceResult2
            .state(new HashSet<>())
            .status(PriceStatus.SUCCESS)
            .tax(10.0d)
            .taxType(ValueType.PERCENTAGE)
            .tradeDiscount(10.0d)
            .tradeDiscountType(ValueType.PERCENTAGE);
    sellingPriceDTOS.add(
        tradeDiscountTypeResult2
            .updatedTime(System.currentTimeMillis())
            .userGroup("User Group")
            .wsp(10.0d)
            .build());
    priceUtil.buildSellingPriceDTO(
        sellingPriceDTO, sellingPriceDTOS, 10.0d, new HashSet<>(), 10.0d, 10.0d, null);
    assertNull(sellingPriceDTO.getAppliedRules());
    assertNull(sellingPriceDTO.getWsp());
    assertNull(sellingPriceDTO.getUserGroup());
    assertNull(sellingPriceDTO.getUpdatedTime());
    assertNull(sellingPriceDTO.getTradeDiscountType());
    assertNull(sellingPriceDTO.getTradeDiscount());
    assertNull(sellingPriceDTO.getTaxType());
    assertNull(sellingPriceDTO.getTax());
    assertNull(sellingPriceDTO.getStatus());
    assertNull(sellingPriceDTO.getState());
    assertNull(sellingPriceDTO.getSellingPrice());
    assertNull(sellingPriceDTO.getRevisedWsp());
    assertNull(sellingPriceDTO.getPincode());
    assertNull(sellingPriceDTO.getMerchantCohort());
    assertNull(sellingPriceDTO.getMarkUpMarkDownType());
    assertNull(sellingPriceDTO.getMarkUpMarkDown());
    assertNull(sellingPriceDTO.getJioCode());
    assertNull(sellingPriceDTO.getCashDiscountType());
    assertNull(sellingPriceDTO.getCashDiscount());
  }

  /**
   * Method under test: {@link PriceUtil# buildSellingPriceDTO(SellingPriceDTO, Set, Double, Set,
   * Double,Double)}
   */
  @Test
  void testBuildSellingPriceDTO4() {
    SellingPriceDTO sellingPriceDTO = SellingPriceDTO.builder().build();
    sellingPriceDTO.setCashDiscount(10.0);
    sellingPriceDTO.setTradeDiscount(10.0);
    HashSet<SellingPriceDTO> sellingPriceDTOS = new HashSet<>();

    HashSet<String> states = new HashSet<>();
    states.add("foo");
    priceUtil.buildSellingPriceDTO(sellingPriceDTO, sellingPriceDTOS, 10.0d, states, 10.0d,10.0d, null);
    assertEquals(sellingPriceDTO.getCashDiscount(), 10.0);
    assertEquals(sellingPriceDTO.getTradeDiscount(), 10.0);
    assertEquals(1, sellingPriceDTOS.size());
  }
}
