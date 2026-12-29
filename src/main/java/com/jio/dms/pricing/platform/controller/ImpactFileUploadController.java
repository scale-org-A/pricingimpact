package com.jio.dms.pricing.platform.controller;

import com.fynd.dms.util.JsonUtil;
import com.jio.dms.pricing.ajio.service.RulesService;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.model.ApproveImpactPromotionRulesRequestDTO;
import com.jio.dms.pricing.platform.model.ImpactFileStatusResponse;
import com.jio.dms.pricing.platform.model.ResponseDTO;
import com.jio.dms.pricing.platform.service.FileDataRequestLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pricing/api/v1")
public class ImpactFileUploadController {
  private static final Logger logger = LoggerFactory.getLogger(FileUploadController.class.getName());
  @Autowired
  private FileDataRequestLogService fileDataRequestLogService;
  @Autowired
  private RulesService rulesService;

  @GetMapping("/impact/status/{tenant}/{shortCode}")
  public ResponseEntity<ResponseDTO> getImapactFileStatusAndDownload(@PathVariable("tenant") String tenant,
                                                                     @PathVariable(
                                                                         "shortCode") String shortCode) {
    try {
      logger.info("received api call getImapactFileStatusAndDownload for tenant : {} and shortCode : {}",
          tenant, shortCode);
      ImpactFileStatusResponse impactFileStatusResponse =
          fileDataRequestLogService.getImapactFileStatusAndDownload(tenant, shortCode);
      return new ResponseEntity<>(ResponseDTO.builder().data(impactFileStatusResponse).build(), HttpStatus.OK);
    } catch (OperationFailedException e) {
      logger.atError()
          .log(e.getMessage(), e);
      return new ResponseEntity<>(
          ResponseDTO.builder().data(e.getMessage()).build(), HttpStatus.BAD_REQUEST);
    } catch (Exception e) {
      logger.atError()
          .log(e.getMessage(), e);
      return new ResponseEntity<>(
          ResponseDTO.builder().data(e.getMessage()).build(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }

  @PostMapping(value = "/impact/approve", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseDTO approveImpactPromotionRules(@RequestBody ApproveImpactPromotionRulesRequestDTO request)
      throws OperationFailedException {
    logger.atInfo().log("received api call approveImpactPromotionRules for request : {}", JsonUtil.toJson(request));

    return rulesService.approveImpactPromotionRules(request);
  }
}
