package com.jio.dms.pricing.netmeds.service.processor;

import com.jio.dms.pricing.netmeds.dto.DataDto;
import com.jio.dms.pricing.netmeds.dto.SellingPriceDto;
import com.jio.dms.pricing.platform.repository.BaseDiscountRepository;
import com.jio.dms.pricing.platform.repository.ItemDetailsRepository;
import com.jio.dms.pricing.platform.repository.PrecomputedItemPricesRepository;
import com.jio.dms.pricing.platform.repository.dto.ScheduleDTO;
import com.jio.dms.pricing.platform.repository.model.BaseDiscount;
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
public class NetmedsBaseDiscountProcessor {
  private static final Logger logger = LoggerFactory.getLogger(NetmedsAddDiscountProcessor.class.getName());

  @Autowired
  private BaseDiscountRepository baseDiscountRepository;

  @Autowired
  private ItemDetailsRepository itemDetailsRepository;

  @Autowired
  private PrecomputedItemPricesRepository precomputedItemPricesRepository;

  public PrecomputedItemPrices process(String itemCode) {
    logger.atInfo()
        .addKeyValue("itemCode", itemCode)
          .log("Processing rule for base discount");

    try {
      Optional<ItemDetails> item = itemDetailsRepository.findFirstByItemCode(itemCode);
      if (item.isEmpty()) {
        logger.atError().addKeyValue("itemCode", itemCode).log("No such item exists");
        return null;
      }

      ItemDetails itemDetails = item.get();

      List<BaseDiscount> baseDiscountRules = baseDiscountRepository.findBySchedulesScheduleAndStartDateLessThanAndEndDateGreaterThan(
              itemDetails.getSchedule(), System.currentTimeMillis(), System.currentTimeMillis()
      );

      if (baseDiscountRules.isEmpty()) {
        logger.atError()
          .addKeyValue("itemCode", itemCode)
          .log("No rules match the item. Hence, not computing price");
        return null;
      }

      List<SellingPriceDto> sellingPrices = new ArrayList<>();

      for (BaseDiscount baseDiscount: baseDiscountRules) {
        sellingPrices.add(computeBaseDiscount(baseDiscount, itemDetails));
      }

      Optional<PrecomputedItemPrices> price = precomputedItemPricesRepository.findFirstByItemCode(itemDetails.getItemCode());

      if(price.isPresent()) {
        price.get().setPushedAt(System.currentTimeMillis());
        DataDto data = price.get().getData();

        data.setBaseDiscount(sellingPrices);

        return price.get();
      }

      return PrecomputedItemPrices.builder().data(
              DataDto.builder().baseDiscount(sellingPrices).build()
      ).itemCode(itemCode).pushedAt(System.currentTimeMillis()).build();


    } catch (Exception e) {
      logger.atError()
          .addKeyValue("itemCode", itemCode)
            .log("Error while processing base discount", e);

      return null;
    }
  }

  private SellingPriceDto computeBaseDiscount(BaseDiscount discountRule, ItemDetails item) {
    logger.atInfo()
        .addKeyValue("itemCode", item.getItemCode())
          .log("Calculating base discount");
    SellingPriceDto sellingPriceDto = SellingPriceDto.
            builder()
            .cohortType(discountRule.getAssignment())
            .cohortValue(discountRule.getAssignmentValues())
            .startDate(discountRule.getStartDate())
            .endDate(discountRule.getEndDate())
            .createdDate(System.currentTimeMillis())
            .build();
    if (item.isDpcoStatus()) {
      sellingPriceDto.setDiscount(discountRule.getDpco());

      return sellingPriceDto;
    }

    sellingPriceDto.setDiscount(getMatchingScheduleDiscount(discountRule, item.getSchedule()));

    return sellingPriceDto;
  }

  private Double getMatchingScheduleDiscount(BaseDiscount baseDiscountRule, String itemSchedule) {
    List<ScheduleDTO> schedules = baseDiscountRule.getSchedules();

   Optional<ScheduleDTO> matchingSchedule = schedules.stream()
           .filter(schedule -> schedule.schedule.equalsIgnoreCase(itemSchedule))
           .findFirst();

   if(matchingSchedule.isPresent()) {
     return matchingSchedule.get().getDiscount();
   }

   logger.atError()
       .addKeyValue("itemSchedule", itemSchedule)
       .addKeyValue("baseDiscountRule", baseDiscountRule)
       .log("No matching schedule found for schedule in rules");

   return 0.0;
  }

}
