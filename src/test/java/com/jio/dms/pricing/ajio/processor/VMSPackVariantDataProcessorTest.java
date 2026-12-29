package com.jio.dms.pricing.ajio.processor;

import static org.mockito.Mockito.*;

import com.jio.dms.pricing.ajio.model.VMSPricingDTO;
import com.jio.dms.pricing.ajio.repository.PackVariantRepository;
import com.jio.dms.pricing.ajio.repository.model.PackVariant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ContextConfiguration(classes = {VMSPackVariantDataProcessor.class})
@ExtendWith(SpringExtension.class)
class VMSPackVariantDataProcessorTest {
  @MockBean private PackVariantRepository packVariantRepository;

  @Autowired private VMSPackVariantDataProcessor vMSPackVariantDataProcessor;

  /** Method under test: {@link VMSPackVariantDataProcessor#process(VMSPricingDTO)} */
  @Test
  void testProcess() {
    PackVariant.PackVariantBuilder styleJioCodeResult =
        PackVariant.builder().id("42").packJioCode("Pack Jio Code").styleJioCode("Style Jio Code");
    when(packVariantRepository.save(Mockito.<PackVariant>any()))
        .thenReturn(styleJioCodeResult.variantJioCode(new ArrayList<>()).build());
    PackVariant.PackVariantBuilder styleJioCodeResult2 =
        PackVariant.builder().id("42").packJioCode("Pack Jio Code").styleJioCode("Style Jio Code");
    Optional<PackVariant> ofResult =
        Optional.of(styleJioCodeResult2.variantJioCode(new ArrayList<>()).build());
    when(packVariantRepository.findByPackJioCode(Mockito.<String>any())).thenReturn(ofResult);

    VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory inventory =
        new VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory();
    inventory.setFulfillmentTypeOfSeller("Fulfillment Type Of Seller");
    inventory.setJiooCode("Jioo Code");
    inventory.setPrice(new ArrayList<>());
    inventory.setProductCode("productCode");
    inventory.setSellerPackVariantPrices(new ArrayList<>());

    VMSPricingDTO.ListingPriceInfo.ListingBody body =
        new VMSPricingDTO.ListingPriceInfo.ListingBody();
    body.setInventory(inventory);
    body.setInventoryChanged(true);
    body.setPriceChanged(true);

    VMSPricingDTO.ListingPriceInfo.ListingHeader header =
        new VMSPricingDTO.ListingPriceInfo.ListingHeader();
    header.setRequestId("42");

    VMSPricingDTO.ListingPriceInfo listingPriceInfo = new VMSPricingDTO.ListingPriceInfo();
    listingPriceInfo.setBody(body);
    listingPriceInfo.setHeader(header);

    VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory.ListingPrice.PricingGroup
        pricingGroup =
            new VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory.ListingPrice
                .PricingGroup();
    pricingGroup.setGroupId("42");
    pricingGroup.setLocations(new ArrayList<>());

    VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory.ListingPrice price =
        new VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory.ListingPrice();
    price.setDiscountTypeCode("3");
    price.setDiscountValue(10.0d);
    price.setEndDate("2020-03-01");
    price.setIsOpted(true);
    price.setPrice(10.0d);
    price.setPriceType("ListPrice");
    price.setPricingGroup(pricingGroup);
    price.setStartDate("2020-03-01");

    VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory.SellerPackVariantPrices
        sellerPackVariantPrices =
            new VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory
                .SellerPackVariantPrices();
    sellerPackVariantPrices.setFulfillmentTypeOfSeller("Fulfillment Type Of Seller");
    sellerPackVariantPrices.setJiooCode("Jioo Code");
    sellerPackVariantPrices.setPrice(Collections.singletonList(price));
    sellerPackVariantPrices.setProductCode("productCode");

    ArrayList<VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory.SellerPackVariantPrices>
        sellerPackVariantPrices2 = new ArrayList<>();
    sellerPackVariantPrices2.add(sellerPackVariantPrices);

    VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory inventory2 =
        new VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory();
    inventory2.setFulfillmentTypeOfSeller("Fulfillment Type Of Seller");
    inventory2.setJiooCode("Jioo Code");
    inventory2.setPrice(new ArrayList<>());
    inventory2.setProductCode("productCode");
    inventory2.setSellerPackVariantPrices(sellerPackVariantPrices2);

    VMSPricingDTO.ListingPriceInfo.ListingBody body2 =
        new VMSPricingDTO.ListingPriceInfo.ListingBody();
    body2.setInventory(inventory2);
    body2.setInventoryChanged(true);
    body2.setPriceChanged(true);

    VMSPricingDTO.ListingPriceInfo.ListingHeader header2 =
        new VMSPricingDTO.ListingPriceInfo.ListingHeader();
    header2.setRequestId("42");

    VMSPricingDTO.ListingPriceInfo listingPriceInfo2 = new VMSPricingDTO.ListingPriceInfo();
    listingPriceInfo2.setBody(body2);
    listingPriceInfo2.setHeader(header2);
    VMSPricingDTO data = mock(VMSPricingDTO.class);
    when(data.getListingPriceInfo()).thenReturn(listingPriceInfo2);
    doNothing().when(data).setListingPriceInfo(Mockito.<VMSPricingDTO.ListingPriceInfo>any());
    data.setListingPriceInfo(listingPriceInfo);
    vMSPackVariantDataProcessor.process(data);
    verify(packVariantRepository).save(Mockito.<PackVariant>any());
    verify(packVariantRepository).findByPackJioCode(Mockito.<String>any());
    verify(data).getListingPriceInfo();
    verify(data).setListingPriceInfo(Mockito.<VMSPricingDTO.ListingPriceInfo>any());
  }

