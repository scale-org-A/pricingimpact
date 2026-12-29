package com.jio.dms.pricing.platform.controller;

import com.jio.dms.pricing.ajio.handler.metadata.scheduler.AjioUpdateMetadataScheduler;
import com.jio.dms.pricing.ajio.service.RulesService;
import com.jio.dms.pricing.ajio.service.impl.AjioDistImpactGenerationServiceImpl;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.enums.FileProcessingStatus;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.ingestor.ProcessPriceProducer;
import com.jio.dms.pricing.platform.ingestor.dto.ProcessPriceDTO;
import com.jio.dms.pricing.platform.model.PricesRequestDTO;
import com.jio.dms.pricing.platform.model.PricesResponseDTO;
import com.jio.dms.pricing.platform.model.ResponseDTO;
import com.jio.dms.pricing.platform.processor.ImpactSheetGeneratorCron;
import com.jio.dms.pricing.platform.repository.*;
import com.jio.dms.pricing.platform.repository.model.FileDataRequestLog;
import com.jio.dms.pricing.platform.repository.model.ItemDetails;
import com.jio.dms.pricing.platform.repository.model.Products;
import com.jio.dms.pricing.platform.repository.model.StateMaster;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

@RestController
@RequestMapping("/dms/pricing/api")
@AllArgsConstructor
public class RulesController {

  private static final Logger logger = Logger.getLogger(RulesController.class.getName());
  private RulesService rulesService;
  private StateMasterRepository stateMasterRepository;

  private AjioUpdateMetadataScheduler ajioUpdateMetadataScheduler;
  private ItemDetailsRepository itemDetailsRepository;
  private ProductsRepository productsRepository;
  private ProcessPriceProducer processPriceProducer;

  private ImpactSheetGeneratorCron impactSheetGeneratorCron;
  private final AjioDistImpactGenerationServiceImpl distImpactGenerationService;
  private final FileDataRequestLogRepository fileDataRequestLogRepository;
  private final ImpactPrecomputedDataRepository impactPrecomputedDataRepository;

