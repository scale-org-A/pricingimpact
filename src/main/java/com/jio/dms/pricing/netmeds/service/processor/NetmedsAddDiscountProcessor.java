package com.jio.dms.pricing.netmeds.service.processor;

import com.jio.dms.pricing.netmeds.dto.DataDto;
import com.jio.dms.pricing.netmeds.dto.SellingPriceDto;
import com.jio.dms.pricing.platform.repository.AdditionalDiscountRepository;
import com.jio.dms.pricing.platform.repository.ItemDetailsRepository;
import com.jio.dms.pricing.platform.repository.PrecomputedItemPricesRepository;
import com.jio.dms.pricing.platform.repository.model.AdditionalDiscount;
import com.jio.dms.pricing.platform.repository.model.ItemDetails;
import com.jio.dms.pricing.platform.repository.model.PrecomputedItemPrices;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class NetmedsAddDiscountProcessor {

    private static final Logger logger = LoggerFactory.getLogger(NetmedsAddDiscountProcessor.class.getName());
    @Autowired
    private AdditionalDiscountRepository additionalDiscountRepository;

    @Autowired
    private ItemDetailsRepository itemDetailsRepository;

    @Autowired
    private PrecomputedItemPricesRepository precomputedItemPricesRepository;

    public PrecomputedItemPrices processRuleForApplicableItemCode(String itemCode) {
        logger.atInfo()
            .addKeyValue("itemCode", itemCode)
              .log("Processing rule for additional discount");
        try {
            Optional<ItemDetails> item = itemDetailsRepository.findFirstByItemCode(itemCode);
            if (item.isEmpty()) {
                logger.atError()
                    .addKeyValue("itemCode", itemCode)
                    .log("No such item exists");
                return null;
            }
            ItemDetails itemDetails = item.get();
            String[] ic = {itemDetails.getItemCode()};
            String[] bId = {itemDetails.getBrandId()};
            List<AdditionalDiscount> additionalDiscountsList = additionalDiscountRepository.
                    findByItemCodeOrBrandId(ic, bId, System.currentTimeMillis());
            if (additionalDiscountsList.isEmpty()) {
                logger.atError()
                    .addKeyValue("itemCode", item)
                      .log("No rules match the item. Hence, not computing prices");
                return null;
            }
            return calculateApplicableAdditionalDiscount(itemDetails, additionalDiscountsList);
        } catch (Exception e) {
            logger.atError()
                .addKeyValue("itemCode", itemCode)
                  .log("Error while processRuleForApplicableItemCode", e);
            return null;
        }
    }

    private PrecomputedItemPrices calculateApplicableAdditionalDiscount(ItemDetails itemDetails, List<AdditionalDiscount> additionalDiscountsList) {
        logger.atInfo()
            .addKeyValue("itemCode", itemDetails.getItemCode())
              .log("Calculating additional discount");
        PrecomputedItemPrices existingPrice = null;
        try {
            Optional<PrecomputedItemPrices> precomputedDataDtoForItem = precomputedItemPricesRepository.findFirstByItemCode(itemDetails.getItemCode());
            existingPrice = precomputedDataDtoForItem.orElseGet(() -> PrecomputedItemPrices.builder().build());
            List<SellingPriceDto> dtoList = new ArrayList<>();
            if (existingPrice.getData() != null)
                dtoList.addAll(existingPrice.getData().getAddDiscount());
            List<SellingPriceDto> adDiscounts = new ArrayList<>();
            for (AdditionalDiscount ad : additionalDiscountsList) {
                if (existingPrice.getData() != null && !existingPrice.getData().getAddDiscount().isEmpty()) {
                    boolean existingObject = false;
                    for (SellingPriceDto data : dtoList) {
                        if (data.getDiscount().equals(ad.getDiscount())) {
                            if (data.getCohortType().equalsIgnoreCase(ad.getAssignment())) {
                                if (data.getStartDate().equals(ad.getStartDate()) && data.getEndDate().equals(ad.getEndDate())) {
                                    if (!existingCohort(data.getCohortValue(), ad.getAssignmentValues())) {
                                        existingObject = true;
                                        List<String> cv = data.getCohortValue();
                                        for (String a : ad.getAssignmentValues()) {
                                            if (!cv.contains(a))
                                                cv.add(a);
                                        }
                                    } else
                                        existingObject = true;
                                }
                            }
                        }
                    }
                    if (!existingObject)
                        adDiscounts.add(SellingPriceDto.builder().startDate(ad.getStartDate()).endDate(ad.getEndDate())
                                .discount(ad.getDiscount()).cohortType(ad.getAssignment()).cohortValue(ad.getAssignmentValues())
                                .createdDate(System.currentTimeMillis()).build());
                } else
                    adDiscounts.add(SellingPriceDto.builder().startDate(ad.getStartDate()).endDate(ad.getEndDate())
                            .discount(ad.getDiscount()).cohortType(ad.getAssignment()).cohortValue(ad.getAssignmentValues())
                            .createdDate(System.currentTimeMillis()).build());
            }
            List<SellingPriceDto> finalList = new ArrayList<>();
            if (existingPrice.getData() != null && !existingPrice.getData().getAddDiscount().isEmpty())
                finalList.addAll(existingPrice.getData().getAddDiscount());
            finalList.addAll(adDiscounts);
            existingPrice.setItemCode(itemDetails.getItemCode());
            existingPrice.setData(DataDto.builder().addDiscount(finalList)
                    .mrp(itemDetails.getMrp()).ptr(itemDetails.getPtr()).build());
            existingPrice.setPushedAt(System.currentTimeMillis());
        } catch (Exception e) {
            logger.atError()
                .addKeyValue("itemCode", itemDetails.getItemCode())
                  .log("Error while calculateApplicableAdditionalDiscount", e);
            e.printStackTrace();
        }
        return existingPrice;
    }

    public void saveAdditionalDiscountToDb(PrecomputedItemPrices prices) {
        logger.atInfo()
            .addKeyValue("itemCode", prices.getItemCode())
              .log("Saving additional discount");
        precomputedItemPricesRepository.save(prices);
    }

    private boolean existingCohort(List<String> cv, List<String> av) {
        for (String a : av) {
            if (!cv.contains(a))
                return false;
        }
        return true;
    }

}