  /** Method under test: {@link VMSPackVariantDataProcessor#process(VMSPricingDTO)} */
  @Test
  void testProcess2() {
    PackVariant.PackVariantBuilder styleJioCodeResult =
        PackVariant.builder().id("42").packJioCode("Pack Jio Code").styleJioCode("Style Jio Code");
    when(packVariantRepository.save(Mockito.<PackVariant>any()))
        .thenReturn(styleJioCodeResult.variantJioCode(new ArrayList<>()).build());
    Optional<PackVariant> emptyResult = Optional.empty();
    when(packVariantRepository.findByPackJioCode(Mockito.<String>any())).thenReturn(emptyResult);

    VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory inventory =
        new VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory();
    inventory.setFulfillmentTypeOfSeller("Fulfillment Type Of Seller");
    inventory.setJiooCode("Jioo Code");
    inventory.setPrice(new ArrayList<>());
    inventory.setProductCode("productCode");
    inventory.setSellerPackVariantPrices(new ArrayList<>());

    VMSPricingDTO.ListingPriceInfo.ListingBody body =
        new VMSPricingDTO.ListingPriceInfo.ListingBody();
    body.setInventory(inventory);
    body.setInventoryChanged(true);
    body.setPriceChanged(true);

    VMSPricingDTO.ListingPriceInfo.ListingHeader header =
        new VMSPricingDTO.ListingPriceInfo.ListingHeader();
    header.setRequestId("42");

    VMSPricingDTO.ListingPriceInfo listingPriceInfo = new VMSPricingDTO.ListingPriceInfo();
    listingPriceInfo.setBody(body);
    listingPriceInfo.setHeader(header);

    VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory.ListingPrice.PricingGroup
        pricingGroup =
            new VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory.ListingPrice
                .PricingGroup();
    pricingGroup.setGroupId("42");
    pricingGroup.setLocations(new ArrayList<>());

    VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory.ListingPrice price =
        new VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory.ListingPrice();
    price.setDiscountTypeCode("3");
    price.setDiscountValue(10.0d);
    price.setEndDate("2020-03-01");
    price.setIsOpted(true);
    price.setPrice(10.0d);
    price.setPriceType("ListPrice");
    price.setPricingGroup(pricingGroup);
    price.setStartDate("2020-03-01");

    VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory.SellerPackVariantPrices
        sellerPackVariantPrices =
            new VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory
                .SellerPackVariantPrices();
    sellerPackVariantPrices.setFulfillmentTypeOfSeller("Fulfillment Type Of Seller");
    sellerPackVariantPrices.setJiooCode("Jioo Code");
    sellerPackVariantPrices.setPrice(Collections.singletonList(price));
    sellerPackVariantPrices.setProductCode("productCode");

    ArrayList<VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory.SellerPackVariantPrices>
        sellerPackVariantPrices2 = new ArrayList<>();
    sellerPackVariantPrices2.add(sellerPackVariantPrices);

    VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory inventory2 =
        new VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory();
    inventory2.setFulfillmentTypeOfSeller("Fulfillment Type Of Seller");
    inventory2.setJiooCode("Jioo Code");
    inventory2.setPrice(new ArrayList<>());
    inventory2.setProductCode("productCode");
    inventory2.setSellerPackVariantPrices(sellerPackVariantPrices2);

    VMSPricingDTO.ListingPriceInfo.ListingBody body2 =
        new VMSPricingDTO.ListingPriceInfo.ListingBody();
    body2.setInventory(inventory2);
    body2.setInventoryChanged(true);
    body2.setPriceChanged(true);

    VMSPricingDTO.ListingPriceInfo.ListingHeader header2 =
        new VMSPricingDTO.ListingPriceInfo.ListingHeader();
    header2.setRequestId("42");

    VMSPricingDTO.ListingPriceInfo listingPriceInfo2 = new VMSPricingDTO.ListingPriceInfo();
    listingPriceInfo2.setBody(body2);
    listingPriceInfo2.setHeader(header2);
    VMSPricingDTO data = mock(VMSPricingDTO.class);
    when(data.getListingPriceInfo()).thenReturn(listingPriceInfo2);
    doNothing().when(data).setListingPriceInfo(Mockito.<VMSPricingDTO.ListingPriceInfo>any());
    data.setListingPriceInfo(listingPriceInfo);
    vMSPackVariantDataProcessor.process(data);
    verify(packVariantRepository).save(Mockito.<PackVariant>any());
    verify(packVariantRepository).findByPackJioCode(Mockito.<String>any());
    verify(data).getListingPriceInfo();
    verify(data).setListingPriceInfo(Mockito.<VMSPricingDTO.ListingPriceInfo>any());
  }
}