  @GetMapping(value = "/v1/product/price", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<PricesResponseDTO> getPrices(
    @RequestParam String type,
    @RequestParam String merchantId,
    @RequestParam String jioCode,
    @RequestParam(required = false)
    String packJioCode
  ) {
    try {
      PricesResponseDTO response =
        rulesService.getPrices(
          PricesRequestDTO.builder()
            .type(type)
            .merchantId(merchantId)
            .jioCode(jioCode)
            .packJioCode(packJioCode)
            .build());
      return ResponseEntity.ok().body(response);

    } catch (OperationFailedException e) {
      return ResponseEntity.badRequest()
        .body(PricesResponseDTO.builder().merchantId(merchantId).message(e.getMessage()).build());
    } catch (Exception e) {
      return ResponseEntity.badRequest()
        .body(
          PricesResponseDTO.builder()
            .merchantId(merchantId)
            .message("Failed to fetch prices")
            .build());
    }
  }

  @GetMapping(value = "/v2/product/price", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<PricesResponseDTO> getPricesV2(
          @RequestParam String type,
          @RequestParam String merchantId,
          @RequestParam(required = false) String jioCode,
          @RequestParam String tenant,
          @RequestParam(required = false)
          String packJioCode
  ) {
    try {
      PricesResponseDTO response =
              rulesService.getPricesV2(
                      PricesRequestDTO.builder()
                              .type(type)
                              .merchantId(merchantId)
                              .jioCode(jioCode)
                              .packJioCode(packJioCode)
                              .tenant(tenant)
                              .build());
      return ResponseEntity.ok().body(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest()
              .body(
                      PricesResponseDTO.builder()
                              .merchantId(merchantId)
                              .message(e.getMessage())
                              .build());
    }
  }

  // This is only for test purpose as we don't have access to dev database
  @GetMapping(value = "/v1/product/test/getDetails", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseDTO getDetails(@RequestParam String table, @RequestParam String filter) {
    try {
      return rulesService.getDetails(table, filter);
    } catch (Exception e) {
      return ResponseDTO.builder()
        .statusCode(CommonConstant.FAILURE)
        .message("Unable to fetch the prices")
        .build();
    }
  }

  // TODO: TO BE DELETED
  @GetMapping(value = "/v1/product/test/pushProducts", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseDTO pushProducts() {
    try {
      int pageNo = 0;
      Pageable pageable = PageRequest.of(pageNo, 1000);
      Page<Products> page = productsRepository.findAll(pageable);
      while (page.hasNext()) {
        page = productsRepository.findAll(pageable);
        page.getContent().forEach(product -> {
          processPriceProducer.sendMessage(
            ProcessPriceDTO.builder()
              .jioCode(product.getJioCode())
              .tenant(CommonConstant.AJIO_B2B)
              .build(),
            String.valueOf(System.currentTimeMillis())
          );
        });
        pageable = PageRequest.of(++pageNo, 1000);
      }
    } catch (Exception e) {
      return ResponseDTO.builder()
        .statusCode(CommonConstant.FAILURE)
        .message("Unable to push feed")
        .build();
    }

    return ResponseDTO.builder()
      .statusCode(CommonConstant.SUCCESS)
      .message("initiated pushed")
      .build();
  }

  @PostMapping(value = "/v1/product/state/details", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseDTO addState() {
    try {
      stateMasterRepository.deleteAll();
      stateMasterRepository.save(StateMaster.builder().name("KARNATAKA").code("KA").gstCode("29").build());
      stateMasterRepository.save(StateMaster.builder().name("MAHARASHTRA").code("MH").gstCode("27").build());
      stateMasterRepository.save(StateMaster.builder().name("KERALA").code("KL").gstCode("32").build());
      stateMasterRepository.save(StateMaster.builder().name("JHARKHAND").code("JH").gstCode("20").build());
      stateMasterRepository.save(StateMaster.builder().name("LAKSHADWEEP").code("LD").gstCode("31").build());
      stateMasterRepository.save(StateMaster.builder().name("GUJARAT").code("GJ").gstCode("24").build());
      stateMasterRepository.save(StateMaster.builder().name("MANIPUR").code("MN").gstCode("14").build());
      stateMasterRepository.save(StateMaster.builder().name("MADHYA PRADESH").code("MP").gstCode("23").build());
      stateMasterRepository.save(StateMaster.builder().name("PUNJAB").code("PB").gstCode("03").build());
      stateMasterRepository.save(StateMaster.builder().name("ARUNACHAL PRADESH").code("AR").gstCode("12").build());
      stateMasterRepository.save(StateMaster.builder().name("NAGALAND").code("NL").gstCode("13").build());
      stateMasterRepository.save(StateMaster.builder().name("MEGHALAYA").code("ME").gstCode("17").build());
      stateMasterRepository.save(StateMaster.builder().name("HIMACHAL PRADESH").code("HP").gstCode("02").build());
      stateMasterRepository.save(StateMaster.builder().name("SIKKIM").code("SK").gstCode("11").build());
      stateMasterRepository.save(StateMaster.builder().name("TAMIL NADU").code("TN").gstCode("33").build());
      stateMasterRepository.save(StateMaster.builder().name("RAJASTHAN").code("RJ").gstCode("08").build());
      stateMasterRepository.save(StateMaster.builder().name("CHANDIGARH").code("CH").gstCode("04").build());
      stateMasterRepository.save(StateMaster.builder().name("HARYANA").code("HR").gstCode("06").build());
      stateMasterRepository.save(StateMaster.builder().name("PUDUCHERRY").code("PY").gstCode("34").build());
      stateMasterRepository.save(StateMaster.builder().name("ODISHA").code("OR").gstCode("21").build());
      stateMasterRepository.save(StateMaster.builder().name("GOA").code("GA").gstCode("30").build());
      stateMasterRepository.save(StateMaster.builder().name("ASSAM").code("AS").gstCode("18").build());
      stateMasterRepository.save(StateMaster.builder().name("UTTARAKHAND").code("UK").gstCode("05").build());
      stateMasterRepository.save(StateMaster.builder().name("UTTARANCHAL").code("UT").gstCode("05").build());
      stateMasterRepository.save(StateMaster.builder().name("DADRA & NAGAR HAVELI").code("DN").gstCode("26").build());
      stateMasterRepository.save(StateMaster.builder().name("DELHI").code("DL").gstCode("07").build());
      stateMasterRepository.save(StateMaster.builder().name("ANDAMAN & NICOBAR ISLANDS").code("AN").gstCode("35").build());
      stateMasterRepository.save(StateMaster.builder().name("TELANGANA").code("TS").gstCode("36").build());
      stateMasterRepository.save(StateMaster.builder().name("BIHAR").code("BH").gstCode("10").build());
      stateMasterRepository.save(StateMaster.builder().name("TRIPURA").code("TR").gstCode("16").build());
      stateMasterRepository.save(StateMaster.builder().name("DAMAN & DIU").code("DD").gstCode("25").build());
      stateMasterRepository.save(StateMaster.builder().name("CHATTISGARH").code("CT").gstCode("22").build());
      stateMasterRepository.save(StateMaster.builder().name("MIZORAM").code("MI").gstCode("15").build());
      stateMasterRepository.save(StateMaster.builder().name("JAMMU & KASHMIR").code("JK").gstCode("01").build());
      stateMasterRepository.save(StateMaster.builder().name("UTTAR PRADESH").code("UP").gstCode("09").build());
      stateMasterRepository.save(StateMaster.builder().name("WEST BENGAL").code("WB").gstCode("19").build());
      stateMasterRepository.save(StateMaster.builder().name("ANDHRA PRADESH").code("AD").gstCode("37").build());

      return ResponseDTO.builder()
        .statusCode(CommonConstant.SUCCESS)
        .message("States Added")
        .build();
    } catch (Exception e) {
      return ResponseDTO.builder()
        .statusCode(CommonConstant.FAILURE)
        .message("Unable to fetch the prices")
        .build();
    }
  }

  @PostMapping(value = "/v1/product/item/details", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseDTO addItem() {
    try {
      itemDetailsRepository.save(ItemDetails.builder()
        .itemCode("dolo")
        .brandId("123")
        .l1("l1")
        .l2("l2")
        .l3("l3")
        .dpcoStatus(true)
        .schedule("f")
        .build());


      return ResponseDTO.builder()
        .statusCode(CommonConstant.SUCCESS)
        .message("States Added")
        .build();
    } catch (Exception e) {
      return ResponseDTO.builder()
        .statusCode(CommonConstant.FAILURE)
        .message("Unable to fetch the prices")
        .build();
    }
  }

  @GetMapping(value = "/v1/product/testFynd", produces = MediaType.APPLICATION_JSON_VALUE)
  public void test() {
    ajioUpdateMetadataScheduler.updateMetadata();
  }

  @GetMapping(value = "/v1/product/testCron/rules")
  public void testCron() throws OperationFailedException {
    rulesService.processRulesAndRecompute();
  }

  @GetMapping(value = "/v1/product/testCron/td")
  public void testCronTd() throws OperationFailedException {

    rulesService.processTDAndRecompute();
  }

  @GetMapping(value = "/testCron/impact")
  public ResponseDTO testCronImpact(@RequestParam String sheet) throws OperationFailedException {
    if (distImpactGenerationService.isComputionComplete(sheet)) {
      try {
        List<FileDataRequestLog> fdrls = fileDataRequestLogRepository.findByStatus(FileProcessingStatus.IMPACT_PROCESSING);
        fdrls.forEach(fdrl -> {
          try {
            distImpactGenerationService.generateReport(fdrl.getShortCode(), fdrl, null);
          } catch (Exception e) {
            throw new RuntimeException(e);
          }
          fdrl.setStatus(FileProcessingStatus.IMPACT_PROCESSING_COMPLETE);
          fileDataRequestLogRepository.save(fdrl);
        });
        return ResponseDTO.builder()
          .statusCode(CommonConstant.SUCCESS)
          .message("Done")
          .build();
      } catch (Exception e) {
        throw new RuntimeException(e);
      }

    }else{
      Optional<FileDataRequestLog> fdrl = fileDataRequestLogRepository.findByShortCode(sheet);
      long count =  impactPrecomputedDataRepository.countBySheetId(sheet);


      return ResponseDTO.builder()
        .statusCode(CommonConstant.SUCCESS)
        .message("The completion is not completed. The affected code count is: " +fdrl.get().getAffectedJioCodeCount() +
          " but processing yet done only for: "+count)
        .build();
    }
//    impactSheetGeneratorCron.process();
  }


}
