package com.jio.dms.pricing.ajio.processor;

import static org.mockito.Mockito.*;

import com.fynd.dms.entity.Tenant;
import com.fynd.dms.repository.TenantRepository;
import com.jio.dms.pricing.ajio.model.VMSPricingDTO;
import com.jio.dms.pricing.platform.repository.ProductPriceRepository;
import com.jio.dms.pricing.platform.repository.PromotionalTradeDiscountRepository;
import com.jio.dms.pricing.platform.repository.model.ProductPrice;
import com.jio.dms.pricing.platform.repository.model.PromotionalTradeDiscount;
import com.mongodb.BasicDBObject;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ContextConfiguration(classes = {VMSPriceDataProcessor.class})
@ExtendWith(SpringExtension.class)
class VMSPriceDataProcessorTest {
  @MockBean private ProductPriceRepository productPriceRepository;

  @MockBean private PromotionalTradeDiscountRepository promotionalTradeDiscountRepository;

  @MockBean private TenantRepository tenantRepository;

  @Autowired private VMSPriceDataProcessor vMSPriceDataProcessor;

  /** Method under test: {@link VMSPriceDataProcessor#process(VMSPricingDTO)} */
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
    PromotionalTradeDiscount.PromotionalTradeDiscountBuilder tenantResult =
        PromotionalTradeDiscount.builder().id("42").jioCode("Jio Code").tenant(tenant);
//    PromotionalTradeDiscount buildResult = tenantResult.tradeDiscounts(new ArrayList<>()).build();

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
    PromotionalTradeDiscount.PromotionalTradeDiscountBuilder tenantResult2 =
        PromotionalTradeDiscount.builder().id("42").jioCode("Jio Code").tenant(tenant2);
//    Optional<PromotionalTradeDiscount> ofResult =
//        Optional.of(tenantResult2.tradeDiscounts(new ArrayList<>()).build());
//    when(promotionalTradeDiscountRepository.save(Mockito.<PromotionalTradeDiscount>any()))
//        .thenReturn(buildResult);
//    when(promotionalTradeDiscountRepository.findByJioCode(Mockito.<String>any()))
//        .thenReturn(ofResult);

    Tenant tenant3 = new Tenant();
    tenant3.setAdminEmailId("42");
    tenant3.setAdminMobile("Admin Mobile");
    tenant3.setAdminName("Admin Name");
    tenant3.setCreatedAt(
        Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
    tenant3.setCreatedBy("Jan 1, 2020 8:00am GMT+0100");
    tenant3.setDmsThemeMap(new BasicDBObject());
    tenant3.setId("42");
    tenant3.setMeta("Meta");
    tenant3.setTenantName("Tenant Name");
    tenant3.setUpdatedAt(
        Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
    tenant3.setUpdatedBy("2020-03-01");
    when(tenantRepository.findByTenantName(Mockito.<String>any())).thenReturn(tenant3);
    when(productPriceRepository.findAllByJioCodeIn(Mockito.<List<String>>any()))
        .thenReturn(new ArrayList<>());
    when(productPriceRepository.saveAll(Mockito.<Iterable<ProductPrice>>any()))
        .thenReturn(new ArrayList<>());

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

    VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory.ListingPrice listingPrice =
        new VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory.ListingPrice();
    listingPrice.setDiscountTypeCode("3");
    listingPrice.setDiscountValue(10.0d);
    listingPrice.setEndDate("2020-03-01");
    listingPrice.setIsOpted(true);
    listingPrice.setPrice(10.0d);
    listingPrice.setPriceType("Price Type");
    listingPrice.setPricingGroup(pricingGroup);
    listingPrice.setStartDate("2020-03-01");

    ArrayList<VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory.ListingPrice> price =
        new ArrayList<>();
    price.add(listingPrice);

    VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory inventory2 =
        new VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory();
    inventory2.setFulfillmentTypeOfSeller("Fulfillment Type Of Seller");
    inventory2.setJiooCode("Jioo Code");
    inventory2.setPrice(price);
    inventory2.setProductCode("productCode");
    inventory2.setSellerPackVariantPrices(new ArrayList<>());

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
    vMSPriceDataProcessor.process(data);
    verify(promotionalTradeDiscountRepository).save(Mockito.<PromotionalTradeDiscount>any());
    verify(promotionalTradeDiscountRepository).findByJioCode(Mockito.<String>any());
    verify(tenantRepository).findByTenantName(Mockito.<String>any());
    verify(productPriceRepository).findAllByJioCodeIn(Mockito.<List<String>>any());
    verify(productPriceRepository).saveAll(Mockito.<Iterable<ProductPrice>>any());
    verify(data, atLeastOnce()).getListingPriceInfo();
    verify(data).setListingPriceInfo(Mockito.<VMSPricingDTO.ListingPriceInfo>any());
  }
}
