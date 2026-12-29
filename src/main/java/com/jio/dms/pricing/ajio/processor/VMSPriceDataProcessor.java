package com.jio.dms.pricing.ajio.processor;

import com.fynd.dms.entity.Tenant;
import com.fynd.dms.repository.TenantRepository;
import com.jio.dms.pricing.ajio.dispatcher.AjioFyndSearchDispatcher;
import com.jio.dms.pricing.ajio.model.VMSPricingDTO;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.enums.JioCodeType;
import com.jio.dms.pricing.platform.enums.PricingType;
import com.jio.dms.pricing.platform.enums.ProductType;
import com.jio.dms.pricing.platform.enums.TDType;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.processor.Processor;
import com.jio.dms.pricing.platform.repository.ProductPriceRepository;
import com.jio.dms.pricing.platform.repository.PromotionalTradeDiscountRepository;
import com.jio.dms.pricing.platform.repository.model.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Component("vmsPriceDataProcessor")
@RequiredArgsConstructor
@Slf4j
public class VMSPriceDataProcessor implements Processor<VMSPricingDTO> {

  private static final Logger logger = LoggerFactory.getLogger(AjioFyndSearchDispatcher.class.getName());
  private final PromotionalTradeDiscountRepository promotionalTradeDiscountRepository;
  private final TenantRepository tenantRepository;
  private final ProductPriceRepository productPriceRepository;

  @Override
  public void process(VMSPricingDTO data) {
    if (data == null) {
      return;
    }

    logger.atInfo()
        .addKeyValue("payload", data)
        .log("PRICE FEED processing : Received price for ajio");

    VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory packInventory =
        data.getListingPriceInfo().getBody().getInventory();
    String packJioocode = packInventory.getJiooCode();
    boolean isRRLEntity = data.getListingPriceInfo().getBody().isRRLEntity();
    Tenant tenant = tenantRepository.findByTenantName(CommonConstant.AJIO_B2B);
    processWSP(packInventory, packJioocode, tenant, isRRLEntity);
    processTradeDiscount(packInventory, packJioocode, tenant);
  }

  private void processWSP(
      VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory packInventory,
      String packJioocode,
      Tenant tenant, boolean isRRLEntity) {
    List<ProductPrice> productPrices = new ArrayList<>();
    buildProductPrices(
        packInventory.getPrice(), ProductType.PACK, tenant, packJioocode, productPrices, isRRLEntity);
    for (VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory.SellerPackVariantPrices
        variant : packInventory.getSellerPackVariantPrices()) {
      buildProductPrices(
          variant.getPrice(), ProductType.VARIANT, tenant, variant.getJiooCode(), productPrices, isRRLEntity);
    }
    Map<String, List<ProductPrice>> existingProductPrices =
        productPriceRepository
            .findAllByJioCodeIn(productPrices.stream().map(ProductPrice::getJioCode).toList())
            .stream()
            .collect(Collectors.groupingBy(ProductPrice::getJioCode));
    if (!CollectionUtils.isEmpty(existingProductPrices)) {
      productPrices.forEach(
          price -> {
            if (existingProductPrices.get(price.getJioCode()) != null) {
              price.setId(existingProductPrices.get(price.getJioCode()).get(0).getId());
              price.setRrlEntity(isRRLEntity);
            }
          }
      );
    }
    productPriceRepository.saveAll(productPrices);
  }

  private void buildProductPrices(
      List<VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory.ListingPrice> priceList,
      ProductType productType,
      Tenant tenant,
      String jiocode,
      List<ProductPrice> productPrices, boolean isRRLEntity) {
    Map<String, List<VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory.ListingPrice>>
        variantPriceMap =
        priceList
            .stream()
            .collect(
                Collectors.groupingBy(
                    VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory.ListingPrice
                        ::getPriceType));
    ProductPrice productPrice =
        ProductPrice.builder().jioCode(jiocode).productType(productType).tenant(tenant).rrlEntity(isRRLEntity).build();
    if (!CollectionUtils.isEmpty(variantPriceMap)) {
      if (variantPriceMap.containsKey(PricingType.getPromotionType(PricingType.LIST_PRICE))) {
        productPrice.setWspListPrice(
            variantPriceMap
                .get(PricingType.getPromotionType(PricingType.LIST_PRICE))
                .get(0)
                .getPrice());
      }
      if (variantPriceMap.containsKey(PricingType.getPromotionType(PricingType.MRP_PRICE))) {
        productPrice.setMrp(
            variantPriceMap
                .get(PricingType.getPromotionType(PricingType.MRP_PRICE))
                .get(0)
                .getPrice());
      } else {
        productPrice.setMrp(0.0);
      }
    }
    productPrices.add(productPrice);
  }

  private void processTradeDiscount(
      VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory packInventory,
      String packJioocode,
      Tenant tenant) {
    try {
      PromotionalTradeDiscount promotionalTradeDiscount = addPackTD(packInventory, packJioocode);
      addVariantTD(packInventory, packJioocode, promotionalTradeDiscount);
    } catch (Exception e) {
      logger.atError()
          .addKeyValue("packJioCode", packJioocode)
          .log("Exception saving trade discount for jioCode", e);
    }
  }

