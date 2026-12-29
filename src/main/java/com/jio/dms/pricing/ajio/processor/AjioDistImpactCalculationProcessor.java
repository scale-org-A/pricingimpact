package com.jio.dms.pricing.ajio.processor;

import com.fynd.dms.constants.CommonConstants;
import com.jio.dms.pricing.ajio.repository.PackVariantRepository;
import com.jio.dms.pricing.ajio.repository.model.PackVariant;
import com.jio.dms.pricing.ajio.util.PackExtensionUtil;
import com.jio.dms.pricing.ajio.util.TaxUtil;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.enums.AuditJioCodeState;
import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.handler.external.packExtension.model.ProductInfo;
import com.jio.dms.pricing.platform.model.PricingDTO;
import com.jio.dms.pricing.platform.model.mapper.ImpactPromotionRuleMapper;
import com.jio.dms.pricing.platform.repository.*;
import com.jio.dms.pricing.platform.repository.dto.DistSellingPriceDTO;
import com.jio.dms.pricing.platform.repository.dto.PriceForJioCodeDTO;
import com.jio.dms.pricing.platform.repository.model.*;
import com.jio.dms.pricing.platform.service.BrandService;
import com.jio.dms.pricing.platform.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component @Slf4j public class AjioDistImpactCalculationProcessor extends AjioDistPriceCalculationProcessor {

    private static final Logger logger = LoggerFactory.getLogger(AjioDistImpactCalculationProcessor.class.getName());
    private static final long FIFTEEN_MIN_IN_MS = CommonConstant.ONE_MINUTE * 15;

    public AjioDistImpactCalculationProcessor(ProductsRepository productsRepository, PrecomputedDataRepository precomputedDataRepository, PromotionRulesRepository promotionRulesRepository, ProductPriceRepository productPriceRepository, StateMasterRepository stateMasterRepository, DistRuleEntryProcessor ruleEntryProcessor, CustomBrandMappingRepository brandMappingRepository, ImpactPrecomputedDataRepository impactPrecomputedDataRepository, ImpactPromotionRulesRepository impactPromotionRulesRepository, TaxUtil taxUtil, PackExtensionUtil packExtensionUtil, ProductService productService, PackVariantRepository packVariantRepository) {
        super(taxUtil, packExtensionUtil, productsRepository, precomputedDataRepository, promotionRulesRepository, productPriceRepository, stateMasterRepository, ruleEntryProcessor, brandMappingRepository, impactPrecomputedDataRepository, impactPromotionRulesRepository, productService, packVariantRepository);
    }

    @Autowired private ImpactPromotionRuleMapper impactPromotionRuleMapper;
    @Autowired private ProductService productService;
    @Autowired private PackVariantRepository packVariantRepository;

    @Autowired private AuditInfoRepository auditInfoRepository;
    @Autowired private BrandService brandService;

    public void process(PricingDTO data) {
        AuditInfo auditInfo = null;
        try {
            auditInfo = auditInfoRepository.findBySheetIdAndRuleIdAndJioCode(data.getSheetId(), data.getRuleId(), data.getJioCode());
            String jioCode = data.getJioCode();
            logger.atInfo().addKeyValue("jioCode", jioCode).log("COMPUTE DIST PRICE : Calculating Price For jioCode");
            String productJioCode = data.getVariantPackJioCode() != null ? data.getVariantPackJioCode() : jioCode;
            Products product;
            if (data.getIsPorticoRule() && productService.isPackByPackJioCode(productJioCode)) {
                List<Products> products = productsRepository.findByPackJioCode(productJioCode);
                if (products.isEmpty()) {
                    auditInfo.getJioCodeAuditInfo().setState(AuditJioCodeState.ProductNotFound);
                    auditInfoRepository.save(auditInfo);
                    return;
                }
                product = products.get(0);
            } else {
                Optional<Products> optionalProduct = productsRepository.findFirstByJioCode(productJioCode);
                if (optionalProduct.isEmpty()) {
                    auditInfo.getJioCodeAuditInfo().setState(AuditJioCodeState.ProductNotFound);
                    auditInfoRepository.save(auditInfo);
                    return;
                }
                product = optionalProduct.get();
            }

            ImpactPrecomputedData computedPrice = ImpactPrecomputedData.builder().jioCode(jioCode).tenant(Tenant.AJIO_DIST).build();
            Optional<ImpactPrecomputedData> existingData = impactPrecomputedDataRepository.findFirstByJioCodeAndTenantAndSheetId(jioCode, Tenant.AJIO_DIST, data.getSheetId());
            if (existingData.isEmpty()) {
                computedPrice.setSheetId(data.getSheetId());
                computedPrice = impactPrecomputedDataRepository.save(computedPrice);
            } else {
                computedPrice = existingData.get();
            }

            Optional<ProductPrice> priceOfProduct = productPriceRepository.findByJioCode(jioCode);
            if (!Objects.isNull(priceOfProduct) && priceOfProduct.isEmpty() && com.jio.dms.pricing.ajio.constant.CommonConstant.VIRTUAL.equals(product.getPackCategory())) {
                priceOfProduct = productPriceRepository.findByJioCode(product.getPackJioCode());
            }

            if (priceOfProduct.isEmpty()) {
                auditInfo.getJioCodeAuditInfo().setState(AuditJioCodeState.ProductPriceNotFound);
                auditInfoRepository.save(auditInfo);
                return;
            }
            computedPrice.setMrp(priceOfProduct.get().getMrp());
            impactPrecomputedDataRepository.save(computedPrice);
            ProductPrice productPrice = priceOfProduct.get();

            Set<String> stateCodes = stateMasterRepository.findAll().stream().map(StateMaster::getCode).collect(Collectors.toSet());

            ProductInfo productInfo = packExtensionUtil.getTotalQuantityOfVariants(jioCode, product.getHsnCode());
            int quantity = productInfo.getQuantity();
            Double unitMrpWithTax = productPrice.getMrp() / quantity;
            Double unitMrpWithoutTax = taxUtil.getBreakUpOfPriceFromTraffic(unitMrpWithTax, productInfo.getHsn(), quantity);
            Double packMrpWithoutTax = unitMrpWithoutTax * quantity;
            Double unitTaxPercentage = taxUtil.getTaxFromTraffic(unitMrpWithoutTax, productInfo.getHsn());
            Double totalTaxOnMrp = (unitMrpWithoutTax * unitTaxPercentage / 100) * quantity;

            String brandUid = "0";
            Optional<BrandMapping> brandOpt = brandMappingRepository.findByBrandName(product.getBrand().toUpperCase());
            if (brandOpt.isPresent()) brandUid = brandOpt.get().getBrandUID();
            List<String> pdtStyles = product.getStyleCodes();
            pdtStyles.add(null);

            String articleId = product.getJioCode();
            if (data.getIsPorticoRule() && productService.isPackByPackJioCode(jioCode)) {
                Optional<PackVariant> packVariantOptional = packVariantRepository.findByPackJioCode(jioCode);
                if (packVariantOptional.isPresent()) {
                    articleId = packVariantOptional.get().getVariantJioCode().get(0);
                }
            }
            List<PromotionRules> allRulesApplicableForThisJioCode = promotionRulesRepository.findAllRulesApplicableForDist(product.getL1(), product.getL2(), product.getL3(), brandUid, pdtStyles, System.currentTimeMillis(), System.currentTimeMillis() + FIFTEEN_MIN_IN_MS, articleId);
            List<ImpactPromotionRules> rulesFromSheet = getRulesApplicableForProductForCurrentSheet(product, data.getSheetId());

            List<PromotionRules> convertedRules = impactPromotionRuleMapper.mapToList(rulesFromSheet);
            allRulesApplicableForThisJioCode.addAll(convertedRules);
//            List<DistSellingPriceDTO> prices = processSellingPricesFromRules(jioCode, product, productPrice, taxValue, allRulesApplicableForThisJioCode, stateCodes);
            List<DistSellingPriceDTO> prices = processSellingPricesFromRules(jioCode, product, productPrice, totalTaxOnMrp, stateCodes, unitMrpWithoutTax, productInfo, unitTaxPercentage, packMrpWithoutTax, allRulesApplicableForThisJioCode);

            computedPrice.setData(PriceForJioCodeDTO.builder().jioCode(jioCode).distPrices(prices).mrp(productPrice.getMrp() != null ? productPrice.getMrp() : Double.valueOf(0)).build());

            impactPrecomputedDataRepository.save(computedPrice);
            auditInfo.getJioCodeAuditInfo().setState(AuditJioCodeState.Processed);
            auditInfoRepository.save(auditInfo);

        } catch (Exception e) {
            logger.atError().addKeyValue("jioCode", data.getJioCode()).log("ERROR While computing the prices for jioCode " + data.getJioCode());
            auditInfo.getJioCodeAuditInfo().setState(AuditJioCodeState.NotProcessed);
            auditInfo.getJioCodeAuditInfo().setErrorMessage(e.getMessage());
            auditInfoRepository.save(auditInfo);
        }
    }

    private List<ImpactPromotionRules> getRulesApplicableForProductForCurrentSheet(Products product, String sheetId) {
        List<String> pdtStyles = product.getStyleCodes();
        pdtStyles.add(null);

        return impactPromotionRulesRepository.findByProductAttrAndSheetId(
                product.getL1(),
                product.getL2(),
                product.getL3(),
                brandService.getBrandUidFromName(product.getBrand()),
                pdtStyles,
                List.of(com.jio.dms.pricing.ajio.constant.CommonConstant.DISTRIBUTOR.toUpperCase()),
                List.of(sheetId),
                CommonConstants.AJIO_DIST,
                product.getJioCode());
    }
}
