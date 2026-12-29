package com.jio.dms.pricing.ajio.processor;

import com.jio.dms.pricing.ajio.dispatcher.AjioFyndSearchDispatcher;
import com.jio.dms.pricing.ajio.model.TradeDiscountDTO;
import com.jio.dms.pricing.ajio.util.PriceUtil;
import com.jio.dms.pricing.platform.processor.Processor;
import com.jio.dms.pricing.platform.repository.dto.SellingPriceDTO;
import com.jio.dms.pricing.platform.repository.model.TDValue;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.SerializationUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Set;
import java.util.stream.Collectors;

@Component("tradeDiscountProcessor")
@RequiredArgsConstructor
@Slf4j
public class TradeDiscountProcessor implements Processor<TradeDiscountDTO> {
    private final PriceUtil priceUtil;

    private static final Logger logger = LoggerFactory.getLogger(TradeDiscountProcessor.class.getName());

    @Override
    public void process(TradeDiscountDTO data) {
        computeTradeDiscount(
                data.getStateCodes(),
                data.getSellingPriceDTOS(),
                data.getBaseTradeDiscount(),
                data.getProcessedStates(),
                data.getSellingPriceDTO(),
                data.getDiscount(), data.getMrp(),
                data.getPackJioCode());
    }

    void computeTradeDiscount(
            Set<String> stateCodes,
            Set<SellingPriceDTO> sellingPriceDTOS,
            Double baseTradeDiscount,
            Set<String> processedStates,
            SellingPriceDTO sellingPriceDTO,
            TDValue discount, Double mrp, String packJioCode) {
        Set<String> tradeDiscountStates = discount.getStates();
        Double discountValue = discount.getValue();
        logger.atInfo().log("Computing trade discount with value " + discountValue);
        if (!CollectionUtils.isEmpty(sellingPriceDTO.getState())) {
            logger.atInfo().log("States are present for TD");
            if (sellingPriceDTO.getState().containsAll(tradeDiscountStates)) {
                computeForSameRuleAndTradeDiscountStates(
                        sellingPriceDTOS, processedStates, sellingPriceDTO, tradeDiscountStates, discountValue, mrp, packJioCode);
            } else if (sellingPriceDTO.getState().stream().anyMatch(tradeDiscountStates::contains)) {
                computeForAnySameStatesForRuleAndTradeDiscounts(
                        sellingPriceDTOS,
                        baseTradeDiscount,
                        processedStates,
                        sellingPriceDTO,
                        tradeDiscountStates,
                        discountValue, mrp, packJioCode);
            } else {
                computeForDifferentRuleAndTradeDiscountStates(
                        stateCodes,
                        sellingPriceDTOS,
                        baseTradeDiscount,
                        processedStates,
                        sellingPriceDTO,
                        tradeDiscountStates,
                        discountValue, mrp, packJioCode);
            }
        } else {
            logger.atInfo().log("States are not present for trade discount. Computing national level");
            computeForNationalAndServLevel(
                    stateCodes,
                    sellingPriceDTOS,
                    baseTradeDiscount,
                    processedStates,
                    sellingPriceDTO,
                    tradeDiscountStates,
                    discountValue, mrp, packJioCode);
        }
    }

    private void computeForDifferentRuleAndTradeDiscountStates(
            Set<String> stateCodes,
            Set<SellingPriceDTO> sellingPriceDTOS,
            Double baseTradeDiscount,
            Set<String> processedStates,
            SellingPriceDTO sellingPriceDTO,
            Set<String> tradeDiscountStates,
            Double discountValue, Double mrp, String packJioCode) {
        SellingPriceDTO copyForSellingPriceDTOStates = SerializationUtils.clone(sellingPriceDTO);
        priceUtil.buildSellingPriceDTO(
                copyForSellingPriceDTOStates,
                sellingPriceDTOS,
                baseTradeDiscount,
                sellingPriceDTO.getState(),
                sellingPriceDTO.getRevisedWsp(), mrp, packJioCode);
        processedStates.addAll(sellingPriceDTO.getState());

//    SellingPriceDTO copyForTradeDiscountStates = SerializationUtils.clone(sellingPriceDTO);
//    copyForTradeDiscountStates.setMarkUpMarkDown(0.0);
//    copyForTradeDiscountStates.setRevisedWsp(sellingPriceDTO.getWsp());
//    priceUtil.buildSellingPriceDTO(
//        copyForTradeDiscountStates,
//        sellingPriceDTOS,
//        discountValue,
//        tradeDiscountStates,
//        sellingPriceDTO.getWsp(), mrp);
//    processedStates.addAll(tradeDiscountStates);
    }

    private void computeForNationalAndServLevel(
            Set<String> stateCodes,
            Set<SellingPriceDTO> sellingPriceDTOS,
            Double baseTradeDiscount,
            Set<String> processedStates,
            SellingPriceDTO sellingPriceDTO,
            Set<String> tradeDiscountStates,
            Double discountValue, Double mrp, String packJioCode) {
        SellingPriceDTO copyForTradeDiscountStates = SerializationUtils.clone(sellingPriceDTO);
        priceUtil.buildSellingPriceDTO(
                copyForTradeDiscountStates,
                sellingPriceDTOS,
                discountValue,
                tradeDiscountStates,
                sellingPriceDTO.getRevisedWsp(), mrp, packJioCode);
        processedStates.addAll(tradeDiscountStates);
    }

    private void computeForAnySameStatesForRuleAndTradeDiscounts(
            Set<SellingPriceDTO> sellingPriceDTOS,
            Double baseTradeDiscount,
            Set<String> processedStates,
            SellingPriceDTO sellingPriceDTO,
            Set<String> tradeDiscountStates,
            Double discountValue, Double mrp, String packJioCode) {
        Set<String> statesWithCurrentTd =
                sellingPriceDTO
                        .getState()
                        .stream()
                        .filter(tradeDiscountStates::contains)
                        .collect(Collectors.toSet());
        priceUtil.buildSellingPriceDTO(
                sellingPriceDTO,
                sellingPriceDTOS,
                discountValue,
                statesWithCurrentTd,
                sellingPriceDTO.getRevisedWsp(), mrp,packJioCode);
        processedStates.addAll(statesWithCurrentTd);
    }

    private void computeForSameRuleAndTradeDiscountStates(
            Set<SellingPriceDTO> sellingPriceDTOS,
            Set<String> processedStates,
            SellingPriceDTO sellingPriceDTO,
            Set<String> tradeDiscountStates,
            Double discountValue, Double mrp, String packJioCode) {
        priceUtil.buildSellingPriceDTO(
                sellingPriceDTO,
                sellingPriceDTOS,
                discountValue,
                tradeDiscountStates,
                sellingPriceDTO.getRevisedWsp(), mrp, packJioCode);
        processedStates.addAll(tradeDiscountStates);
    }
}