  @NotNull
  private PromotionalTradeDiscount addPackTD(VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory packInventory, String packJioocode) throws OperationFailedException {
    try {
      Optional<PromotionalTradeDiscount> optionalPromotionalTradeDiscount = promotionalTradeDiscountRepository.findByJioCode(packJioocode);
      PromotionalTradeDiscount promotionalTradeDiscount = PromotionalTradeDiscount.builder().jioCode(packJioocode).jioCodeType(JioCodeType.PACK).packs(List.of(TdPacks.builder().packJioCode(packJioocode).tds(TradeDiscount.builder().build()).build())).build();
      List<TdPacks> tdPacks = promotionalTradeDiscount.getPacks();
      TradeDiscount tradeDiscount = TradeDiscount.builder().tradeDiscounts(new ArrayList<>()).build();
      if (optionalPromotionalTradeDiscount.isPresent()) {
        promotionalTradeDiscount = optionalPromotionalTradeDiscount.get();
        tdPacks = promotionalTradeDiscount.getPacks();
      }
      if (tdPacks.isEmpty()) {
        tdPacks.add(TdPacks.builder().packJioCode(packJioocode).tds(TradeDiscount.builder().build()).build());
      }

      packInventory.getPrice().stream().filter(
              price -> price.getPriceType().equalsIgnoreCase(PricingType.getPromotionType(PricingType.PROMOTION_PRICE)))
          .forEach(
              price -> {
                Set<String> states = new HashSet<>();
                if (price.getPricingGroup() != null) {
                  if (!CollectionUtils.isEmpty(price.getPricingGroup().getLocations())) {
                    //fetch states
                    states = price.getPricingGroup().getLocations().stream()
                        .map(
                            VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory
                                .ListingPrice.PricingGroup.Location::getStateCode).collect(Collectors.toSet());
                  }
                }
                // create the TD value
                TDValue tdValue = TDValue.builder().value(price.getDiscountValue()).states(states).type(CollectionUtils.isEmpty(states) ? TDType.GLOBAL : TDType.LOCAL).build();
                List<TDValue> tdValueList = tradeDiscount.getTradeDiscounts();
                // add the TD value in the list
                tdValueList.add(tdValue);
                DateTimeFormatter dateTimeFormatter =
                    DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");
                tradeDiscount.setStartDate(LocalDateTime.parse(price.getStartDate(), dateTimeFormatter).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
                tradeDiscount.setEndDate(LocalDateTime.parse(price.getEndDate(), dateTimeFormatter).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
                tradeDiscount.setTradeDiscounts(tdValueList);
              });
      if (!tradeDiscount.getTradeDiscounts().isEmpty())
        tdPacks.stream().findFirst().get().setTds(tradeDiscount);
      promotionalTradeDiscountRepository.save(promotionalTradeDiscount);
      return promotionalTradeDiscount;
    } catch (Exception e) {
      logger.atError().addKeyValue("packJioCode", packJioocode)
          .log("Exception saving trade discount for jioCode", e);
      throw new OperationFailedException("Exception saving trade discount for jioCode: " + packJioocode, e);
    }
  }

  private void addVariantTD(VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory packInventory, String packJioocode, PromotionalTradeDiscount promotionalTradeDiscount) throws OperationFailedException {
    try {
      for (VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory.SellerPackVariantPrices variantPrices : packInventory.getSellerPackVariantPrices()) {

        Optional<PromotionalTradeDiscount> optionaltd = promotionalTradeDiscountRepository.findByJioCode(variantPrices.getJiooCode());
        PromotionalTradeDiscount variantTD = PromotionalTradeDiscount.builder().jioCode(variantPrices.getJiooCode()).jioCodeType(JioCodeType.VARIANT).packs(List.of(TdPacks.builder().packJioCode(packJioocode).tds(TradeDiscount.builder().build()).build())).build();
        if (optionaltd.isPresent())
          variantTD = optionaltd.get();
        List<TdPacks> variantTdPacks = variantTD.getPacks();

        if (variantTdPacks.stream().filter(pack -> packJioocode.equals(pack.getPackJioCode())).findFirst().isEmpty())
          variantTdPacks.add(TdPacks.builder().packJioCode(packJioocode).tds(TradeDiscount.builder().tradeDiscounts(new ArrayList<TDValue>()).build()).build());
        TdPacks variantPackJioCodeTD = variantTdPacks.stream().filter(pack -> packJioocode.equals(pack.getPackJioCode())).findFirst().get();
        TradeDiscount td = TradeDiscount.builder().build();
        TradeDiscount packTD = promotionalTradeDiscount.getPacks().get(0).getTds();
        List<TDValue> variantTdValueList = new ArrayList<>();
        if (packTD != null && packTD.getTradeDiscounts() != null) {
          for (TDValue tdValue : packTD.getTradeDiscounts()) {
            TDValue variantTdValue = TDValue.builder().type(tdValue.getType()).value(tdValue.getValue()).states(tdValue.getStates()).build();
            variantTdValueList.add(variantTdValue);
          }
        }
        td.setStartDate(packTD.getStartDate());
        td.setEndDate(packTD.getEndDate());
        td.setTradeDiscounts(variantTdValueList); // variant TD list for a pack will always be replaced.
        variantPackJioCodeTD.setTds(td);
        promotionalTradeDiscountRepository.save(variantTD);

      }
    } catch (Exception e) {
      logger.atError()
          .addKeyValue("packJioCode", packJioocode)
          .log("Exception saving trade discount of variant for jioCode");
      throw new OperationFailedException("Exception saving trade discount of variant for jioCode: " + packJioocode, e);
    }
  }
}
  

