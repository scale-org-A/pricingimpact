//package com.jio.dms.pricing.ajio.model.mapper;
//
//import com.jio.dms.pricing.ajio.model.VMSPricingDTO;
//import com.jio.dms.pricing.ajio.repository.PackVariantRepository;
//import com.jio.dms.pricing.ajio.repository.model.PackVariant;
//import com.jio.dms.pricing.platform.enums.PriceStatus;
//import com.jio.dms.pricing.platform.enums.ValueType;
//import com.jio.dms.pricing.platform.ingestor.dto.ProcessPriceDTO;
//import com.jio.dms.pricing.platform.model.SearchDTO;
//import com.jio.dms.pricing.platform.repository.PrecomputedDataRepository;
//import com.jio.dms.pricing.platform.repository.dto.PriceForJioCodeDTO;
//import com.jio.dms.pricing.platform.repository.dto.SellingPriceDTO;
//import com.jio.dms.pricing.platform.repository.model.PrecomputedData;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mockito;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.mock.mockito.MockBean;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.context.junit.jupiter.SpringExtension;
//
//import java.time.LocalDate;
//import java.time.ZoneId;
//import java.util.ArrayList;
//import java.util.HashSet;
//import java.util.Map;
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//@ContextConfiguration(classes = {VMSPricingToSearchDTOMapper.class})
//@ExtendWith(SpringExtension.class)
//class VMSPricingToSearchDTOMapperTest {
//  @MockBean
//  private PackVariantRepository packVariantRepository;
//
//  @MockBean
//  private PrecomputedDataRepository precomputedDataRepository;
//
//  @Autowired
//  private VMSPricingToSearchDTOMapper<ProcessPriceDTO, SearchDTO> vMSPricingToSearchDTOMapper;
//
//  /**
//   * Method under test: {@link VMSPricingToSearchDTOMapper mapTo(VMSPricingDTO)}
//   */
//  @Test
//  void testMapTo() {
//    PrecomputedData.PrecomputedDataBuilder builderResult = PrecomputedData.builder();
//    PriceForJioCodeDTO.PriceForJioCodeDTOBuilder sellingPriceResult =
//      PriceForJioCodeDTO.builder()
//        .cashDiscount(10.0d)
//        .cashDiscountType(ValueType.PERCENTAGE)
//        .jioCode("Jio Code")
//        .markUpMarkDown(10.0d)
//        .markUpMarkDownType(ValueType.PERCENTAGE)
//        .revisedWsp(10.0d)
//        .sellingPrice(10.0d);
//    PrecomputedData.PrecomputedDataBuilder jioCodeResult =
//      builderResult
//        .data(
//          sellingPriceResult
//            .sellingPrices(new HashSet<>())
//            .tax(10.0d)
//            .taxType(ValueType.PERCENTAGE)
//            .tradeDiscount(10.0d)
//            .tradeDiscountType(ValueType.PERCENTAGE)
//            .userGroup("User Group")
//            .wsp(10.0d)
//            .build())
//        .id("42")
//        .jioCode("Jio Code");
//    Optional<PrecomputedData> ofResult =
//      Optional.of(
//        jioCodeResult
//          .pushedAt(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())
//          .status(PriceStatus.SUCCESS)
//          .build());
//    when(precomputedDataRepository.findFirstByJioCodeAndTenant(Mockito.any(), )).thenReturn(ofResult);
//    PackVariant.PackVariantBuilder styleJioCodeResult =
//      PackVariant.builder().id("42").packJioCode("Pack Jio Code").styleJioCode("Style Jio Code");
//    Optional<PackVariant> ofResult2 =
//      Optional.of(styleJioCodeResult.variantJioCode(new ArrayList<>()).build());
//    when(packVariantRepository.findByPackJioCode(Mockito.any())).thenReturn(ofResult2);
//
//    VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory inventory =
//      new VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory();
//    inventory.setFulfillmentTypeOfSeller("Fulfillment Type Of Seller");
//    inventory.setJiooCode("Jioo Code");
//    inventory.setPrice(new ArrayList<>());
//    inventory.setProductCode("productCode");
//    inventory.setSellerPackVariantPrices(new ArrayList<>());
//
//    VMSPricingDTO.ListingPriceInfo.ListingBody body =
//      new VMSPricingDTO.ListingPriceInfo.ListingBody();
//    body.setInventory(inventory);
//    body.setInventoryChanged(true);
//    body.setPriceChanged(true);
//
//    VMSPricingDTO.ListingPriceInfo.ListingHeader header =
//      new VMSPricingDTO.ListingPriceInfo.ListingHeader();
//    header.setRequestId("42");
//
//    VMSPricingDTO.ListingPriceInfo listingPriceInfo = new VMSPricingDTO.ListingPriceInfo();
//    listingPriceInfo.setBody(body);
//    listingPriceInfo.setHeader(header);
//
//    VMSPricingDTO data = new VMSPricingDTO();
//    data.setListingPriceInfo(listingPriceInfo);
//    SearchDTO actualMapToResult = vMSPricingToSearchDTOMapper.mapTo("Jioo Code");
//    Map<String, Map<String, Object>> data2 = actualMapToResult.getData();
//    assertEquals(1, data2.size());
//    assertEquals("Jioo Code", actualMapToResult.getJioCode());
//    assertEquals(1, data2.get("Jioo Code").size());
//    verify(precomputedDataRepository).findFirstByJioCodeAndTenant(Mockito.any(), );
//    verify(packVariantRepository).findByPackJioCode(Mockito.any());
//  }
//
//  /**
//   * Method under test: {@link VMSPricingToSearchDTOMapper mapTo(VMSPricingDTO)}
//   */
//  @Test
//  void testMapTo2() {
//    when(precomputedDataRepository.findFirstByJioCodeAndTenant(Mockito.any(), ))
//      .thenThrow(new RuntimeException("foo"));
//    PackVariant.PackVariantBuilder styleJioCodeResult =
//      PackVariant.builder().id("42").packJioCode("Pack Jio Code").styleJioCode("Style Jio Code");
//    Optional<PackVariant> ofResult =
//      Optional.of(styleJioCodeResult.variantJioCode(new ArrayList<>()).build());
//    when(packVariantRepository.findByPackJioCode(Mockito.any())).thenReturn(ofResult);
//
//    VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory inventory =
//      new VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory();
//    inventory.setFulfillmentTypeOfSeller("Fulfillment Type Of Seller");
//    inventory.setJiooCode("Jioo Code");
//    inventory.setPrice(new ArrayList<>());
//    inventory.setProductCode("productCode");
//    inventory.setSellerPackVariantPrices(new ArrayList<>());
//
//    VMSPricingDTO.ListingPriceInfo.ListingBody body =
//      new VMSPricingDTO.ListingPriceInfo.ListingBody();
//    body.setInventory(inventory);
//    body.setInventoryChanged(true);
//    body.setPriceChanged(true);
//
//    VMSPricingDTO.ListingPriceInfo.ListingHeader header =
//      new VMSPricingDTO.ListingPriceInfo.ListingHeader();
//    header.setRequestId("42");
//
//    VMSPricingDTO.ListingPriceInfo listingPriceInfo = new VMSPricingDTO.ListingPriceInfo();
//    listingPriceInfo.setBody(body);
//    listingPriceInfo.setHeader(header);
//
//    VMSPricingDTO data = new VMSPricingDTO();
//    data.setListingPriceInfo(listingPriceInfo);
//    assertThrows(RuntimeException.class, () -> vMSPricingToSearchDTOMapper.mapTo("Jioo Code"));
//    verify(precomputedDataRepository).findFirstByJioCodeAndTenant(Mockito.any(), );
//    verify(packVariantRepository).findByPackJioCode(Mockito.any());
//  }
//
//  /**
//   * Method under test: {@link VMSPricingToSearchDTOMapper mapTo(VMSPricingDTO)}
//   */
//  @Test
//  void testMapTo3() {
//    HashSet<SellingPriceDTO> sellingPrices = new HashSet<>();
//    SellingPriceDTO.SellingPriceDTOBuilder builderResult = SellingPriceDTO.builder();
//    SellingPriceDTO.SellingPriceDTOBuilder merchantCohortResult =
//      builderResult
//        .appliedRules(new HashSet<>())
//        .cashDiscount(10.0d)
//        .cashDiscountType(ValueType.PERCENTAGE)
//        .jioCode("Jio Code")
//        .markUpMarkDown(10.0d)
//        .markUpMarkDownType(ValueType.PERCENTAGE)
//        .merchantCohort("Merchant Cohort");
//    SellingPriceDTO.SellingPriceDTOBuilder sellingPriceResult =
//      merchantCohortResult.pincode(new HashSet<>()).revisedWsp(10.0d).sellingPrice(10.0d);
//    SellingPriceDTO.SellingPriceDTOBuilder tradeDiscountTypeResult =
//      sellingPriceResult
//        .state(new HashSet<>())
//        .status(PriceStatus.SUCCESS)
//        .tax(10.0d)
//        .taxType(ValueType.PERCENTAGE)
//        .tradeDiscount(10.0d)
//        .tradeDiscountType(ValueType.PERCENTAGE);
//    sellingPrices.add(
//      tradeDiscountTypeResult.updatedTime(System.currentTimeMillis()).userGroup("User Group").wsp(10.0d).build());
//    PriceForJioCodeDTO data =
//      PriceForJioCodeDTO.builder()
//        .cashDiscount(10.0d)
//        .cashDiscountType(ValueType.PERCENTAGE)
//        .jioCode("Jio Code")
//        .markUpMarkDown(10.0d)
//        .markUpMarkDownType(ValueType.PERCENTAGE)
//        .revisedWsp(10.0d)
//        .sellingPrice(10.0d)
//        .sellingPrices(sellingPrices)
//        .tax(10.0d)
//        .taxType(ValueType.PERCENTAGE)
//        .tradeDiscount(10.0d)
//        .tradeDiscountType(ValueType.PERCENTAGE)
//        .userGroup("User Group")
//        .wsp(10.0d)
//        .build();
//    PrecomputedData.PrecomputedDataBuilder jioCodeResult =
//      PrecomputedData.builder().data(data).id("42").jioCode("Jio Code");
//    Optional<PrecomputedData> ofResult =
//      Optional.of(
//        jioCodeResult
//          .pushedAt(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())
//          .status(PriceStatus.SUCCESS)
//          .build());
//    when(precomputedDataRepository.findFirstByJioCodeAndTenant(Mockito.any(), )).thenReturn(ofResult);
//    PackVariant.PackVariantBuilder styleJioCodeResult =
//      PackVariant.builder().id("42").packJioCode("Pack Jio Code").styleJioCode("Style Jio Code");
//    Optional<PackVariant> ofResult2 =
//      Optional.of(styleJioCodeResult.variantJioCode(new ArrayList<>()).build());
//    when(packVariantRepository.findByPackJioCode(Mockito.any())).thenReturn(ofResult2);
//
//    VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory inventory =
//      new VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory();
//    inventory.setFulfillmentTypeOfSeller("Fulfillment Type Of Seller");
//    inventory.setJiooCode("Jioo Code");
//    inventory.setPrice(new ArrayList<>());
//    inventory.setProductCode("productCode");
//    inventory.setSellerPackVariantPrices(new ArrayList<>());
//
//    VMSPricingDTO.ListingPriceInfo.ListingBody body =
//      new VMSPricingDTO.ListingPriceInfo.ListingBody();
//    body.setInventory(inventory);
//    body.setInventoryChanged(true);
//    body.setPriceChanged(true);
//
//    VMSPricingDTO.ListingPriceInfo.ListingHeader header =
//      new VMSPricingDTO.ListingPriceInfo.ListingHeader();
//    header.setRequestId("42");
//
//    VMSPricingDTO.ListingPriceInfo listingPriceInfo = new VMSPricingDTO.ListingPriceInfo();
//    listingPriceInfo.setBody(body);
//    listingPriceInfo.setHeader(header);
//
//    VMSPricingDTO data2 = new VMSPricingDTO();
//    data2.setListingPriceInfo(listingPriceInfo);
//    SearchDTO actualMapToResult = vMSPricingToSearchDTOMapper.mapTo("Jioo Code");
//    Map<String, Map<String, Object>> data3 = actualMapToResult.getData();
//    assertEquals(1, data3.size());
//    assertEquals("Jioo Code", actualMapToResult.getJioCode());
//    assertEquals(1, data3.get("Jioo Code").size());
//    verify(precomputedDataRepository).findFirstByJioCodeAndTenant(Mockito.any(), );
//    verify(packVariantRepository).findByPackJioCode(Mockito.any());
//  }
//
//  /**
//   * Method under test: {@link VMSPricingToSearchDTOMapper mapTo(VMSPricingDTO)}
//   */
//  @Test
//  void testMapTo4() {
//    Optional<PrecomputedData> emptyResult = Optional.empty();
//    when(precomputedDataRepository.findFirstByJioCodeAndTenant(Mockito.any(), ))
//      .thenReturn(emptyResult);
//    PackVariant.PackVariantBuilder styleJioCodeResult =
//      PackVariant.builder().id("42").packJioCode("Pack Jio Code").styleJioCode("Style Jio Code");
//    Optional<PackVariant> ofResult =
//      Optional.of(styleJioCodeResult.variantJioCode(new ArrayList<>()).build());
//    when(packVariantRepository.findByPackJioCode(Mockito.any())).thenReturn(ofResult);
//
//    VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory inventory =
//      new VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory();
//    inventory.setFulfillmentTypeOfSeller("Fulfillment Type Of Seller");
//    inventory.setJiooCode("Jioo Code");
//    inventory.setPrice(new ArrayList<>());
//    inventory.setProductCode("productCode");
//    inventory.setSellerPackVariantPrices(new ArrayList<>());
//
//    VMSPricingDTO.ListingPriceInfo.ListingBody body =
//      new VMSPricingDTO.ListingPriceInfo.ListingBody();
//    body.setInventory(inventory);
//    body.setInventoryChanged(true);
//    body.setPriceChanged(true);
//
//    VMSPricingDTO.ListingPriceInfo.ListingHeader header =
//      new VMSPricingDTO.ListingPriceInfo.ListingHeader();
//    header.setRequestId("42");
//
//    VMSPricingDTO.ListingPriceInfo listingPriceInfo = new VMSPricingDTO.ListingPriceInfo();
//    listingPriceInfo.setBody(body);
//    listingPriceInfo.setHeader(header);
//
//    VMSPricingDTO data = new VMSPricingDTO();
//    data.setListingPriceInfo(listingPriceInfo);
//    SearchDTO actualMapToResult = vMSPricingToSearchDTOMapper.mapTo("Jioo Code");
//    assertTrue(actualMapToResult.getData().isEmpty());
//    assertEquals("Jioo Code", actualMapToResult.getJioCode());
//    verify(precomputedDataRepository).findFirstByJioCodeAndTenant(Mockito.any(), );
//    verify(packVariantRepository).findByPackJioCode(Mockito.any());
//  }
//
//  /**
//   * Method under test: {@link VMSPricingToSearchDTOMapper mapTo(VMSPricingDTO)}
//   */
//  @Test
//  void testMapTo5() {
//    PrecomputedData.PrecomputedDataBuilder builderResult = PrecomputedData.builder();
//    PriceForJioCodeDTO.PriceForJioCodeDTOBuilder sellingPriceResult =
//      PriceForJioCodeDTO.builder()
//        .cashDiscount(10.0d)
//        .cashDiscountType(ValueType.PERCENTAGE)
//        .jioCode("Jio Code")
//        .markUpMarkDown(10.0d)
//        .markUpMarkDownType(ValueType.PERCENTAGE)
//        .revisedWsp(10.0d)
//        .sellingPrice(10.0d);
//    PrecomputedData.PrecomputedDataBuilder jioCodeResult =
//      builderResult
//        .data(
//          sellingPriceResult
//            .sellingPrices(new HashSet<>())
//            .tax(10.0d)
//            .taxType(ValueType.PERCENTAGE)
//            .tradeDiscount(10.0d)
//            .tradeDiscountType(ValueType.PERCENTAGE)
//            .userGroup("User Group")
//            .wsp(10.0d)
//            .build())
//        .id("42")
//        .jioCode("Jio Code");
//    Optional<PrecomputedData> ofResult =
//      Optional.of(
//        jioCodeResult
//          .pushedAt(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())
//          .status(PriceStatus.SUCCESS)
//          .build());
//    when(precomputedDataRepository.findFirstByJioCodeAndTenant(Mockito.any(), )).thenReturn(ofResult);
//
//    ArrayList<String> variantJioCode = new ArrayList<>();
//    variantJioCode.add("PRICE_FOR_JIOCODE");
//    Optional<PackVariant> ofResult2 =
//      Optional.of(
//        PackVariant.builder()
//          .id("42")
//          .packJioCode("Pack Jio Code")
//          .styleJioCode("Style Jio Code")
//          .variantJioCode(variantJioCode)
//          .build());
//    when(packVariantRepository.findByPackJioCode(Mockito.any())).thenReturn(ofResult2);
//
//    VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory inventory =
//      new VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory();
//    inventory.setFulfillmentTypeOfSeller("Fulfillment Type Of Seller");
//    inventory.setJiooCode("Jioo Code");
//    inventory.setPrice(new ArrayList<>());
//    inventory.setProductCode("productCode");
//    inventory.setSellerPackVariantPrices(new ArrayList<>());
//
//    VMSPricingDTO.ListingPriceInfo.ListingBody body =
//      new VMSPricingDTO.ListingPriceInfo.ListingBody();
//    body.setInventory(inventory);
//    body.setInventoryChanged(true);
//    body.setPriceChanged(true);
//
//    VMSPricingDTO.ListingPriceInfo.ListingHeader header =
//      new VMSPricingDTO.ListingPriceInfo.ListingHeader();
//    header.setRequestId("42");
//
//    VMSPricingDTO.ListingPriceInfo listingPriceInfo = new VMSPricingDTO.ListingPriceInfo();
//    listingPriceInfo.setBody(body);
//    listingPriceInfo.setHeader(header);
//
//    VMSPricingDTO data = new VMSPricingDTO();
//    data.setListingPriceInfo(listingPriceInfo);
//    SearchDTO actualMapToResult = vMSPricingToSearchDTOMapper.mapTo("Jioo Code");
//    Map<String, Map<String, Object>> data2 = actualMapToResult.getData();
//    assertEquals(2, data2.size());
//    assertEquals("Jioo Code", actualMapToResult.getJioCode());
//    assertEquals(1, data2.get("PRICE_FOR_JIOCODE").size());
//    assertEquals(1, data2.get("Jioo Code").size());
//    verify(precomputedDataRepository, atLeast(1)).findFirstByJioCodeAndTenant(Mockito.any(), );
//    verify(packVariantRepository).findByPackJioCode(Mockito.any());
//  }
//
//  /**
//   * Method under test: {@link VMSPricingToSearchDTOMapper mapTo(VMSPricingDTO)}
//   */
//  @Test
//  void testMapTo6() {
//    Optional<PackVariant> emptyResult = Optional.empty();
//    when(packVariantRepository.findByPackJioCode(Mockito.any())).thenReturn(emptyResult);
//
//    VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory inventory =
//      new VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory();
//    inventory.setFulfillmentTypeOfSeller("Fulfillment Type Of Seller");
//    inventory.setJiooCode("Jioo Code");
//    inventory.setPrice(new ArrayList<>());
//    inventory.setProductCode("productCode");
//    inventory.setSellerPackVariantPrices(new ArrayList<>());
//
//    VMSPricingDTO.ListingPriceInfo.ListingBody body =
//      new VMSPricingDTO.ListingPriceInfo.ListingBody();
//    body.setInventory(inventory);
//    body.setInventoryChanged(true);
//    body.setPriceChanged(true);
//
//    VMSPricingDTO.ListingPriceInfo.ListingHeader header =
//      new VMSPricingDTO.ListingPriceInfo.ListingHeader();
//    header.setRequestId("42");
//
//    VMSPricingDTO.ListingPriceInfo listingPriceInfo = new VMSPricingDTO.ListingPriceInfo();
//    listingPriceInfo.setBody(body);
//    listingPriceInfo.setHeader(header);
//
//    VMSPricingDTO data = new VMSPricingDTO();
//    data.setListingPriceInfo(listingPriceInfo);
//    assertNull(vMSPricingToSearchDTOMapper.mapTo("Jioo Code"));
//    verify(packVariantRepository).findByPackJioCode(Mockito.any());
//  }
//
//  /**
//   * Method under test: {@link VMSPricingToSearchDTOMapper mapFrom(SearchDTO)}
//   */
//  @Test
//  void testMapFrom() {
//    assertNull(vMSPricingToSearchDTOMapper.mapFrom(null));
//    assertNull(vMSPricingToSearchDTOMapper.mapFrom(mock(SearchDTO.class)));
//  }
//}
