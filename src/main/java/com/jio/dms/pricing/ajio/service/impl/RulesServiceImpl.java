package com.jio.dms.pricing.ajio.service.impl;

import com.jio.dms.pricing.ajio.processor.RecomputePriceOnNewRulesProcessor;
import com.jio.dms.pricing.ajio.repository.PackVariantRepository;
import com.jio.dms.pricing.ajio.repository.model.PackVariant;
import com.jio.dms.pricing.ajio.service.RulesService;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.enums.FileProcessingStatus;
import com.jio.dms.pricing.platform.enums.ServiceabilityLevel;
import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.handler.external.onboarding.client.OnboardingClient;
import com.jio.dms.pricing.platform.handler.external.onboarding.model.MerchantAddress;
import com.jio.dms.pricing.platform.handler.external.onboarding.model.MerchantCohort;
import com.jio.dms.pricing.platform.handler.external.onboarding.model.MerchantDetailResponse;
import com.jio.dms.pricing.platform.model.*;
import com.jio.dms.pricing.platform.model.mapper.ImpactPromotionRuleMapper;
import com.jio.dms.pricing.platform.repository.*;
import com.jio.dms.pricing.platform.repository.dto.DistSellingPriceDTO;
import com.jio.dms.pricing.platform.repository.dto.DistSellingPriceRespDTO;
import com.jio.dms.pricing.platform.repository.dto.PriceForJioCodeDTO;
import com.jio.dms.pricing.platform.repository.dto.SellingPriceDTO;
import com.jio.dms.pricing.platform.repository.model.*;
import com.jio.dms.pricing.platform.util.CommonUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.SerializationUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class RulesServiceImpl<A extends PricesRequestDTO, B extends PricesResponseDTO>
  implements RulesService<A, B> {

  private static final Logger logger = LoggerFactory.getLogger(RulesServiceImpl.class.getName());
  private static final long FIFTEEN_MINUTES_IN_MS = 900000;
  private static final long ONE_MINUTE_IN_MS = 60000;
  @Autowired
  private final CustomBrandMappingRepository brandMappingRepository;
  private PromotionRulesRepository promotionRulesRepository;
  private PrecomputedDataRepository precomputedDataRepository;
  @Autowired
  private RecomputePriceOnNewRulesProcessor recomputePriceOnNewRulesProcessor;
  @Autowired
  private OnboardingClient onboardingClient;
  @Autowired
  private ProductsRepository productsRepository;
  @Autowired
  private CustomCategoryMappingRepository categoryMappingRepository;
  @Autowired
  private TemplateTagRepository templateTagRepository;
  @Autowired
  private ProductPriceRepository productPriceRepository;
  @Autowired
  private PromotionalTradeDiscountRepository ptdr;
  @Autowired
  private PromotionalTradeDiscountRepository tdRep;
  @Autowired
  private DepartmentMappingRepository departmentMappingRepository;
  @Autowired
  private StateMasterRepository stateMasterRepository;
  @Autowired
  private RuleProcessAuditRepository ruleProcessAuditRepository;
  @Autowired
  private PromotionalTradeDiscountRepository promotionalTradeDiscountRepository;
  @Autowired
  private PackVariantRepository packVariantRepository;
  @Autowired
  private RuleAuditLogRepository ruleAuditLogRepository;
  @Autowired
  private JioCodePriceComputationLogRepository jioCodePriceComputationLogRepository;
  @Autowired
  private FileDataRequestLogRepository fileDataRequestLogRepository;
  @Autowired
  private ImpactPromotionRulesRepository impactPromotionRulesRepository;
  @Autowired
  private ImpactPromotionRuleMapper<ImpactPromotionRules, PromotionRules> impactPromotionRuleMapper;





  @Override
  public PricesResponseDTO getPrices(PricesRequestDTO req) throws OperationFailedException {
    try {
      logger.atInfo()
        .log("Fetching Prices");

      // Step 1: Extract Jio Codes
      List<String> jioCodes = extractJioCodes(req);

      // Step 2: Fetch Merchant Details

      MerchantDetailResponse merchant = getMerchantDetails(req.getMerchantId());

//            if (merchant.getData().getMerchantType().equalsIgnoreCase("DISTRIBUTOR")) {
      // Step 3: Process Distributor Prices for Each Jio Code
//      List<DistSellingPriceRespDTO> pricesListDist = processDistPrices(jioCodes, merchant, req.getPackJioCode());

      List<DistSellingPriceRespDTO> pricesListDist = new ArrayList<>();
      // Step 4: Build and Return Response DTO
//                return buildDistResponse(req, pricesListDist);

//            } else {

      // Step 3: Process Prices for Each Jio Code
      List<PriceInfoDTO> pricesList = processPrices(jioCodes, merchant, req.getPackJioCode());

      // Step 4: Build and Return Response DTO
      return buildDistResponseBothPrices(req, pricesList, pricesListDist);
//            }

    } catch (Exception e) {
      logger.atError()
        .log("Unexpected Exception occured while getting price for jiocodes.", e);
      throw new OperationFailedException(
        "Failed to fetch prices for the jiocode. " + e.getMessage());
    }
  }

  private MerchantDetailResponse getMerchantDetails(String merchantId) throws OperationFailedException {
    ResponseEntity<MerchantDetailResponse> resp;
    MerchantDetailResponse merchant;
    try {
      logger.atInfo().log("Fetching merchant details for prmID " + merchantId);
      resp = onboardingClient.fetchMerchantDetails(merchantId);
      merchant = resp.getBody();
    } catch (Exception e) {
      logger.atError()
              .log("Failed to fetch merchant cohort details from onboarding", e);
      throw new OperationFailedException("Invalid merchant Id");
    }
    if (merchant == null) {
      throw new OperationFailedException("Failed to get merchant cochort details");
    }
    return merchant;
  }

  // Step 1: Extract Jio Codes
  private List<String> extractJioCodes(PricesRequestDTO req) throws OperationFailedException {

    if (StringUtils.isEmpty(req.getJioCode()) && StringUtils.isEmpty(req.getPackJioCode())) {
      logger.atError()
              .log("jiocode & packjiocode both cannot be null or empty");
      throw new OperationFailedException("jiocode & packjiocode both cannot be null or empty");
    } else if (!StringUtils.isEmpty(req.getPackJioCode())) {
      Optional<PackVariant> packVariantOptional = packVariantRepository.findByPackJioCode(req.getPackJioCode());
      if (!packVariantOptional.isPresent() || CollectionUtils.isEmpty(packVariantOptional.get().getVariantJioCode())) {
        logger.atError()
                .log("variantjiocodes not present for packjiocode:{}", req.getPackJioCode());
        throw new OperationFailedException("Invalid packjiocode,variantjiocodes not present for packjiocode");
      }
      return packVariantOptional.get().getVariantJioCode();
    }
    logger.atInfo()
      .log("Extracting Jio Codes");
    return new ArrayList<>(Arrays.asList(req.getJioCode().split(",")));
  }

  // Step 3: Process Prices for Each Jio Code
  private List<PriceInfoDTO> processPrices(List<String> jioCodes, MerchantDetailResponse merchant, String packJioCode)
      throws OperationFailedException {
    logger.atInfo()
        .log("Processing Prices");
    List<PriceInfoDTO> pricesList = new ArrayList<>();
    String merchantState = "";
    String merchantPinCode = "";
    String merchantRegion = "";

    List<StateMaster> stateDetails = stateMasterRepository.findAll();
    Map<String, String> states = new HashMap<>();
    Set<String> stateCodes = new HashSet<>();
    for (StateMaster sm : stateDetails) {
      states.put(sm.getName().toUpperCase(), sm.getCode());
      stateCodes.add(sm.getCode());

    }
    if (merchant != null) {
      //The first address will be billing address. this array will have only one object
      if (merchant != null && merchant.getData() != null && merchant.getData().getAddresses() != null
          && !merchant.getData().getAddresses().isEmpty()) {

        for (MerchantAddress ma : merchant.getData().getAddresses()) {
          if (ma.getAddress() != null &&
              com.jio.dms.pricing.ajio.constant.CommonConstant.OB_ADDRESS_TYPE.equalsIgnoreCase(ma.getAddress().getAddressType())) {
            if (stateCodes.contains(ma.getAddress().getState()))
              merchantState = ma.getAddress().getState().trim();
            else {
              merchantState = states.get(ma.getAddress().getState().trim().toUpperCase());
            }
          }
        }
        if (merchantState != null && !merchantState.isEmpty()
            && !merchantState.isBlank() && merchantState.equalsIgnoreCase("")) {
          merchantState = merchant.getData().getAddresses().get(0).getAddress() != null ?
              merchant.getData().getAddresses().get(0).getAddress().getState() : "";
        }

      }
      if (merchant != null && merchant.getData() != null && merchant.getData().getAddresses() != null
          && !merchant.getData().getAddresses().isEmpty()) {
        for (MerchantAddress ma : merchant.getData().getAddresses()) {
          if (ma.getAddress() != null &&
              com.jio.dms.pricing.ajio.constant.CommonConstant.OB_ADDRESS_TYPE.equalsIgnoreCase(ma.getAddress().getAddressType())) {
            merchantPinCode = ma.getAddress().getPincode().trim();
          }
        }
        if (merchantPinCode != null && merchantPinCode.equalsIgnoreCase("")) {
          merchantPinCode = merchant.getData().getAddresses().get(0).getAddress() != null ?
              merchant.getData().getAddresses().get(0).getAddress().getPincode() : "";
        }
      }

      if (merchant != null && merchant.getData() != null && merchant.getData().getCustomAttributes() != null &&
          merchant.getData().getCustomAttributes().getRegionalCode() != null) {
        merchantRegion = merchant.getData().getCustomAttributes().getRegionalCode();
      }
    } else {
      logger.atInfo()
          .log("The merchant does not belong to any cohort");
    }

    for (String jio : jioCodes) {
      boolean isPackJioCode = true;
      logger.atInfo()
          .addKeyValue("jiocode", jio)
          .log("Computing prices for jioCode");
      //  TODO: TEST THIS. Add proper tenant
      Optional<PrecomputedData> precomputedDatas =
          precomputedDataRepository.findFirstByJioCodeAndTenant(jio, Tenant.AJIO_B2B);
      if (precomputedDatas.isEmpty()) {
        precomputedDatas = precomputedDataRepository.findFirstByJioCode(jio);
      }
      List<SellingPriceDTO> eligiblePricesWithMatches = new ArrayList<>();
      List<SellingPriceDTO> eligiblePricesWithoutMatches = new ArrayList<>();
      Set<SellingPriceDTO> finalRuleSet = new HashSet<>();
      if (precomputedDatas.isPresent()) {
        PrecomputedData jioCodePrices = precomputedDatas.get();
        String jc = jioCodePrices.getJioCode();

        if (jioCodePrices.getData() == null || jioCodePrices.getData().getSellingPrices() == null ||
            jioCodePrices.getData().getSellingPrices().isEmpty()) {
          continue;
        }

        Set<SellingPriceDTO> sellingPriceList = jioCodePrices.getData().getSellingPrices();
        if (sellingPriceList != null && !sellingPriceList.isEmpty()) {
          for (SellingPriceDTO prices : sellingPriceList) {
            prices.setJioCode(jc);
            if ((!CollectionUtils.isEmpty(prices.getState())
                && !CollectionUtils.isEmpty(prices.getPincode())
                && prices.getState().contains(merchantState)
                && prices.getPincode().contains(merchantPinCode))
                || (!CollectionUtils.isEmpty(prices.getState())
                && prices.getState().contains(merchantState)
                && CollectionUtils.isEmpty(prices.getPincode()))
                || !CollectionUtils.isEmpty(prices.getPincode())
                && prices.getPincode().contains(merchantPinCode)
                && CollectionUtils.isEmpty(prices.getState())
                || CommonUtil.isCollectionNotEmpty(prices.getRegion()) && prices.getRegion().contains(merchantRegion)){
              if (merchant.getData().getMerchantType().equalsIgnoreCase(prices.getUserGroup()))
                eligiblePricesWithMatches.add(prices);
              else if(CommonUtil.isNullOrBlank(prices.getUserGroup())) {
                eligiblePricesWithoutMatches.add(prices);
              }
            }
          }
        }
        // If it is a product
        Optional<PackVariant> optionalPackVariant = packVariantRepository.findByPackJioCode(jio);
        if (optionalPackVariant.isEmpty()) {
          isPackJioCode = false;
        }
        if (isPackJioCode) {
          if (!eligiblePricesWithMatches.isEmpty()) {

            final String pincode = merchantPinCode;
            final String region = merchantRegion;
            final String state = merchantState;
            if (!eligiblePricesWithMatches.stream().filter(x -> x.getPincode() != null && x.getPincode().contains(pincode)).toList().isEmpty()) {
              eligiblePricesWithMatches = eligiblePricesWithMatches.stream().filter(x -> x.getPincode() != null && x.getPincode().contains(pincode)).toList();
            } else if (!eligiblePricesWithMatches.stream().filter(x -> x.getRegion() != null && x.getRegion().contains(region)).toList().isEmpty()) {
              eligiblePricesWithMatches = eligiblePricesWithMatches.stream().filter(x -> x.getRegion() != null && x.getRegion().contains(region)).toList();
            } else if (!eligiblePricesWithMatches.stream().filter(x -> x.getState() != null && x.getState().contains(state)).toList().isEmpty()) {
              eligiblePricesWithMatches = eligiblePricesWithMatches.stream().filter(x -> x.getState() != null && x.getState().contains(state)).toList();
            }

            SellingPriceDTO finalRule = eligiblePricesWithMatches.get(0);
            if (eligiblePricesWithMatches.size() > 1) {
              for (SellingPriceDTO dto : eligiblePricesWithMatches) {
                if (dto.getUpdatedTime() != null && finalRule.getUpdatedTime() != null && dto.getUpdatedTime() > finalRule.getUpdatedTime()) {
                  finalRule = dto;
                }
              }
            }
            finalRuleSet.add(finalRule);

          } else if (!eligiblePricesWithoutMatches.isEmpty()) {
            final String pincode = merchantPinCode;
            final String region = merchantRegion;
            final String state = merchantState;
            if (!eligiblePricesWithoutMatches.stream().filter(x -> x.getPincode() != null && x.getPincode().contains(pincode)).toList().isEmpty()) {
              eligiblePricesWithoutMatches = eligiblePricesWithoutMatches.stream().filter(x -> x.getPincode() != null && x.getPincode().contains(pincode)).toList();
            } else if (!eligiblePricesWithoutMatches.stream().filter(x -> x.getRegion() != null && x.getRegion().contains(region)).toList().isEmpty()) {
              eligiblePricesWithoutMatches = eligiblePricesWithoutMatches.stream().filter(x -> x.getRegion() != null && x.getRegion().contains(region)).toList();
            } else if (!eligiblePricesWithoutMatches.stream().filter(x -> x.getState() != null && x.getState().contains(state)).toList().isEmpty()) {
              eligiblePricesWithoutMatches = eligiblePricesWithoutMatches.stream().filter(x -> x.getState() != null && x.getState().contains(state)).toList();
            }

            SellingPriceDTO finalRule = eligiblePricesWithoutMatches.get(0);
            if (eligiblePricesWithoutMatches.size() > 1) {
              for (SellingPriceDTO dto : eligiblePricesWithoutMatches) {
                if (dto.getUpdatedTime() != null && finalRule.getUpdatedTime() != null && dto.getUpdatedTime() > finalRule.getUpdatedTime()) {
                  finalRule = dto;
                }
              }
            }
            finalRuleSet.add(finalRule);
          }
          // else if it is a variant
        } else {
          List<List<SellingPriceDTO>> eligiblePricesWithCohortGrouped =
              eligiblePricesWithMatches.stream().collect(Collectors.groupingBy(s -> s.getPackJioCode())).values().stream().toList();
          List<List<SellingPriceDTO>> eligiblePricesWithoutCohortGrouped =
              eligiblePricesWithoutMatches.stream().collect(Collectors.groupingBy(s -> s.getPackJioCode())).values().stream().toList();
          if (packJioCode != null) {
            eligiblePricesWithCohortGrouped = eligiblePricesWithCohortGrouped.stream().filter(x -> packJioCode.equals(x.get(0).getPackJioCode())).collect(Collectors.toList());
            eligiblePricesWithoutCohortGrouped = eligiblePricesWithoutCohortGrouped.stream().filter(x -> packJioCode.equals(x.get(0).getPackJioCode())).collect(Collectors.toList());
          }

          for (List<SellingPriceDTO> list : eligiblePricesWithCohortGrouped) {
            SellingPriceDTO finalFromGroup = null;
            final String pincode = merchantPinCode;
            final String region = merchantRegion;
            final String state = merchantState;
            if (!list.stream().filter(x -> x.getPincode() != null && x.getPincode().contains(pincode)).toList().isEmpty()) {
              list = list.stream().filter(x -> x.getPincode() != null && x.getPincode().contains(pincode)).toList();
            } else if (!list.stream().filter(x -> x.getRegion() != null && x.getRegion().contains(region)).toList().isEmpty()) {
              list = list.stream().filter(x -> x.getRegion() != null && x.getRegion().contains(region)).toList();
            } else if (!list.stream().filter(x -> x.getState() != null && x.getState().contains(state)).toList().isEmpty()) {
              list = list.stream().filter(x -> x.getState() != null && x.getState().contains(state)).toList();
            }
            finalFromGroup = list.get(0);
            for (SellingPriceDTO dto : list) {
              if (dto.getUpdatedTime() != null && finalFromGroup.getUpdatedTime() != null && dto.getUpdatedTime() > finalFromGroup.getUpdatedTime()) {
                finalFromGroup = dto;
              }
            }
            finalRuleSet.add(finalFromGroup);
          }
          if (finalRuleSet == null || finalRuleSet.isEmpty()) {
            for (List<SellingPriceDTO> list : eligiblePricesWithoutCohortGrouped) {
              SellingPriceDTO finalFromGroup = null;
              final String pincode = merchantPinCode;
              final String region = merchantRegion;
              final String state = merchantState;
              if (!list.stream().filter(x -> x.getPincode() != null && x.getPincode().contains(pincode)).toList().isEmpty()) {
                list = list.stream().filter(x -> x.getPincode() != null && x.getPincode().contains(pincode)).toList();
              } else if (!list.stream().filter(x -> x.getRegion() != null && x.getRegion().contains(region)).toList().isEmpty()) {
                list = list.stream().filter(x -> x.getRegion() != null && x.getRegion().contains(region)).toList();
              } else if (!list.stream().filter(x -> x.getState() != null && x.getState().contains(state)).toList().isEmpty()) {
                list = list.stream().filter(x -> x.getState() != null && x.getState().contains(state)).toList();
              }
              finalFromGroup = list.get(0);
              for (SellingPriceDTO dto : list) {
                if (dto.getUpdatedTime() != null && finalFromGroup.getUpdatedTime() != null && dto.getUpdatedTime() > finalFromGroup.getUpdatedTime()) {
                  finalFromGroup = dto;
                }
              }
              finalRuleSet.add(finalFromGroup);
            }
          }

        }
        if (finalRuleSet == null || finalRuleSet.isEmpty()) {
          PriceForJioCodeDTO defaultSet = jioCodePrices.getData();
          Optional<PromotionalTradeDiscount> ptd = ptdr.findByJioCode(jioCodePrices.getJioCode());
          List<String> packCodes = new ArrayList<>();
          if (!ptd.isEmpty()) {
            for (TdPacks packs : ptd.get().getPacks()) {
              packCodes.add(packs.getPackJioCode());
            }
          }
          if (!packCodes.isEmpty()) {
            for (String pjc : packCodes) {
              finalRuleSet.add(SellingPriceDTO.builder()
                  .jioCode(defaultSet.getJioCode())
                  .userGroup(defaultSet.getUserGroup())
                  .taxType(defaultSet.getTaxType())
                  .tax(defaultSet.getTax())
                  .tradeDiscountType(defaultSet.getCashDiscountType())
                  .tradeDiscount(defaultSet.getTradeDiscount())
                  .cashDiscountType(defaultSet.getCashDiscountType())
                  .cashDiscount(defaultSet.getCashDiscount())
                  .userGroup(defaultSet.getUserGroup())
                  .markUpMarkDownType(defaultSet.getMarkUpMarkDownType())
                  .markUpMarkDown(defaultSet.getMarkUpMarkDown())
                  .sellingPrice(defaultSet.getSellingPrice())
                  .wsp(defaultSet.getWsp())
                  .revisedWsp(defaultSet.getRevisedWsp())
                  .mrp(defaultSet.getMrp() != null ? defaultSet.getMrp() : Double.valueOf(0))
                  .packJioCode(pjc)
                  .build());
            }
          } else {
            finalRuleSet.add(SellingPriceDTO.builder()
                .jioCode(defaultSet.getJioCode())
                .userGroup(defaultSet.getUserGroup())
                .taxType(defaultSet.getTaxType())
                .tax(defaultSet.getTax())
                .tradeDiscountType(defaultSet.getCashDiscountType())
                .tradeDiscount(defaultSet.getTradeDiscount())
                .cashDiscountType(defaultSet.getCashDiscountType())
                .cashDiscount(defaultSet.getCashDiscount())
                .markUpMarkDownType(defaultSet.getMarkUpMarkDownType())
                .markUpMarkDown(defaultSet.getMarkUpMarkDown())
                .sellingPrice(defaultSet.getSellingPrice())
                .wsp(defaultSet.getWsp())
                .revisedWsp(defaultSet.getRevisedWsp())
                .mrp(defaultSet.getMrp() != null ? defaultSet.getMrp() : Double.valueOf(0))
                .packJioCode("")
                .build());
          }
        }
        if (finalRuleSet != null && !finalRuleSet.isEmpty()) {
          for (SellingPriceDTO rule : finalRuleSet) {
            pricesList.add(
                PriceInfoDTO.builder()
                    .jiocode(rule.getJioCode())
                    .wsp(rule.getWsp())
                    .revisedWsp(rule.getRevisedWsp())
                    .sellingPrice(rule.getSellingPrice())
                    .markUpMarkDownType(rule.getMarkUpMarkDownType())
                    .markUpMarkDown(rule.getMarkUpMarkDown())
                    .cashDiscountType(rule.getTradeDiscountType())
                    .cashDiscount(rule.getCashDiscount())
                    .taxType(rule.getTaxType())
                    .tax((rule.getTax()))
                    .tradeDiscountType(rule.getTradeDiscountType())
                    .tradeDiscount(rule.getTradeDiscount())
                    .mrp((rule.getMrp() != null) ? rule.getMrp() : Double.valueOf(0))
                    .packJioCode(rule.getPackJioCode())
                    .build());
          }
        }
      }
    }
    return pricesList;
  }

  // Step 4: Build Response DTO
  private PricesResponseDTO buildResponse(PricesRequestDTO req, List<PriceInfoDTO> pricesList) {
    logger.atInfo().log("Building Response DTO");
    return PricesResponseDTO.builder()
      .merchantId(req.getMerchantId())
      .priceInfo(pricesList)
      .build();
  }

  private List<DistSellingPriceRespDTO> processDistPrices(List<String> jioCodes, MerchantDetailResponse merchant, String packJioCode)
    throws OperationFailedException {
    logger.atInfo().log("Processing Dist Prices"); // This api would work only for variant jiocodes If packJioCodes could also be passed, need to modify the logic of this api
    List<String> merchantCohorts = new ArrayList<>();
    String merchantState = "";
    String merchantPinCode = "";
    String merchantRegion = "";

    List<StateMaster> stateDetails = stateMasterRepository.findAll();
    Map<String, String> states = new HashMap<>();
    Set<String> stateCodes = new HashSet<>();
    for (StateMaster sm : stateDetails) {
      states.put(sm.getName().toUpperCase(), sm.getCode());
      stateCodes.add(sm.getCode());
    }
    if (merchant != null && merchant.getData() != null && merchant.getData().getCustomAttributes() != null &&
      merchant.getData().getCustomAttributes().getRegionalCode() != null) {
      merchantRegion = merchant.getData().getCustomAttributes().getRegionalCode();
    }
    if (merchant.getData().getCohorts() != null && !merchant.getData().getCohorts().isEmpty()) {
      for (MerchantCohort mcd : merchant.getData().getCohorts()) {
        if (mcd.getIsMappingActive()) {
          merchantCohorts.add(mcd.getCohort().getCohortName().toUpperCase());
        }
      }
    } else {
      logger.atInfo().log("The merchant does not belong to any cohort");
    }
    if (merchant != null && merchant.getData() != null && merchant.getData().getAddresses() != null
      && !merchant.getData().getAddresses().isEmpty()) {

      for (MerchantAddress ma : merchant.getData().getAddresses()) {
        if (ma.getAddress() != null &&
          com.jio.dms.pricing.ajio.constant.CommonConstant.OB_ADDRESS_TYPE.equalsIgnoreCase(ma.getAddress().getAddressType())) {
          if (stateCodes.contains(ma.getAddress().getState()))
            merchantState = ma.getAddress().getState().trim();
          else {
            merchantState = states.get(ma.getAddress().getState().trim().toUpperCase());
          }
        }
      }
      if (merchantState != null && !merchantState.isEmpty()
        && !merchantState.isBlank() && merchantState.equalsIgnoreCase("")) {
        merchantState = merchant.getData().getAddresses().get(0).getAddress() != null ?
          merchant.getData().getAddresses().get(0).getAddress().getState() : "";
      }

    }
    if (merchant != null && merchant.getData() != null && merchant.getData().getAddresses() != null
      && !merchant.getData().getAddresses().isEmpty()) {
      for (MerchantAddress ma : merchant.getData().getAddresses()) {
        if (ma.getAddress() != null &&
          com.jio.dms.pricing.ajio.constant.CommonConstant.OB_ADDRESS_TYPE.equalsIgnoreCase(ma.getAddress().getAddressType())) {
          merchantPinCode = ma.getAddress().getPincode().trim();
        }
      }
      if (merchantPinCode != null && merchantPinCode.equalsIgnoreCase("")) {
        merchantPinCode = merchant.getData().getAddresses().get(0).getAddress() != null ?
          merchant.getData().getAddresses().get(0).getAddress().getPincode() : "";
      }
    }

    List<DistSellingPriceRespDTO> eligiblePrice = new ArrayList<>();

    for (String jio : jioCodes) {
      logger.atInfo().addKeyValue("jiocode", jio).log("Computing prices for jioCode");
      Optional<PrecomputedData> precomputedDatas = precomputedDataRepository.findFirstByJioCodeAndTenant(jio, Tenant.AJIO_DIST);
      List<DistSellingPriceDTO> distPrices;

      if (precomputedDatas.isEmpty() || precomputedDatas.get().getData() == null
        || precomputedDatas.get().getData().distPrices.isEmpty()) {
        logger.atInfo().log("No price computation available for this distributor");
        continue;
      }
      distPrices = precomputedDatas.get().getData().getDistPrices();

      List<DistSellingPriceDTO> defaultPrice = new ArrayList<>();
      List<DistSellingPriceDTO> pinPrice = new ArrayList<>();
      List<DistSellingPriceDTO> regionPrice = new ArrayList<>();
      List<DistSellingPriceDTO> statePrice = new ArrayList<>();
      List<DistSellingPriceDTO> merchantCohortPrice = new ArrayList<>();

      for (DistSellingPriceDTO prices : distPrices) {
        if (prices.getServLevel() != null && prices.getServLevel().equals(ServiceabilityLevel.PINCODE))
          pinPrice.add(prices);
        if (prices.getServLevel() != null && prices.getServLevel().equals(ServiceabilityLevel.REGION))
          regionPrice.add(prices);
        if (prices.getServLevel() != null && prices.getServLevel().equals(ServiceabilityLevel.STATE))
          statePrice.add(prices);
        if (prices.getServLevel() != null && prices.getServLevel().equals(ServiceabilityLevel.MERCHANTCOHORT))
          merchantCohortPrice.add(prices);

        if(prices.getServLevel() == null) {
          defaultPrice.add(prices);
        }
      }

      // Priority order will be Merchant Cohort > Pin code > Region > State
      DistSellingPriceDTO finalPrice = null;
      boolean gotFinalPrice = false;
      if (!merchantCohortPrice.isEmpty()) {
        if (merchantCohortPrice.size() == 1 && merchantCohorts.contains(merchantCohortPrice.get(0).getMerchantCohort().toUpperCase()))
          finalPrice = merchantCohortPrice.get(0);
        else {
          for (DistSellingPriceDTO dto : merchantCohortPrice) {
            if (merchantCohorts.contains(dto.getMerchantCohort().toUpperCase())) {
              if (finalPrice == null)
                finalPrice = dto;
              else {
                if (dto.getRuleUploadedAt() > finalPrice.getRuleUploadedAt())
                  finalPrice = dto;
              }
            }
          }
        }
      }

      if (finalPrice != null && !gotFinalPrice) {
        eligiblePrice.add(convertToPdPResponse(finalPrice));
        gotFinalPrice = true;
      }
      else{
        if (!pinPrice.isEmpty()) {
          if (pinPrice.size() == 1 && pinPrice.get(0).getPincode().contains(merchantPinCode))
            finalPrice = pinPrice.get(0);
          else {
            for (DistSellingPriceDTO dto : pinPrice) {
              if (dto.getPincode().contains(merchantPinCode)) {
                if (finalPrice == null)
                  finalPrice = dto;
                else {
                  if (dto.getRuleUploadedAt() > finalPrice.getRuleUploadedAt())
                    finalPrice = dto;
                }
              }
            }
          }
        }
      }

      if (finalPrice != null && !gotFinalPrice) {
        eligiblePrice.add(convertToPdPResponse(finalPrice));
        gotFinalPrice = true;
      } else {
        if (!regionPrice.isEmpty()) {
          if (regionPrice.size() == 1 && regionPrice.get(0).getRegion().contains(merchantRegion))
            finalPrice = regionPrice.get(0);
          else {
            for (DistSellingPriceDTO dto : regionPrice) {
              if (dto.getRegion().contains(merchantRegion)) {
                if (finalPrice == null)
                  finalPrice = dto;
                else {
                  if (dto.getRuleUploadedAt() > finalPrice.getRuleUploadedAt())
                    finalPrice = dto;
                }
              }
            }
          }
        }
      }

      if (finalPrice != null && !gotFinalPrice) {
        eligiblePrice.add(convertToPdPResponse(finalPrice));
        gotFinalPrice = true;
      } else {
        if (!statePrice.isEmpty()) {
          if (statePrice.size() == 1 && statePrice.get(0).getState().contains(merchantState))
            finalPrice = statePrice.get(0);
          else {
            for (DistSellingPriceDTO dto : statePrice) {
              if (dto.getState().contains(merchantState)) {
                if (finalPrice == null)
                  finalPrice = dto;
                else {
                  if (dto.getRuleUploadedAt() > finalPrice.getRuleUploadedAt())
                    finalPrice = dto;
                }
              }
            }
          }
        }
      }

      if (finalPrice != null && !gotFinalPrice)
        eligiblePrice.add(convertToPdPResponse(finalPrice));

      if (finalPrice == null)
        eligiblePrice.add(convertToPdPResponse(defaultPrice.get(0)));
    }
    return eligiblePrice;
  }

  // Step 4: Build Response DTO
  private PricesResponseDTO buildDistResponse(PricesRequestDTO req, List<DistSellingPriceRespDTO> pricesList) {
    logger.atInfo().log("Building Response DTO");
    return PricesResponseDTO.builder()
      .merchantId(req.getMerchantId())
      .distPriceInfo(pricesList)
      .build();
  }

  private PricesResponseDTO buildDistResponseBothPrices(PricesRequestDTO req, List<PriceInfoDTO> pricesList,
                                                        List<DistSellingPriceRespDTO> pricesListDist) {
    logger.atInfo().log("Building Response DTO");
    return PricesResponseDTO.builder()
      .merchantId(req.getMerchantId())
      .priceInfo(pricesList)
      .distPriceInfo(pricesListDist)
      .build();
  }

  private DistSellingPriceRespDTO convertToPdPResponse(DistSellingPriceDTO dto) {
    return DistSellingPriceRespDTO.builder()
            .jioCode(dto.getJioCode())
            .retailerMarginType(dto.getRetailerMarginType())
            .retailerMargin(dto.getRetailerMargin())
            .retailerMarginValue(dto.getRetailerMarginValue())
            .addSchemeType(dto.getAddSchemeType())
            .addScheme(dto.getAddScheme())
            .finalDistMarginType(dto.getFinalDistMarginType())
            .finalDistMargin(dto.getFinalDistMargin())
            .finalDistMarginValue(dto.getFinalDistMarginValue())
            .taxType(dto.getTaxType())
            .tax(dto.getTax())
            .rlp(dto.getRlp())
            .landingPrice(dto.getLandingPrice())
            .distMarginPrice(dto.getDistMarginPrice())
            .mrp(dto.getMrp())
            .ptdWithScaledGST(dto.getPtdWithScaledGST())
            .ptdWithCorrectGST(dto.getPtdWithCorrectGST())
            .retailerSchemeAmt(dto.getRetailerSchemeAmt())
            .absolutePrice(dto.getAbsolutePrice())
            .strikeOutPrice(dto.getStrikeOutPrice())
            .gstScaledDownValue(dto.getGstScaledDownValue())
            .taxGstPercentage(dto.getTaxGstPercentage())
            .mrpWithoutGst(dto.getMrpWithoutGst())
            .build();
  }

  @Override
  public void processRulesAndRecompute() throws OperationFailedException {
    Long fifteenMinutesFromNow = System.currentTimeMillis() + FIFTEEN_MINUTES_IN_MS;
    List<PromotionRules> expiredRules = promotionRulesRepository.findByActiveAndDuplicateAndEndDateLessThan(true, false, System.currentTimeMillis());
    List<PromotionRules> startingRules = promotionRulesRepository.findByActiveAndDuplicateAndStartDateLessThanAndEndDateGreaterThan(
      false,
      false,
      fifteenMinutesFromNow,
      fifteenMinutesFromNow);

    expiredRules.forEach(rule -> {
      rule.setActive(false);
    });
    startingRules.forEach(rule -> {
      rule.setActive(true);
    });


    List<PromotionRules> combinedList = new ArrayList<>(expiredRules);
    combinedList.addAll(startingRules);

    promotionRulesRepository.saveAll(combinedList);

    Set<PromotionRules> rulesToCheckWhichAllProductsGotAffected = combinedList.stream().collect(Collectors.toSet());

    try {
      recomputePriceOnNewRulesProcessor.reComputePriceForRulesCron(rulesToCheckWhichAllProductsGotAffected);
    } catch (Exception e) {
      throw new OperationFailedException("Unable to disable expired rules." + e.getMessage());
    }
  }

  @Override
  public void processTDAndRecompute() throws OperationFailedException {

    final int pageLimit = 100;
    int pageNumber = 0;
    Pageable pageable = pageLimit == 0 ? Pageable.unpaged() : PageRequest.of(pageNumber, pageLimit);
    Page<PromotionalTradeDiscount> page = promotionalTradeDiscountRepository.findAll(pageable);
    while (page.hasNext()) {
      processBatch(page.getContent());
      pageable = PageRequest.of(++pageNumber, pageLimit);
      page = promotionalTradeDiscountRepository.findAll(pageable);
    }
    processBatch(page.getContent());
  }

  private void processBatch(List<PromotionalTradeDiscount> tdList) throws OperationFailedException {
    try {
      Set<String> jioCodesToBeRecomputed = new HashSet<>();
      long currentTimeMillis = System.currentTimeMillis();
      long oneMinuteAgo = currentTimeMillis - ONE_MINUTE_IN_MS;
      long fifteenMinutesAhead = currentTimeMillis + FIFTEEN_MINUTES_IN_MS;
      for (PromotionalTradeDiscount item : tdList) {
        PromotionalTradeDiscount itemClone = SerializationUtils.clone(item);
        boolean needsRecomputation = false;
        boolean needsUpdateRecord = false;
        List<TdPacks> packs = item.getPacks();
        List<TdPacks> packsToBeRemoved = new ArrayList<>();
        List<TdPacks> newPacksToBeAdded = new ArrayList<>();
        for (TdPacks pack : packs) {
          TradeDiscount td = pack.getTds();
          if (td != null && td.getEndDate() != null && td.getEndDate() < currentTimeMillis) {
            packsToBeRemoved.add(pack);
            newPacksToBeAdded.add(TdPacks.builder().packJioCode(pack.getPackJioCode()).build());
            needsRecomputation = true;
            needsUpdateRecord = true;
          }
          if (td != null && td.getStartDate() != null && td.getStartDate() > oneMinuteAgo && td.getStartDate() < fifteenMinutesAhead)
            needsRecomputation = true;
        }
        if (needsRecomputation)
          jioCodesToBeRecomputed.add(item.getJioCode());
        if (needsUpdateRecord) {
          packs.removeAll(packsToBeRemoved);
          packs.addAll(newPacksToBeAdded);
          itemClone.setPacks(packs);
          promotionalTradeDiscountRepository.save(itemClone);
        }
      }
      recomputePriceOnNewRulesProcessor.reComputePriceForTdChanges(jioCodesToBeRecomputed);
    } catch (Exception e) {
      logger.atError().log("Unable to disable expired TD", e);
      throw new OperationFailedException("Unable to disable expired TD." + e.getMessage());
    }

  }

  // Test API to be removed later since we dont have dev access
  @Override
  public ResponseDTO getDetails(String table, String filter) {
    if (filter.equalsIgnoreCase("all")) {
      if (table.equalsIgnoreCase("brand")) {
        List<BrandMapping> brandMappingOptional = (List<BrandMapping>) brandMappingRepository.findAll();
        return ResponseDTO.builder()
          .statusCode(CommonConstant.SUCCESS)
          .data(brandMappingOptional)
          .build();
      }

      if (table.equalsIgnoreCase("department")) {
        List<DepartmentMapping> departmentMappingList = (List<DepartmentMapping>) departmentMappingRepository.findAll();

        return ResponseDTO.builder()
          .statusCode(CommonConstant.SUCCESS)
          .data(departmentMappingList)
          .build();
      }

      if (table.equalsIgnoreCase("l3")
        || table.equalsIgnoreCase("l2")
        || table.equalsIgnoreCase("l1")) {
        List<CategoryMapping> categoryMappingOptional =
          (List<CategoryMapping>) categoryMappingRepository.findAll();
        return ResponseDTO.builder()
          .statusCode(CommonConstant.SUCCESS)
          .data(categoryMappingOptional)
          .build();
      }
      if (table.equalsIgnoreCase("templateTagMapping")) {
        List<TemplateTagMapping> tt = (List<TemplateTagMapping>) templateTagRepository.findAll();
        return ResponseDTO.builder().statusCode(CommonConstant.SUCCESS).data(tt).build();
      }
      if (table.equalsIgnoreCase("product")) {
        List<Products> p = productsRepository.findAll();
        for (Products pp : p) {
          pp.setCreatedDate(null);
          pp.setLastModifiedDate(null);
        }
        return ResponseDTO.builder().statusCode(CommonConstant.SUCCESS).data(p).build();
      }

      if (table.equalsIgnoreCase("rules")) {
        List<PromotionRules> p = promotionRulesRepository.findAll();
        return ResponseDTO.builder().statusCode(CommonConstant.SUCCESS).data(p).build();
      }
      if (table.equalsIgnoreCase("precomputedPrices")) {
        List<PrecomputedData> p = precomputedDataRepository.findAll();
        for (PrecomputedData pc : p) {
          pc.setCreatedDate(null);
          pc.setLastModifiedDate(null);
          // pc.setEpochPush(pc.getPushedAt().toInstant(ZoneOffset.UTC).getEpochSecond());
          pc.setPushedAt(null);
//          if (pc.getData() != null
//            && pc.getData().getSellingPrices() != null
//            && !pc.getData().getSellingPrices().isEmpty()) {
//            for (SellingPriceDTO s : pc.getData().getSellingPrices()) {
//              s.setUpdatedTime(null);
//            }
//          }
        }
        return ResponseDTO.builder().statusCode(CommonConstant.SUCCESS).data(p).build();
      }
      if (table.equalsIgnoreCase("productPrice")) {
        List<ProductPrice> p = productPriceRepository.findAll();
        return ResponseDTO.builder().statusCode(CommonConstant.SUCCESS).data(p).build();
      }
      if (table.equalsIgnoreCase("td")) {
        List<PromotionalTradeDiscount> p = tdRep.findAll();

//                for (PromotionalTradeDiscount ptd : p) {
//                    for (TradeDiscount td : ptd.getTradeDiscounts()) {
//                        td.setStartDate(null);
//                        td.setEndDate(null);
//                    }
//                }
        return ResponseDTO.builder().statusCode(CommonConstant.SUCCESS).data(p).build();
      }

      if (table.equalsIgnoreCase("audit")) {
        List<RuleProcessAudit> p = ruleProcessAuditRepository.findAll();
        return ResponseDTO.builder().statusCode(CommonConstant.SUCCESS).data(p).build();
      }

      if (table.equalsIgnoreCase("auditLog")) {
        List<RulesAuditLog> p = ruleAuditLogRepository.findAll();
        return ResponseDTO.builder().statusCode(CommonConstant.SUCCESS).data(p).build();
      }
      if (table.equalsIgnoreCase("jioCodePriceComputationLog")) {
        List<JioCodePriceComputationLog> p = jioCodePriceComputationLogRepository.findAll();
        return ResponseDTO.builder().statusCode(CommonConstant.SUCCESS).data(p).build();
      }

    }

    if (table.equalsIgnoreCase("brand")) {
      Optional<BrandMapping> brandMappingOptional = brandMappingRepository.findByBrandUID(filter);
      return ResponseDTO.builder()
        .statusCode(CommonConstant.SUCCESS)
        .data(brandMappingOptional.get())
        .build();
    }

    if (table.equalsIgnoreCase("department")) {
      Optional<DepartmentMapping> departmentMapping = departmentMappingRepository.findByDepartmentUID(Integer.valueOf(filter));

      return ResponseDTO.builder()
        .statusCode(CommonConstant.SUCCESS)
        .data(departmentMapping.get())
        .build();
    }

    if (table.equalsIgnoreCase("l3")) {
      Optional<CategoryMapping> categoryMappingOptional =
        categoryMappingRepository.findByL3CategorySlug(filter);
      return ResponseDTO.builder()
        .statusCode(CommonConstant.SUCCESS)
        .data(categoryMappingOptional.get())
        .build();
    }
    if (table.equalsIgnoreCase("l1")) {
      Optional<CategoryMapping> categoryMappingOptional =
        categoryMappingRepository.findByL1CategorySlug(filter);
      return ResponseDTO.builder()
        .statusCode(CommonConstant.SUCCESS)
        .data(categoryMappingOptional.get())
        .build();
    }
    /*if (table.equalsIgnoreCase("product")) {
      Optional<Products> p = productsRepository.findFirstByJioCode(filter);
      p.get().setCreatedDate(null);
      p.get().setLastModifiedDate(null);
      return ResponseDTO.builder().statusCode(CommonConstant.SUCCESS).data(p.get()).build();
    }*/
    if (table.equalsIgnoreCase("precomputedPrices")) {
      try {
        List<PrecomputedData> list = precomputedDataRepository.findByJioCode(filter);
        List<PrecomputedData> resultList = new ArrayList<>();
        list.forEach(p -> {
          PrecomputedData result;
          result =
            PrecomputedData.builder()
              .data(p.getData())
              .jioCode(p.getJioCode())
              .build();
          result.setCreatedDate(null);
          result.setLastModifiedDate(null);
          result.setEpochPush(System.currentTimeMillis());
          result.setPushedAt(null);

//          for (SellingPriceDTO s : result.getData().getSellingPrices()) {
//            s.setUpdatedTime(null);
//          }

          resultList.add(result);
        });
        return ResponseDTO.builder().statusCode(CommonConstant.SUCCESS).data(resultList).build();
      } catch (Exception e) {
        return ResponseDTO.builder()
          .statusCode(CommonConstant.FAILURE)
          .data(e.getMessage())
          .build();
      }
    }
    if (table.equalsIgnoreCase("productPrice")) {
      List<ProductPrice> p =
        productPriceRepository.findAllByJioCodeIn(Collections.singletonList(filter));
      return ResponseDTO.builder().statusCode(CommonConstant.SUCCESS).data(p).build();
    }
    return ResponseDTO.builder().statusCode(CommonConstant.SUCCESS).data("nothing matched").build();
  }

  @Override
  public PricesResponseDTO getPricesV2(PricesRequestDTO pricesRequestDTO) throws OperationFailedException {
    logger.atInfo()
            .log("fetching dist prices for merchantId : {}, jioCodes : {}", pricesRequestDTO.getMerchantId(), pricesRequestDTO.getJioCode());
    validateTenant(pricesRequestDTO.getTenant());
    List<String> jioCodes = extractJioCodes(pricesRequestDTO);
    MerchantDetailResponse merchant = getMerchantDetails(pricesRequestDTO.getMerchantId());
    List<DistSellingPriceRespDTO> distSellingPriceRespDTOS = processDistPrices(jioCodes, merchant, pricesRequestDTO.getPackJioCode());
    PricesResponseDTO pricesResponseDTO = PricesResponseDTO.builder()
            .merchantId(pricesRequestDTO.getMerchantId())
            .message("successfully fetched dist prices")
            .distPriceInfo(distSellingPriceRespDTOS)
            .build();
    return pricesResponseDTO;
  }

  private void validateTenant(String tenant) {
    if (!tenant.equals(CommonConstant.AJIO_DIST)) {
      throw new RuntimeException("provided tenant isn't supported");
    }
  }

  @Override
  public ResponseDTO approveImpactPromotionRules(ApproveImpactPromotionRulesRequestDTO request) throws OperationFailedException {
    List<ImpactPromotionRules> rulesFromImpactTableForActivation = new ArrayList<>();
    validateImpactPromotionRules(request, rulesFromImpactTableForActivation);
    List<PromotionRules> rulesForActivation = impactPromotionRuleMapper.mapToList(rulesFromImpactTableForActivation);
    try {
      deactivateExistingDuplicateRules(rulesForActivation);
      promotionRulesRepository.saveAll(rulesForActivation);
      Optional<FileDataRequestLog> fileDataRequestLogOptional = fileDataRequestLogRepository.findByShortCode(request.getSheetId());
      if (fileDataRequestLogOptional.isPresent()) {
        FileDataRequestLog fileDataRequestLog = fileDataRequestLogOptional.get();
        fileDataRequestLog.setStatus(FileProcessingStatus.IMPACT_SHEET_APPLIED);
        fileDataRequestLogRepository.save(fileDataRequestLog);
      }
      return ResponseDTO.builder()
              .statusCode(CommonConstant.SUCCESS)
              .message("Rules approved successfully")
              .build();
    } catch (Exception e) {
      logger.atError()
              .addKeyValue("ruleId", request.getSheetId())
              .log("An error occurred while approving impact promotion rules");
      throw new OperationFailedException("An error occurred while approving impact promotion rules");
    }
  }


  private void validateImpactPromotionRules(ApproveImpactPromotionRulesRequestDTO request, List<ImpactPromotionRules> impactPromotionRules)
          throws OperationFailedException {
    if (request.getSheetId() == null || StringUtils.isBlank(request.getSheetId())) {
      logger.atError()
              .addKeyValue("ruleId", request.getSheetId())
              .log("Validation failed while applying impact promotion rules: Rule Id is required");
      throw new OperationFailedException("Rule Id is required");
    }
    Optional<FileDataRequestLog> fileDataRequestLogOptional = fileDataRequestLogRepository.findByShortCode(request.getSheetId());
    if (fileDataRequestLogOptional.isEmpty()) {
      logger.atError()
              .addKeyValue("sheetId", request.getSheetId())
              .log("Validation failed while applying impact promotion rules: File Data Request Log not found");
      throw new OperationFailedException("File Data Request Log not found");
    }
    FileDataRequestLog fileDataRequestLog = fileDataRequestLogOptional.get();

    if (!fileDataRequestLog.getStatus().equals(FileProcessingStatus.IMPACT_PROCESSING_COMPLETE)) {
      logger.atError()
              .addKeyValue("sheetId", request.getSheetId())
              .log("Validation failed while applying impact promotion rules: File Data Request Log is not in impact complete status");
      throw new OperationFailedException("File not in impact complete status");
    }
    if (StringUtils.isBlank(request.getSheetId())) {
      logger.atError()
              .addKeyValue("sheetId", request.getSheetId())
              .log("Validation failed while applying impact promotion rules: File path not found");
      throw new OperationFailedException("File path not found");
    }
    Optional<List<ImpactPromotionRules>> rulesOptional = impactPromotionRulesRepository.findAllBySheetId(request.getSheetId());
    if (rulesOptional.isEmpty() || CollectionUtils.isEmpty(rulesOptional.get())) {
      logger.atError()
              .addKeyValue("ruleId", request.getSheetId())
              .log("Validation failed while applying impact promotion rules: Rules not found");
      throw new OperationFailedException("Rules not found");
    }
    impactPromotionRules.addAll(rulesOptional.get());
  }

  private void deactivateExistingDuplicateRules(List<PromotionRules> rulesForActivation) {
    for (PromotionRules newRule : rulesForActivation) {
      List<String> svList = new ArrayList<>(newRule.getServiceabilityValue());
      List<PromotionRules> existingRules = promotionRulesRepository.getConflictingRules(
              newRule.getL1(), newRule.getL2(), newRule.getL3(), newRule.getBrand(), newRule.getStyle(),
              newRule.getUserGroup(), newRule.getServiceabilityLevel(), svList);
      for (PromotionRules existingRule : existingRules) {
        if (CommonUtil.isDateRangeConflicting(existingRule.getStartDate(), existingRule.getEndDate(), newRule.getStartDate(), newRule.getEndDate())) {
          logger.atInfo().log("New Rule : " + newRule.getId() + " Existing Rule : " + existingRule.getId() + " Conflicting. Hence deactivating existing one.");
          existingRule.setDuplicate(true);
          promotionRulesRepository.save(existingRule);
        } else {
          logger.atInfo().log("New Rule row : " + newRule.getId() + " Existing Rule : " + existingRule.getId() + " Conflicting. But dates are not overlapping. Hence not deactivating.");
        }
      }
    }
  }


}
