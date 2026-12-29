package com.jio.dms.pricing.ajio.processor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fynd.dms.util.CommonUtils;
import com.jio.dms.pricing.ajio.repository.PackVariantRepository;
import com.jio.dms.pricing.ajio.repository.model.PackVariant;
import com.jio.dms.pricing.ajio.util.PackExtensionUtil;
import com.jio.dms.pricing.ajio.util.TaxUtil;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.enums.ValueType;
import com.jio.dms.pricing.platform.handler.external.packExtension.model.ProductInfo;
import com.jio.dms.pricing.platform.model.PricingDTO;
import com.jio.dms.pricing.platform.processor.Processor;
import com.jio.dms.pricing.platform.repository.*;
import com.jio.dms.pricing.platform.repository.dto.DistSellingPriceDTO;
import com.jio.dms.pricing.platform.repository.dto.DistSellingPriceProcessDTO;
import com.jio.dms.pricing.platform.repository.dto.PriceForJioCodeDTO;
import com.jio.dms.pricing.platform.repository.model.*;
import com.jio.dms.pricing.platform.service.ProductService;
import com.jio.dms.pricing.platform.util.CommonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class AjioDistPriceCalculationProcessor implements Processor<PricingDTO> {
    private static final Logger logger = LoggerFactory.getLogger(AjioDistPriceCalculationProcessor.class.getName());
    protected final TaxUtil taxUtil;
    protected final PackExtensionUtil packExtensionUtil;
    private static final long FIFTEEN_MIN_IN_MS = CommonConstant.ONE_MINUTE * 15;
    protected final ProductsRepository productsRepository;
    protected final PrecomputedDataRepository precomputedDataRepository;
    protected final PromotionRulesRepository promotionRulesRepository;
    protected final ProductPriceRepository productPriceRepository;
    protected final StateMasterRepository stateMasterRepository;
    protected final DistRuleEntryProcessor ruleEntryProcessor;
    protected final CustomBrandMappingRepository brandMappingRepository;
    protected final ImpactPrecomputedDataRepository impactPrecomputedDataRepository;
    protected final ImpactPromotionRulesRepository impactPromotionRulesRepository;
    private final ProductService productService;
    private final PackVariantRepository packVariantRepository;

    @Override
    public void process(PricingDTO data) {
        try {
            String jioCode = data.getJioCode();
            logger.atInfo()
                    .addKeyValue("jioCode", jioCode)
                    .log("COMPUTE DIST PRICE : Calculating Price For jioCode");
            String productJioCode =
                    data.getVariantPackJioCode() != null ? data.getVariantPackJioCode() : jioCode;

          Products product;
          if (CommonUtils.safeBoolean(data.getIsPorticoRule()) && productService.isPackByPackJioCode(productJioCode)) {
              logger.atInfo().log("{} is a PORTICO pack", productJioCode);
              List<Products> products = productsRepository.findByPackJioCode(productJioCode);
              if (products.isEmpty()) {
                  logger.atError().log("PORTICO product: {} not found.", productJioCode);
                  return;
              }
              product = products.get(0);
          } else {
              logger.atInfo().log("Default product fetch for : {}", productJioCode);
              Optional<Products> optionalProduct = productsRepository.findByJioCodeAndTenant_TenantName(productJioCode, CommonConstant.AJIO_DIST);
              if (optionalProduct.isEmpty()) {
                  logger.atError().log("Product JioCode {} not found in database.", productJioCode);
                  return;
              }
              product = optionalProduct.get();
          }

          PrecomputedData precomputedData = PrecomputedData.builder().jioCode(jioCode).tenant(Tenant.AJIO_DIST).build();
          Optional<PrecomputedData> precomputedDataOptional = precomputedDataRepository.findFirstByJioCodeAndTenant(jioCode, Tenant.AJIO_DIST);
          if (precomputedDataOptional.isEmpty()) {
              logger.atInfo().log("Precomputed Price Data not found for jioCode: {}. Saving the default object.", jioCode);
              precomputedData = precomputedDataRepository.save(precomputedData);
          } else {
              precomputedData = precomputedDataOptional.get();
          }

          Optional<ProductPrice> productMRP = productPriceRepository.findByJioCode(jioCode);
          if (!Objects.isNull(productMRP) && productMRP.isEmpty() && com.jio.dms.pricing.ajio.constant.CommonConstant.VIRTUAL.equals(
                  product.getPackCategory())) {
              logger.atInfo().log("Default Product MRP for the jioCode: {} is at packJioCode: {}", jioCode, product.getPackJioCode());
              productMRP = productPriceRepository.findByJioCode(product.getPackJioCode());
          }

          if (productMRP.isEmpty()) {
              logger.atError().log("Default Product MRP is not present for jioCode: {} and packJioCode: {}", jioCode, product.getPackJioCode());
              return;
          }
          precomputedData.setMrp(productMRP.get().getMrp());
          precomputedDataRepository.save(precomputedData);
          ProductPrice productPrice = productMRP.get();

          ProductInfo productInfo;

          productInfo = packExtensionUtil.getTotalQuantityOfVariants(jioCode, product.getHsnCode());
          logger.atInfo().log("Product Info post pack extn call: {}", new ObjectMapper().writeValueAsString(productInfo));
          Double unitMrpWithTax = productPrice.getMrp() / productInfo.getQuantity();
          Double unitMrpWithoutTax = taxUtil.getBreakUpOfPriceFromTraffic(unitMrpWithTax, productInfo.getHsn(), productInfo.getQuantity());
          Double packMrpWithoutTax = unitMrpWithoutTax * productInfo.getQuantity();
          Double unitTaxPercentage = taxUtil.getTaxFromTraffic(unitMrpWithoutTax, productInfo.getHsn());
          logger.atInfo().log("Tax percentage of {} received on WSP: {}", unitTaxPercentage, unitMrpWithoutTax);
          Double totalTaxOnMrp = (unitMrpWithoutTax * unitTaxPercentage / 100) * productInfo.getQuantity();
          Set<String> stateCodes = stateMasterRepository.findAll().stream().map(StateMaster::getCode).collect(Collectors.toSet());
          String brandUid = "0";
          Optional<BrandMapping> brandOpt = brandMappingRepository.findByBrandName(product.getBrand().toUpperCase());
          if (brandOpt.isPresent()) brandUid = brandOpt.get().getBrandUID();
          List<String> pdtStyles = product.getStyleCodes();
          pdtStyles.add(null);
          String articleId = product.getJioCode();
          if (CommonUtils.safeBoolean(data.getIsPorticoRule()) && productService.isPackByPackJioCode(jioCode)) {
              logger.atInfo().log("{} is a PORTICO pack", jioCode);
              Optional<PackVariant> packVariantOptional = packVariantRepository.findByPackJioCode(jioCode);
              if (packVariantOptional.isPresent()) {
                  articleId = packVariantOptional.get().getVariantJioCode().get(0);
              }
          }
          List<PromotionRules> rules = promotionRulesRepository.findAllRulesApplicableForDist(product.getL1(), product.getL2(), product.getL3(),
                  brandUid, pdtStyles, System.currentTimeMillis(), System.currentTimeMillis() + FIFTEEN_MIN_IN_MS, articleId);
          List<DistSellingPriceDTO> prices = processSellingPricesFromRules(jioCode, product, productPrice, totalTaxOnMrp, stateCodes,
                  unitMrpWithoutTax, productInfo, unitTaxPercentage, packMrpWithoutTax, rules);
          logger.atInfo().log("Prices calculated for jioCode: {}", new ObjectMapper().writeValueAsString(prices));
          precomputedDataOptional = precomputedDataRepository.findFirstByJioCodeAndTenant(jioCode, Tenant.AJIO_DIST);
          if (precomputedDataOptional.isPresent()) {
              logger.atInfo().log("Precomputed Price Data found for jioCode: {}. Saving the default object.", jioCode);
              precomputedDataOptional.get().setData(PriceForJioCodeDTO.builder().jioCode(jioCode).distPrices(prices)
                      .mrp(productPrice.getMrp() != null ? productPrice.getMrp() : Double.valueOf(0)).build());
              precomputedDataRepository.save(precomputedDataOptional.get());
          }

      } catch (Exception e) {
          logger.atError().log("ERROR While computing the prices for jioCode: {}. Exception is :{}.", data.getJioCode(), e.getMessage());
      }
  }

  protected List<DistSellingPriceDTO> processSellingPricesFromRules(
          String jioCode,
          Products product,
          ProductPrice productPrice,
          Double totalTaxOnMrp,
          Set<String> stateCodes,
          Double unitMrpWithoutTax,
          ProductInfo productInfo, Double unitTaxPercentage, Double packMrpWithoutTax, List<PromotionRules> rules) {
      logger.atInfo().log("COMPUTE DIST PRICE : Processing selling price for distributor from rules with jioCode: {}", jioCode);


    List<DistSellingPriceDTO> finalPrice = new ArrayList<>();
      if (CollectionUtils.isEmpty(rules)) {
          logger.atInfo().log("No rules present. Returning empty list.");
          return finalPrice;
      }

    List<DistSellingPriceProcessDTO> prices;
    prices = ruleEntryProcessor.processPriceFromRule(productPrice, jioCode, rules, stateCodes, unitMrpWithoutTax, productInfo, product);

        for (DistSellingPriceProcessDTO dto : prices) {
            finalPrice.add(DistSellingPriceDTO.builder()
                    .jioCode(jioCode)
                    .merchantCohort(dto.getMerchantCohort())
                    .servLevel(dto.getServLevel())
                    .ruleUploadedAt(dto.getUpdatedTime())
                    .userGroup(dto.getUserGroup())
                    .state(dto.getState())
                    .region(dto.getRegion())
                    .pincode(dto.getPincode())
                    .appliedRules(dto.getAppliedRules())
                    .retailerMarginType(dto.getRetailerMarginType())
                    .retailerMarginValue(CommonUtil.roundToNDecimals(dto.getRetailerMarginValue(), 2))
                    .retailerMargin(CommonUtil.roundToNDecimals(dto.getRetailerMargin(), 2))
                    .addSchemeType(dto.getAddSchemeType())
                    .addScheme(CommonUtil.roundToNDecimals(dto.getAddScheme(), 2))
                    .finalDistMarginType(dto.getFinalDistMarginType())
                    .finalDistMargin(CommonUtil.roundToNDecimals(dto.getFinalDistMargin(), 2))
                    .finalDistMarginValue(CommonUtil.roundToNDecimals(dto.getFinalDistMarginValue(), 2))
                    .ptdWithScaledGST(CommonUtil.roundToNDecimals(dto.getAbsolutePrice() == null || dto.getAbsolutePrice() == 0.0 ? dto.getPtdWithScaledGST() : dto.getAbsolutePrice(), 2))
                    .ptdWithCorrectGST(CommonUtil.roundToNDecimals(dto.getAbsolutePrice() == null || dto.getAbsolutePrice() == 0.0 ? dto.getPtdWithCorrectGST() : dto.getAbsolutePrice(), 2))
                    .absolutePrice(CommonUtil.roundToNDecimals(dto.getAbsolutePrice(), 2))
                    .gstScaledDownValue(CommonUtil.roundToNDecimals(dto.getGstScaledDownValue(), 2))
                    .retailerSchemeAmt(CommonUtil.roundToNDecimals(dto.getRetailerSchemeAmt(), 2))
                    .rlp(CommonUtil.roundToNDecimals(dto.getRlp(), 2))
                    .taxType(dto.getTaxType())
                    .tax(CommonUtil.roundToNDecimals(dto.getTax(), 2))
                    .priceWoGst(CommonUtil.roundToNDecimals(dto.getPriceWoGst(), 2))
                    .rlpWoGst(CommonUtil.roundToNDecimals(dto.getRlpWoGst(), 2))
                    .landingPrice(CommonUtil.roundToNDecimals(dto.getLandingPrice(), 2))
                    .distMarginPrice(CommonUtil.roundToNDecimals(dto.getDistMarginPrice(), 2))
                    .strikeOutPrice(CommonUtil.roundToNDecimals(dto.getStrikeOutPrice(), 2))
                    .taxGstPercentage(CommonUtil.roundToNDecimals(dto.getTaxGstPercentage(), 2))
                    .mrp(CommonUtil.roundToNDecimals(dto.getMrp(), 2))
                    .mrpWithoutGst(CommonUtil.roundToNDecimals(packMrpWithoutTax, 2))
                    .brand(product.getBrand())
                    .build());
        }

        Double rlp = unitMrpWithoutTax;
        Double landingPrice = rlp;
        Double finalDistMarginValue = landingPrice;
        Double ptdWithScaledGst = landingPrice;

        //Add a default price
        finalPrice.add(DistSellingPriceDTO.builder()
                .jioCode(jioCode)
                .userGroup(com.jio.dms.pricing.ajio.constant.CommonConstant.DISTRIBUTOR)
                .retailerMarginType(ValueType.PERCENTAGE)
                .retailerMargin(0.0)
                .addSchemeType(ValueType.PERCENTAGE)
                .addScheme(0.0)
                .finalDistMarginType(ValueType.PERCENTAGE)
                .finalDistMargin(0.0)
                .taxType(ValueType.PERCENTAGE)
                .tax(CommonUtil.roundToNDecimals(totalTaxOnMrp, 2))
                .mrp(CommonUtil.roundToNDecimals(productPrice.getMrp(), 2))
                .priceWoGst(CommonUtil.roundToNDecimals(productPrice.getMrp(), 2))
                .rlp(CommonUtil.roundToNDecimals(rlp * productInfo.getQuantity(), 2))
                .rlpWoGst(CommonUtil.roundToNDecimals(rlp * productInfo.getQuantity(), 2))
                .absolutePrice(0.0)
                .landingPrice(CommonUtil.roundToNDecimals(landingPrice * productInfo.getQuantity(), 2))
                .distMarginPrice(CommonUtil.roundToNDecimals(productPrice.getMrp(), 2))
                .finalDistMarginValue(CommonUtil.roundToNDecimals(finalDistMarginValue * productInfo.getQuantity(), 2))
                .ptdWithScaledGST(CommonUtil.roundToNDecimals(ptdWithScaledGst * productInfo.getQuantity(), 2))
                .ptdWithCorrectGST(CommonUtil.roundToNDecimals(productPrice.getMrp(), 2))
                .retailerSchemeAmt(CommonUtil.roundToNDecimals(productPrice.getMrp(), 2))
                .strikeOutPrice(CommonUtil.roundToNDecimals(productPrice.getMrp(), 2))
                .taxGstPercentage(CommonUtil.roundToNDecimals(unitTaxPercentage, 2))
                .mrpWithoutGst(CommonUtil.roundToNDecimals(packMrpWithoutTax, 2))
                .brand(product.getBrand())
                .build());
        return finalPrice;
    }


}
