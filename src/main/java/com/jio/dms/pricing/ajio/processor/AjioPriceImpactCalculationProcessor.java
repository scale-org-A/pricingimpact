package com.jio.dms.pricing.ajio.processor;

import com.jio.dms.pricing.ajio.util.PriceUtil;
import com.jio.dms.pricing.ajio.util.TaxUtil;
import com.jio.dms.pricing.platform.enums.AuditJioCodeState;
import com.jio.dms.pricing.platform.enums.JioCodeType;
import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.model.PricingDTO;
import com.jio.dms.pricing.platform.model.mapper.ImpactPromotionRuleMapper;
import com.jio.dms.pricing.platform.repository.*;
import com.jio.dms.pricing.platform.repository.dto.SellingPriceDTO;
import com.jio.dms.pricing.platform.repository.model.*;
import com.jio.dms.pricing.platform.service.BrandService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component @Slf4j public class AjioPriceImpactCalculationProcessor extends AjioPriceCalculationProcessor {
    private static final Logger logger = LoggerFactory.getLogger(AjioPriceImpactCalculationProcessor.class.getName());

    public AjioPriceImpactCalculationProcessor(BrandService brandService, CustomBrandMappingRepository brandMappingRepository, ProductsRepository productsRepository, PrecomputedDataRepository precomputedDataRepository, PromotionRulesRepository promotionRulesRepository, ImpactPromotionRulesRepository impactPromotionRulesRepository, ImpactPrecomputedDataRepository impactPrecomputedDataRepository, ProductPriceRepository productPriceRepository, PromotionalTradeDiscountRepository promotionalTradeDiscountRepository, StateMasterRepository stateMasterRepository, RuleEntryProcessor ruleEntryProcessor, TradeDiscountProcessor tradeDiscountProcessor, PriceUtil priceUtil, TaxUtil taxutil) {
        super(brandService, brandMappingRepository, productsRepository, precomputedDataRepository, promotionRulesRepository, impactPromotionRulesRepository, impactPrecomputedDataRepository, productPriceRepository, promotionalTradeDiscountRepository, stateMasterRepository, ruleEntryProcessor, tradeDiscountProcessor, priceUtil, taxutil);
    }

    @Autowired private ImpactPromotionRuleMapper impactPromotionRuleMapper;
    @Autowired private AuditInfoRepository auditInfoRepository;

    @Override public void process(PricingDTO data) {
        AuditInfo auditInfo = null;
        try {
            auditInfo = auditInfoRepository.findBySheetIdAndRuleIdAndJioCode(data.getSheetId(), data.getRuleId(), data.getJioCode());
            String jioCode = data.getJioCode();
            logger.atInfo().log("COMPUTE PRICE : Calculating Price For jioCode " + jioCode);

            double baseTradeDiscount = 0.0;
            double cashDiscount = 0.0;
            Set<SellingPriceDTO> sellingPriceDTOS = new HashSet<>();
            Map<String, SellingPriceDTO> sellingPrices = new HashMap<>();
            Set<String> hashKeys = new HashSet<>();

            String productJioCode = data.getVariantPackJioCode() != null ? data.getVariantPackJioCode() : jioCode;

            ImpactPrecomputedData precomputedData = ImpactPrecomputedData.builder().jioCode(jioCode).tenant(Tenant.AJIO_B2B).build();
            Optional<ImpactPrecomputedData> precomputedDataOpt = impactPrecomputedDataRepository.findFirstByJioCodeAndTenantAndSheetId(productJioCode, Tenant.AJIO_B2B, data.getSheetId());
            if (precomputedDataOpt.isEmpty()) {
                precomputedData.setSheetId(data.getSheetId());
                impactPrecomputedDataRepository.save(precomputedData);
            }

            Optional<Products> optionalProduct = productsRepository.findFirstByJioCode(productJioCode);
            if (optionalProduct.isEmpty()) {
                log.error("ERROR : product not found for jiocode : {}", productJioCode);
                auditInfo.getJioCodeAuditInfo().setState(AuditJioCodeState.ProductNotFound);
                auditInfoRepository.save(auditInfo);
                return;
            }
            Products product = optionalProduct.get();

            Optional<ProductPrice> productWSP = productPriceRepository.findByJioCode(jioCode);
            if (productWSP.isEmpty()) {
                log.error("ERROR : product price not found for jiocode : {}", productJioCode);
                Optional<ImpactPrecomputedData> precomputedDataOptional = impactPrecomputedDataRepository.findFirstByJioCodeAndTenantAndSheetId(jioCode, Tenant.AJIO_B2B, data.getSheetId());
                precomputedDataOptional.ifPresent(value -> precomputedData.setId(value.getId()));
                impactPrecomputedDataRepository.save(precomputedData);
                auditInfo.getJioCodeAuditInfo().setState(AuditJioCodeState.ProductPriceNotFound);
                auditInfoRepository.save(auditInfo);
                return;
            }
            ProductPrice productPrice = productWSP.get();

            double taxPercentage = taxUtil.getTaxFromTraffic(productPrice.getWspListPrice(), product.getHsnCode());
            double taxValue = ruleEntryProcessor.calculatePriceValuePercentageChange(productPrice.getWspListPrice(), taxPercentage);

            Set<String> stateCodes = getStateCodes();
            List<PromotionRules> rules = getRulesApplicableForProduct(product);
            List<ImpactPromotionRules> impactRules = getRulesApplicableForProductForCurrentSheet(product, data.getSheetId());

            List<PromotionRules> convertedRules = impactPromotionRuleMapper.mapToList(impactRules);
            rules.addAll(convertedRules);

            processSellingPricesFromRules(jioCode, rules, sellingPrices, hashKeys, productPrice, taxValue, taxPercentage, cashDiscount, stateCodes);

            Optional<PromotionalTradeDiscount> optionalTds = promotionalTradeDiscountRepository.findByJioCode(jioCode);
            if (optionalTds.isEmpty()) {
                log.error("ERROR : PromotionalTradeDiscount not found for jiocode : {}", productJioCode);
                auditInfo.getJioCodeAuditInfo().setState(AuditJioCodeState.PromotionalTradeDiscountNotFound);
                auditInfoRepository.save(auditInfo);
                return;
            }
            PromotionalTradeDiscount tradeDiscount = optionalTds.get();

            if (JioCodeType.PACK.equals(tradeDiscount.getJioCodeType())) {
                PrecomputedData sellingPriceData = processPackTd(jioCode, sellingPrices, productPrice, taxValue, taxPercentage, cashDiscount, stateCodes, sellingPriceDTOS, optionalTds, baseTradeDiscount);
                ImpactPrecomputedData impactPrecomputedData = ImpactPrecomputedData.builder().data(sellingPriceData.getData()).tenant(sellingPriceData.getTenant()).mrp(sellingPriceData.getMrp()).pushedAt(sellingPriceData.getPushedAt()).jioCode(sellingPriceData.getJioCode()).status(sellingPriceData.getStatus()).epochPush(sellingPriceData.getEpochPush()).sheetId(data.getSheetId()).build();

                Optional<ImpactPrecomputedData> precomputedDataOptional = impactPrecomputedDataRepository.findFirstByJioCodeAndTenantAndSheetId(jioCode, Tenant.AJIO_B2B, data.getSheetId());
                precomputedDataOptional.ifPresent(val -> impactPrecomputedData.setId(val.getId()));
                impactPrecomputedDataRepository.save(impactPrecomputedData);
            }

            if (JioCodeType.VARIANT.equals(tradeDiscount.getJioCodeType())) {
                PrecomputedData sellingPriceData = processVariantTd(jioCode, sellingPrices, productPrice, taxValue, taxPercentage, cashDiscount, stateCodes, sellingPriceDTOS, optionalTds, baseTradeDiscount);


                ImpactPrecomputedData impactPrecomputedData = ImpactPrecomputedData.builder().data(sellingPriceData.getData()).tenant(sellingPriceData.getTenant()).mrp(sellingPriceData.getMrp()).pushedAt(sellingPriceData.getPushedAt()).jioCode(sellingPriceData.getJioCode()).status(sellingPriceData.getStatus()).epochPush(sellingPriceData.getEpochPush()).sheetId(data.getSheetId()).build();

                Optional<ImpactPrecomputedData> precomputedDataOptional = impactPrecomputedDataRepository.findFirstByJioCodeAndTenantAndSheetId(jioCode, Tenant.AJIO_B2B, data.getSheetId());
                precomputedDataOptional.ifPresent(val -> impactPrecomputedData.setId(val.getId()));
                impactPrecomputedDataRepository.save(impactPrecomputedData);
            }
            auditInfo.getJioCodeAuditInfo().setState(AuditJioCodeState.Processed);
            auditInfoRepository.save(auditInfo);
        } catch (Exception e) {
            logger.atError().addKeyValue("jioCode", data.getJioCode()).log("ERROR While computing the prices for jioCode " + data.getJioCode(), e);
            auditInfo.getJioCodeAuditInfo().setState(AuditJioCodeState.NotProcessed);
            auditInfo.getJioCodeAuditInfo().setErrorMessage(e.getMessage());
            auditInfoRepository.save(auditInfo);
        }
    }
}
