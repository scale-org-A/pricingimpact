package com.jio.dms.pricing.ajio.ingestor.webhook;

import com.jio.dms.pricing.ajio.model.AjioPricingDTO;
import com.jio.dms.pricing.ajio.model.VMSDataDTO;
import com.jio.dms.pricing.ajio.model.VMSPricingDTO;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.ingestor.Consumer;
import com.jio.dms.pricing.platform.model.ResponseDTO;
import com.jio.dms.pricing.platform.orchestrator.OrchestratorFactory;
import com.jio.dms.pricing.platform.repository.FyndAndVMSFeedRepository;
import com.jio.dms.pricing.platform.repository.TenantDataConfigurationRepository;
import com.jio.dms.pricing.platform.repository.model.FyndAndVMSFeed;
import com.jio.dms.pricing.platform.util.CommonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Component
@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/dms/pricing/webhook/api/v1/ajio")
public class AjioPriceDataConsumer implements Consumer<ResponseDTO, VMSDataDTO> {

  private static final Logger logger = LoggerFactory.getLogger(AjioPriceDataConsumer.class.getName());
  private final OrchestratorFactory<AjioPricingDTO, Boolean> orchestratorFactory;
  @Value("${instance.orchestrator.AJIO_B2B}")
  String orchestrator;
  @Autowired
  private TenantDataConfigurationRepository tenantDataConfigurationRepository;
  @Autowired
  private FyndAndVMSFeedRepository fyndAndVMSFeedRepository;

  @Override
  @PostMapping
  public ResponseDTO consume(@RequestBody VMSDataDTO data) {
    logger.atInfo()
        .addKeyValue("payload", data.getPrice())
        .log("PRICE FEED RECEIVED : Received price for ajio");
    VMSPricingDTO vmsPricingDTO = data.getPrice();
    persistInDB(vmsPricingDTO);
    AjioPricingDTO ajioPricingDTO = AjioPricingDTO.builder().vmsPricingDTO(vmsPricingDTO).build();
    try {
      if (!tenantDataConfigurationRepository.findFirstByTenantAndInMigrationPeriod(CommonConstant.AJIO_B2B, true).isPresent()) {
        validate(vmsPricingDTO);
        orchestratorFactory.getOrchestratorInstance(orchestrator).mediate(ajioPricingDTO);
      } else {
        logger.atError()
            .log("Tenant is in data migration mode, can't consume new pricing feed via webhook");
        ResponseDTO.builder()
            .message("Tenant is in data migration mode, can't consume new pricing feed via webhook")
            .statusCode(HttpStatus.NOT_FOUND.value())
            .build();
      }
    } catch (Exception e) {
      logger.atError()
          .addKeyValue("priceDTO", vmsPricingDTO)
          .log("Feed invalid and rejected", e);
    }
    return ResponseDTO.builder()
        .message("SUCCESS")
        .statusCode(HttpStatus.OK.value())
        .requestId(vmsPricingDTO.getListingPriceInfo().getHeader().getRequestId())
        .build();
  }

  private void persistInDB(VMSPricingDTO vmsPricingDTO) {
    FyndAndVMSFeed fyndAndVMSFeed = FyndAndVMSFeed.builder().jioCode(vmsPricingDTO.getListingPriceInfo().getBody().getInventory().getJiooCode()).data(vmsPricingDTO).event(CommonConstant.VMS_FEED).build();
    fyndAndVMSFeedRepository.save(fyndAndVMSFeed);
  }

  private void validate(VMSPricingDTO vmsPricingDTO) throws OperationFailedException {
    if (!isConsumableFeed(vmsPricingDTO)) {
      throw new OperationFailedException("Price feed invalid for jiocode");
    }
  }

  private boolean isConsumableFeed(VMSPricingDTO vmsPricingDTO) {
    VMSPricingDTO.ListingPriceInfo.ListingHeader listingHeader = vmsPricingDTO.getListingPriceInfo().getHeader();
    VMSPricingDTO.ListingPriceInfo.ListingBody body = vmsPricingDTO.getListingPriceInfo().getBody();

    return isHeaderPresent(listingHeader) && checkRRLEntity(body) && isJioCodePresent(body.getInventory()) &&
        isDatePresent(body.getInventory()) && isPriceTypePresent(body.getInventory()) && body.isPriceChanged();
  }

  private boolean isPriceTypePresent(VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory inventory) {
    for (VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory.ListingPrice price : inventory.getPrice()) {
      if (CommonUtil.isNullOrBlank(price.getPriceType())) {
        logger.atError()
            .log("PRICE FEED RECEIVED : Price Type null/invalid");
        return false;
      }
    }

    return true;
  }

  private boolean isDatePresent(VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory inventory) {
    for (VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory.ListingPrice price : inventory.getPrice()) {
      if (CommonUtil.isNullOrBlank(price.getStartDate()) || CommonUtil.isNullOrBlank(price.getEndDate())) {
        logger.atError()
            .log("PRICE FEED RECEIVED : Start or end date null/blank");
        return false;
      }
    }
    return true;
  }

  private boolean isJioCodePresent(VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory inventory) {
    if (CommonUtil.isNullOrBlank(inventory.getJiooCode())) {
      logger.atError()
          .log("PRICE FEED RECEIVED : JioCode is null/blank");
      return false;
    }
    if (inventory.getSellerPackVariantPrices() != null) {
      for (VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory.SellerPackVariantPrices pack : inventory.getSellerPackVariantPrices()) {
        if (CommonUtil.isNullOrBlank(pack.getJiooCode())) {
          logger.atError().log("PRICE FEED RECEIVED : Variant JioCode is null/blank");
          return false;
        }
      }
    }
    return true;
  }

  private boolean checkRRLEntity(VMSPricingDTO.ListingPriceInfo.ListingBody body) {
    if (body.isRRLEntity()) {
      return true;
    }
    if (!body.isRRLEntity() && body.getInventory() != null && ("JIT").equals(body.getInventory().getFulfillmentTypeOfSeller())) {
      return true;
    }
    logger.atError()
        .log("PRICE FEED RECEIVED : RRLEntity and fulfillment type mismatch");
    return false;
  }

  private boolean isHeaderPresent(VMSPricingDTO.ListingPriceInfo.ListingHeader listingHeader) {
    return !(CommonUtil.isNullOrBlank(listingHeader.getActionType())
        || CommonUtil.isNullOrBlank(listingHeader.getVersion())
        || CommonUtil.isNullOrBlank(listingHeader.getTarget())
        || CommonUtil.isNullOrBlank(listingHeader.getTransactionId())
        || CommonUtil.isNullOrBlank(listingHeader.getTimestamp())
    );
  }
}
