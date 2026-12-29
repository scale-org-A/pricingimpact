package com.jio.dms.pricing.service;

import com.jio.dms.pricing.ajio.repository.PackVariantRepository;
import com.jio.dms.pricing.ajio.service.impl.RulesServiceImpl;
import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.enums.ValueType;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.handler.external.onboarding.client.OnboardingClient;
import com.jio.dms.pricing.platform.handler.external.onboarding.model.*;
import com.jio.dms.pricing.platform.model.PriceInfoDTO;
import com.jio.dms.pricing.platform.model.PricesRequestDTO;
import com.jio.dms.pricing.platform.model.PricesResponseDTO;
import com.jio.dms.pricing.platform.repository.PrecomputedDataRepository;
import com.jio.dms.pricing.platform.repository.ProductsRepository;
import com.jio.dms.pricing.platform.repository.PromotionRulesRepository;
import com.jio.dms.pricing.platform.repository.StateMasterRepository;
import com.jio.dms.pricing.platform.repository.dto.PriceForJioCodeDTO;
import com.jio.dms.pricing.platform.repository.dto.SellingPriceDTO;
import com.jio.dms.pricing.platform.repository.model.PrecomputedData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class RulesServiceImplTest {

  @Mock
  private ProductsRepository productsRepository;

  @Mock
  private PromotionRulesRepository promotionRulesRepository;

  @Mock
  private PackVariantRepository packVariantRepository;

  @Mock
  private StateMasterRepository stateMasterRepository;

  @Mock
  private PrecomputedDataRepository precomputedDataRepository;
  @Mock
  private OnboardingClient onboardingClient;

  @InjectMocks
  private RulesServiceImpl service;

  @Test
  void getPrices_success1() throws OperationFailedException {

    SellingPriceDTO spDto =
      SellingPriceDTO.builder()
        .jioCode("123")
        .userGroup("Retailer")
        .merchantCohort("mc1")
        .state(Set.of("KA", "MH"))
        .pincode(Collections.emptySet())
        .taxType(ValueType.PERCENTAGE)
        .tax(1.0)
        .tradeDiscountType(ValueType.PERCENTAGE)
        .tradeDiscount(2.0)
        .cashDiscountType(ValueType.PERCENTAGE)
        .cashDiscount(3.0)
        .markUpMarkDownType(ValueType.PERCENTAGE)
        .markUpMarkDown(4.0)
        .sellingPrice(100.0)
        .wsp(110.0)
        .revisedWsp(120.0)
        .build();

    Set<SellingPriceDTO> spDtoList = new HashSet<>();
    spDtoList.add(spDto);

    PriceForJioCodeDTO dto =
      PriceForJioCodeDTO.builder()
        .jioCode("123")
        .userGroup("Retailer")
        .taxType(ValueType.PERCENTAGE)
        .tax(1.0)
        .tradeDiscountType(ValueType.PERCENTAGE)
        .tradeDiscount(2.0)
        .cashDiscountType(ValueType.PERCENTAGE)
        .cashDiscount(3.0)
        .markUpMarkDownType(ValueType.PERCENTAGE)
        .markUpMarkDown(4.0)
        .sellingPrice(100.0)
        .wsp(110.0)
        .revisedWsp(120.0)
        .sellingPrices(spDtoList)
        .build();

    PrecomputedData dataFromDb = PrecomputedData.builder().jioCode("123").data(dto).build();

    List<PriceInfoDTO> list = new ArrayList<>();
    PriceInfoDTO priceInfoDTO =
      PriceInfoDTO.builder()
        .jiocode("123")
        .taxType(ValueType.PERCENTAGE)
        .tax(1.0)
        .tradeDiscountType(ValueType.PERCENTAGE)
        .tradeDiscount(2.0)
        .cashDiscountType(ValueType.PERCENTAGE)
        .cashDiscount(3.0)
        .markUpMarkDownType(ValueType.PERCENTAGE)
        .markUpMarkDown(4.0)
        .sellingPrice(100.0)
        .wsp(110.0)
        .revisedWsp(120.0)
        .sellingPrice(110.0)
        .build();
    list.add(priceInfoDTO);

    ArrayList<MerchantCohort> mc = new ArrayList<>();
    mc.add(MerchantCohort.builder().cohort(Cohort.builder().cohortId("1").cohortName("MC1").build()).build());
    mc.add(MerchantCohort.builder().cohort(Cohort.builder().cohortId("2").cohortName("MC2").build()).build());
    ArrayList<MerchantAddress> ma = new ArrayList<>();
    ma.add(MerchantAddress.builder().address(Address.builder().state("KA").pincode("123").build()).build());

    MerchantDetailResponse merchant =
      MerchantDetailResponse.builder()
        .data(MerchantDetail.builder().cohorts(mc).addresses(ma).build())
        .build();
    ResponseEntity<MerchantDetailResponse> m = ResponseEntity.ok().body(merchant);
    Mockito.when(onboardingClient.fetchMerchantDetails("1")).thenReturn(m);

    PricesResponseDTO response =
      PricesResponseDTO.builder().merchantId("1").priceInfo(list).build();

    Mockito.when(precomputedDataRepository.findFirstByJioCodeAndTenant("123", Tenant.AJIO_B2B))
      .thenReturn(Optional.of(dataFromDb));

    assertEquals(
      response.getPriceInfo().get(0).getRevisedWsp(),
      service
        .getPrices(
          PricesRequestDTO.builder().type("test").merchantId("1").jioCode("123").build())
        .getPriceInfo()
        .get(0)
        .getRevisedWsp());
  }

  @Test
  void getPrices_success_returnDefault() throws OperationFailedException {

    SellingPriceDTO spDto =
      SellingPriceDTO.builder()
        .jioCode("123")
        .userGroup("Retailer")
        .merchantCohort("mc21")
        .state(Set.of("KA", "MH"))
        .pincode(Collections.emptySet())
        .taxType(ValueType.PERCENTAGE)
        .tax(1.0)
        .tradeDiscountType(ValueType.PERCENTAGE)
        .tradeDiscount(2.0)
        .cashDiscountType(ValueType.PERCENTAGE)
        .cashDiscount(3.0)
        .markUpMarkDownType(ValueType.PERCENTAGE)
        .markUpMarkDown(4.0)
        .sellingPrice(100.0)
        .wsp(110.0)
        .revisedWsp(122.0)
        .build();

    Set<SellingPriceDTO> spDtoList = new HashSet<>();
    spDtoList.add(spDto);

    PriceForJioCodeDTO dto =
      PriceForJioCodeDTO.builder()
        .jioCode("123")
        .userGroup("Retailer")
        .taxType(ValueType.PERCENTAGE)
        .tax(1.0)
        .tradeDiscountType(ValueType.PERCENTAGE)
        .tradeDiscount(2.0)
        .cashDiscountType(ValueType.PERCENTAGE)
        .cashDiscount(3.0)
        .markUpMarkDownType(ValueType.PERCENTAGE)
        .markUpMarkDown(4.0)
        .sellingPrice(100.0)
        .wsp(110.0)
        .revisedWsp(121.0)
        .sellingPrices(spDtoList)
        .build();

    PrecomputedData dataFromDb = PrecomputedData.builder().jioCode("123").data(dto).build();

    List<PriceInfoDTO> list = new ArrayList<>();
    PriceInfoDTO priceInfoDTO =
      PriceInfoDTO.builder()
        .jiocode("123")
        .taxType(ValueType.PERCENTAGE)
        .tax(1.0)
        .tradeDiscountType(ValueType.PERCENTAGE)
        .tradeDiscount(2.0)
        .cashDiscountType(ValueType.PERCENTAGE)
        .cashDiscount(3.0)
        .markUpMarkDownType(ValueType.PERCENTAGE)
        .markUpMarkDown(4.0)
        .sellingPrice(100.0)
        .wsp(110.0)
        .revisedWsp(121.0)
        .sellingPrice(110.0)
        .build();
    list.add(priceInfoDTO);

    PricesResponseDTO response =
      PricesResponseDTO.builder().merchantId("2").priceInfo(list).build();

    ArrayList<MerchantCohort> mc = new ArrayList<>();
    mc.add(MerchantCohort.builder().cohort(Cohort.builder().cohortId("1").cohortName("MC1").build()).build());
    mc.add(MerchantCohort.builder().cohort(Cohort.builder().cohortId("2").cohortName("MC2").build()).build());
    ArrayList<MerchantAddress> ma = new ArrayList<>();
    ma.add(MerchantAddress.builder().address(Address.builder().state("KA").pincode("123").build()).build());
    MerchantDetailResponse merchant =
      MerchantDetailResponse.builder()
        .data(MerchantDetail.builder().cohorts(mc).addresses(ma).build())
        .build();
    ResponseEntity<MerchantDetailResponse> m = ResponseEntity.ok().body(merchant);
    Mockito.when(onboardingClient.fetchMerchantDetails("1")).thenReturn(m);

    Mockito.when(precomputedDataRepository.findFirstByJioCodeAndTenant("123", Tenant.AJIO_B2B))
      .thenReturn(Optional.of(dataFromDb));
    assertEquals(
      response.getPriceInfo().get(0).getRevisedWsp(),
      service
        .getPrices(
          PricesRequestDTO.builder().type("test").merchantId("1").jioCode("123").build())
        .getPriceInfo()
        .get(0)
        .getRevisedWsp());
  }

  @Test
  void getPrices_success_returnSellingPriceDto() throws OperationFailedException {

    SellingPriceDTO spDto =
      SellingPriceDTO.builder()
        .jioCode("123")
        .userGroup("Retailer")
        .merchantCohort("mc1")
        .state(Set.of("KA", "MH"))
        .pincode(Collections.emptySet())
        .taxType(ValueType.PERCENTAGE)
        .tax(1.0)
        .tradeDiscountType(ValueType.PERCENTAGE)
        .tradeDiscount(2.0)
        .cashDiscountType(ValueType.PERCENTAGE)
        .cashDiscount(3.0)
        .markUpMarkDownType(ValueType.PERCENTAGE)
        .markUpMarkDown(4.0)
        .sellingPrice(100.0)
        .wsp(110.0)
        .revisedWsp(122.0)
        .build();

    Set<SellingPriceDTO> spDtoList = new HashSet<>();
    spDtoList.add(spDto);

    PriceForJioCodeDTO dto =
      PriceForJioCodeDTO.builder()
        .jioCode("123")
        .userGroup("Retailer")
        .taxType(ValueType.PERCENTAGE)
        .tax(1.0)
        .tradeDiscountType(ValueType.PERCENTAGE)
        .tradeDiscount(2.0)
        .cashDiscountType(ValueType.PERCENTAGE)
        .cashDiscount(3.0)
        .markUpMarkDownType(ValueType.PERCENTAGE)
        .markUpMarkDown(4.0)
        .sellingPrice(100.0)
        .wsp(110.0)
        .revisedWsp(121.0)
        .sellingPrices(spDtoList)
        .build();

    PrecomputedData dataFromDb = PrecomputedData.builder().jioCode("123").data(dto).build();

    List<PriceInfoDTO> list = new ArrayList<>();
    PriceInfoDTO priceInfoDTO =
      PriceInfoDTO.builder()
        .jiocode("123")
        .taxType(ValueType.PERCENTAGE)
        .tax(1.0)
        .tradeDiscountType(ValueType.PERCENTAGE)
        .tradeDiscount(2.0)
        .cashDiscountType(ValueType.PERCENTAGE)
        .cashDiscount(3.0)
        .markUpMarkDownType(ValueType.PERCENTAGE)
        .markUpMarkDown(4.0)
        .sellingPrice(100.0)
        .wsp(110.0)
        .revisedWsp(121.0)
        .sellingPrice(110.0)
        .build();
    list.add(priceInfoDTO);

    PricesResponseDTO response =
      PricesResponseDTO.builder().merchantId("1").priceInfo(list).build();

    ArrayList<MerchantCohort> mc = new ArrayList<>();
    mc.add(MerchantCohort.builder().cohort(Cohort.builder().cohortId("1").cohortName("MC1").build()).build());
    mc.add(MerchantCohort.builder().cohort(Cohort.builder().cohortId("2").cohortName("MC2").build()).build());
    ArrayList<MerchantAddress> ma = new ArrayList<>();
    ma.add(MerchantAddress.builder().address(Address.builder().state("KA").pincode("123").build()).build());
    MerchantDetailResponse merchant =
      MerchantDetailResponse.builder()
        .data(MerchantDetail.builder().cohorts(mc).addresses(ma).build())
        .build();
    ResponseEntity<MerchantDetailResponse> m = ResponseEntity.ok().body(merchant);
    Mockito.when(onboardingClient.fetchMerchantDetails("1")).thenReturn(m);

    Mockito.when(precomputedDataRepository.findFirstByJioCodeAndTenant("123", Tenant.AJIO_B2B))
      .thenReturn(Optional.of(dataFromDb));
    assertEquals(
      response.getPriceInfo().get(0).getRevisedWsp(),
      service
        .getPrices(
          PricesRequestDTO.builder().type("test").merchantId("1").jioCode("123").build())
        .getPriceInfo()
        .get(0)
        .getRevisedWsp());
  }

  @Test
  void getPrices_success_returnNotValidJioCode() throws OperationFailedException {

    SellingPriceDTO spDto =
      SellingPriceDTO.builder()
        .jioCode("1234")
        .userGroup("Retailer")
        .merchantCohort("mc1")
        .state(Set.of("KA", "MH"))
        .pincode(Collections.emptySet())
        .taxType(ValueType.PERCENTAGE)
        .tax(1.0)
        .tradeDiscountType(ValueType.PERCENTAGE)
        .tradeDiscount(2.0)
        .cashDiscountType(ValueType.PERCENTAGE)
        .cashDiscount(3.0)
        .markUpMarkDownType(ValueType.PERCENTAGE)
        .markUpMarkDown(4.0)
        .sellingPrice(100.0)
        .wsp(110.0)
        .revisedWsp(121.0)
        .build();

    Set<SellingPriceDTO> spDtoList = new HashSet<>();
    spDtoList.add(spDto);

    PriceForJioCodeDTO dto =
      PriceForJioCodeDTO.builder()
        .jioCode("123")
        .userGroup("Retailer")
        .taxType(ValueType.PERCENTAGE)
        .tax(1.0)
        .tradeDiscountType(ValueType.PERCENTAGE)
        .tradeDiscount(2.0)
        .cashDiscountType(ValueType.PERCENTAGE)
        .cashDiscount(3.0)
        .markUpMarkDownType(ValueType.PERCENTAGE)
        .markUpMarkDown(4.0)
        .sellingPrice(100.0)
        .wsp(110.0)
        .revisedWsp(121.0)
        .sellingPrices(spDtoList)
        .build();

    PrecomputedData dataFromDb = PrecomputedData.builder().jioCode("123").data(dto).build();

    List<PriceInfoDTO> list = new ArrayList<>();
    PriceInfoDTO priceInfoDTO =
      PriceInfoDTO.builder()
        .jiocode("123")
        .taxType(ValueType.PERCENTAGE)
        .tax(1.0)
        .tradeDiscountType(ValueType.PERCENTAGE)
        .tradeDiscount(2.0)
        .cashDiscountType(ValueType.PERCENTAGE)
        .cashDiscount(3.0)
        .markUpMarkDownType(ValueType.PERCENTAGE)
        .markUpMarkDown(4.0)
        .sellingPrice(100.0)
        .wsp(110.0)
        .revisedWsp(121.0)
        .sellingPrice(110.0)
        .build();
    list.add(priceInfoDTO);

    PricesResponseDTO response =
      PricesResponseDTO.builder().merchantId("1").priceInfo(list).build();

    ArrayList<MerchantCohort> mc = new ArrayList<>();
    mc.add(MerchantCohort.builder().cohort(Cohort.builder().cohortId("1").cohortName("MC1").build()).build());
    mc.add(MerchantCohort.builder().cohort(Cohort.builder().cohortId("2").cohortName("MC2").build()).build());
    ArrayList<MerchantAddress> ma = new ArrayList<>();
    ma.add(MerchantAddress.builder().address(Address.builder().state("KA").pincode("123").build()).build());
    MerchantDetailResponse merchant =
      MerchantDetailResponse.builder()
        .data(MerchantDetail.builder().cohorts(mc).addresses(ma).build())
        .build();
    ResponseEntity<MerchantDetailResponse> m = ResponseEntity.ok().body(merchant);
    Mockito.when(onboardingClient.fetchMerchantDetails("1")).thenReturn(m);

    Mockito.when(precomputedDataRepository.findFirstByJioCodeAndTenant("123", Tenant.AJIO_B2B))
      .thenReturn(Optional.of(dataFromDb));
    assertEquals(
      response.getPriceInfo().get(0).getRevisedWsp(),
      service
        .getPrices(
          PricesRequestDTO.builder().type("test").merchantId("1").jioCode("123").build())
        .getPriceInfo()
        .get(0)
        .getRevisedWsp());
  }
}
