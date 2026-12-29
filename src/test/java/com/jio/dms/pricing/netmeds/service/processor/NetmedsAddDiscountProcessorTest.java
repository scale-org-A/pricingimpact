package com.jio.dms.pricing.netmeds.service.processor;

import com.jio.dms.pricing.netmeds.dto.DataDto;
import com.jio.dms.pricing.netmeds.dto.SellingPriceDto;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.repository.AdditionalDiscountRepository;
import com.jio.dms.pricing.platform.repository.BrandMappingRedisRepository;
import com.jio.dms.pricing.platform.repository.ItemDetailsRepository;
import com.jio.dms.pricing.platform.repository.PrecomputedItemPricesRepository;
import com.jio.dms.pricing.platform.repository.model.AdditionalDiscount;
import com.jio.dms.pricing.platform.repository.model.ItemDetails;
import com.jio.dms.pricing.platform.repository.model.PrecomputedItemPrices;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
class NetmedsAddDiscountProcessorTest {
    @InjectMocks
    private NetmedsAddDiscountProcessor netmedsAddDiscountProcessor;

    @Mock
    private ItemDetailsRepository itemDetailsRepository;

    @Mock
    private AdditionalDiscountRepository additionalDiscountRepository;

    @Mock
    private PrecomputedItemPricesRepository precomputedItemPricesRepository;
    @Mock
    private BrandMappingRedisRepository brandMappingRepository;

    @Test
    void processRuleForApplicableItemCode_success_1() throws OperationFailedException {

        ItemDetails itemDetails = ItemDetails.builder().itemCode("123").brandId("b1").build();
        Mockito.when(itemDetailsRepository.findFirstByItemCode("123"))
                .thenReturn(Optional.of(itemDetails));

        String[] ic = {"123"};
        String[] bId = {"b1"};

        when(additionalDiscountRepository.
                findByItemCodeOrBrandId(any(String[].class), any(String[].class), any(Long.class)))
                .thenReturn(List.of(AdditionalDiscount.builder().discount(10.0)
                        .assignment("Merchant Cohort").assignmentValues(List.of("mc1"))
                        .itemCode(List.of("123")).brandId(List.of("b1")).build()));
        Mockito.when(precomputedItemPricesRepository.findFirstByItemCode("123"))
                .thenReturn(Optional.of(PrecomputedItemPrices.builder().itemCode("123")
                        .data(DataDto.builder()
                                .mrp(100.0).ptr(200.0)
                                .addDiscount(List.of(SellingPriceDto.builder()
                                        .cohortType("Merchant Cohort").cohortValue(List.of("mc1")).discount(20.0).build())).build()).build()));
        PrecomputedItemPrices pp = netmedsAddDiscountProcessor.processRuleForApplicableItemCode("123");
        assertEquals(2, pp.getData().getAddDiscount().size());
    }

    @Test
    void processRuleForApplicableItemCode_success_2() throws OperationFailedException {

        ItemDetails itemDetails = ItemDetails.builder().itemCode("1234").brandId("b12").build();
        Mockito.when(itemDetailsRepository.findFirstByItemCode("1234"))
                .thenReturn(Optional.of(itemDetails));
        when(additionalDiscountRepository.
                findByItemCodeOrBrandId(any(String[].class), any(String[].class), any(Long.class)))
                .thenReturn(List.of(AdditionalDiscount.builder().discount(10.0)
                        .assignment("State Cohort").assignmentValues(List.of("sc1"))
                        .itemCode(List.of("1234")).brandId(List.of("b4")).build()));
        Mockito.when(precomputedItemPricesRepository.findFirstByItemCode("1234"))
                .thenReturn(Optional.of(PrecomputedItemPrices.builder().itemCode("1234")
                        .data(DataDto.builder()
                                .mrp(100.0).ptr(200.0)
                                .addDiscount(List.of(SellingPriceDto.builder()
                                        .cohortType("Merchant Cohort").cohortValue(List.of("mc1")).discount(20.0).build())).build()).build()));
        PrecomputedItemPrices pp = netmedsAddDiscountProcessor.processRuleForApplicableItemCode("1234");
        assertEquals(2, pp.getData().getAddDiscount().size());
    }

    @Test
    void processRuleForApplicableItemCode_success_3() throws OperationFailedException {

        ItemDetails itemDetails = ItemDetails.builder().itemCode("1234").brandId("b12").build();
        Mockito.when(itemDetailsRepository.findFirstByItemCode("1234"))
                .thenReturn(Optional.of(itemDetails));
        when(additionalDiscountRepository.
                findByItemCodeOrBrandId(any(String[].class), any(String[].class), any(Long.class)))
                .thenReturn(List.of(AdditionalDiscount.builder().discount(10.0)
                        .assignment("State Cohort").assignmentValues(List.of("sc2"))
                        .itemCode(List.of("1234")).brandId(List.of("b4")).build()));
        Mockito.when(precomputedItemPricesRepository.findFirstByItemCode("1234"))
                .thenReturn(Optional.of(PrecomputedItemPrices.builder().itemCode("1234")
                        .data(DataDto.builder()
                                .mrp(100.0).ptr(200.0)
                                .addDiscount(List.of(SellingPriceDto.builder()
                                        .cohortType("Merchant Cohort").cohortValue(List.of("mc1")).discount(20.0).build())).build()).build()));
        PrecomputedItemPrices pp = netmedsAddDiscountProcessor.processRuleForApplicableItemCode("1234");
        assertEquals(2, pp.getData().getAddDiscount().size());
    }

    @Test
    void processRuleForApplicableItemCode_success_4() throws OperationFailedException {

        ItemDetails itemDetails = ItemDetails.builder().itemCode("1234").brandId("b12").build();
        Mockito.when(itemDetailsRepository.findFirstByItemCode("1234"))
                .thenReturn(Optional.of(itemDetails));
        when(additionalDiscountRepository.
                findByItemCodeOrBrandId(any(String[].class), any(String[].class), any(Long.class)))
                .thenReturn(List.of(AdditionalDiscount.builder().discount(10.0)
                        .assignment("State Cohort").assignmentValues(List.of("sc2"))
                        .itemCode(List.of("1234")).brandId(List.of("b4")).build(), AdditionalDiscount.builder().discount(10.0)
                        .assignment("State Cohort").assignmentValues(List.of("sc1"))
                        .itemCode(List.of("1234")).brandId(List.of("b4")).build()));
        Mockito.when(precomputedItemPricesRepository.findFirstByItemCode("1234"))
                .thenReturn(Optional.of(PrecomputedItemPrices.builder().itemCode("1234")
                        .data(DataDto.builder()
                                .mrp(100.0).ptr(200.0)
                                .addDiscount(List.of(SellingPriceDto.builder()
                                        .cohortType("Global Cohort").cohortValue(List.of("mc1")).discount(20.0).build())).build()).build()));
        PrecomputedItemPrices pp = netmedsAddDiscountProcessor.processRuleForApplicableItemCode("1234");
        assertEquals(3, pp.getData().getAddDiscount().size());
    }

}
