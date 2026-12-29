package com.jio.dms.pricing.ajio.orchestrator;

import com.fynd.dms.constants.CommonConstants;
import com.jio.dms.pricing.ajio.constant.CommonConstant;
import com.jio.dms.pricing.ajio.model.AjioPricingDTO;
import com.jio.dms.pricing.ajio.model.VMSPricingDTO;
import com.jio.dms.pricing.ajio.repository.PackVariantRepository;
import com.jio.dms.pricing.ajio.repository.model.PackVariant;
import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.ingestor.ProcessPriceProducer;
import com.jio.dms.pricing.platform.ingestor.dto.ProcessPriceDTO;
import com.jio.dms.pricing.platform.orchestrator.BaseOrchestrator;
import com.jio.dms.pricing.platform.processor.Processor;
import com.jio.dms.pricing.platform.repository.ProductsRepository;
import com.jio.dms.pricing.platform.repository.model.Products;
import com.jio.dms.pricing.platform.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component @RequiredArgsConstructor @Slf4j public class AjioOrchestrator implements BaseOrchestrator<AjioPricingDTO, Boolean> {

    private static final Logger logger = LoggerFactory.getLogger(AjioOrchestrator.class.getName());
    private final Processor<VMSPricingDTO> vmsPriceDataProcessor;
    private final Processor<VMSPricingDTO> vmsPackVariantDataProcessor;
    private final PackVariantRepository packVariantRepository;
    private final ProductsRepository productsRepository;
    private final ProductService productService;
    @Autowired private ProcessPriceProducer processPriceProducer;

    @Override public Boolean mediate(AjioPricingDTO data) {
        VMSPricingDTO vmsPricingDTO = data.getVmsPricingDTO();
        logger.atInfo().addKeyValue("jiocode", data.getJioCode()).log("orchestrator : processing");
        vmsPriceDataProcessor.process(vmsPricingDTO);
        vmsPackVariantDataProcessor.process(vmsPricingDTO);
        logger.atInfo().addKeyValue("jiocode", data.getJioCode()).log("orchestrator : processing completed");
        String packJioCode = vmsPricingDTO.getListingPriceInfo().getBody().getInventory().getJiooCode();
        logger.atInfo().addKeyValue("jiocode", packJioCode).log("orchestrator : packjiocode ");
        Optional<PackVariant> packVariant = packVariantRepository.findByPackJioCode(packJioCode);
        logger.atInfo().addKeyValue("packVariant", packVariant).log("orchestrator : packVariant");
        if (packVariant.isPresent()) {
            logger.atInfo().log("variant present");
            for (String jioCode : packVariant.get().getVariantJioCode()) {
                logger.atInfo().addKeyValue("jiocode", packJioCode).log("processing price for pack");
                processPriceProducer.sendMessage(ProcessPriceDTO.builder().jioCode(jioCode).tenant(Tenant.AJIO_B2B.toString()).build(), String.valueOf(System.currentTimeMillis()));
            }
        }
        logger.atInfo().addKeyValue("jiocode", packJioCode).log("Processing price for pack");
        logger.atInfo().log("Pushing to KAFKA");
        processPriceProducer.sendMessage(ProcessPriceDTO.builder().jioCode(packJioCode).tenant(Tenant.AJIO_B2B.toString()).build(), String.valueOf(System.currentTimeMillis()));
        Optional<Products> virtualDistProduct = productsRepository.findByPackJioCodeAndPackCategory(packJioCode, CommonConstant.VIRTUAL);
        if (virtualDistProduct.isPresent()) {
            processPriceProducer.sendMessage(ProcessPriceDTO.builder().jioCode(virtualDistProduct.get().getJioCode()).tenant(Tenant.AJIO_DIST.toString()).build(), String.valueOf(System.currentTimeMillis()));
        } else {
            if (data.getVmsPricingDTO().getListingPriceInfo().getBody().isRRLEntity() && productService.isPack(packJioCode, CommonConstants.AJIO_DIST)) {
                processPriceProducer.sendMessage(ProcessPriceDTO.builder().jioCode(packJioCode).tenant(Tenant.AJIO_DIST.toString()).build(), String.valueOf(System.currentTimeMillis()));
            }
        }
        return true;
    }

    @Override public String getType() {
        return "AjioOrchestrator";
    }
}
