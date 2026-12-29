package com.jio.dms.pricing.ajio.processor;

import com.jio.dms.pricing.ajio.dispatcher.AjioFyndSearchDispatcher;
import com.jio.dms.pricing.ajio.model.VMSPricingDTO;
import com.jio.dms.pricing.ajio.model.VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory;
import com.jio.dms.pricing.ajio.model.VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory.SellerPackVariantPrices;
import com.jio.dms.pricing.ajio.repository.PackVariantRepository;
import com.jio.dms.pricing.ajio.repository.model.PackVariant;
import com.jio.dms.pricing.platform.enums.PricingType;
import com.jio.dms.pricing.platform.processor.Processor;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component("vmsPackVariantDataProcessor")
@RequiredArgsConstructor
public class VMSPackVariantDataProcessor implements Processor<VMSPricingDTO> {

  private final PackVariantRepository packVariantRepository;

  private static final Logger logger = LoggerFactory.getLogger(AjioFyndSearchDispatcher.class.getName());

  @Override
  public void process(VMSPricingDTO data) {
    if (data == null) {
      return;
    }
    ListingInventory packInventory = data.getListingPriceInfo().getBody().getInventory();
    String packJioocode = packInventory.getJiooCode();
    processPackStyleVariant(packInventory, packJioocode);
  }

  private void processPackStyleVariant(ListingInventory packInventory, String packJioocode) {
    List<String> variantJiooCodes = new ArrayList<>();
    SellerPackVariantPrices style = packInventory.getSellerPackVariantPrices().get(0);
    for (SellerPackVariantPrices variant : packInventory.getSellerPackVariantPrices()) {
      variantJiooCodes.add(variant.getJiooCode());
      List<ListingInventory.ListingPrice> variantPrice =
          variant
              .getPrice()
              .stream()
              .filter(
                  x ->
                      x.getPriceType()
                          .equalsIgnoreCase(PricingType.getPromotionType(PricingType.LIST_PRICE)))
              .toList();
      List<ListingInventory.ListingPrice> stylePrice =
          style
              .getPrice()
              .stream()
              .filter(
                  x ->
                      x.getPriceType()
                          .equalsIgnoreCase(PricingType.getPromotionType(PricingType.LIST_PRICE)))
              .toList();
      if (variantPrice.get(0).getPrice() < stylePrice.get(0).getPrice()) {
        style = variant;
      }
    }
    Optional<PackVariant> existingPack = packVariantRepository.findByPackJioCode(packJioocode);
    PackVariant packVariant =
        PackVariant.builder()
            .packJioCode(packJioocode)
            .variantJioCode(variantJiooCodes)
            .styleJioCode(style.getJiooCode())
            .build();
    existingPack.ifPresent(variant -> packVariant.setId(variant.getId()));
    packVariantRepository.save(packVariant);
  }
}
