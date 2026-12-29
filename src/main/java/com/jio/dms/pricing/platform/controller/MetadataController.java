package com.jio.dms.pricing.platform.controller;

import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.model.ResponseDTO;
import com.jio.dms.pricing.platform.service.MetadataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/{tenant}/pricing/api/v1/metadata")
@RequiredArgsConstructor
@Slf4j
public class MetadataController {

  private static final Logger logger = LoggerFactory.getLogger(MetadataController.class.getName());
  private final MetadataService metadataService;

  //  @PostMapping(
//      value = "/template-tag",
//      consumes = {"multipart/form-data"})
  public ResponseEntity<ResponseDTO> updateTemplateTags(
    @RequestParam("file") MultipartFile file, @PathVariable String tenant) {
    try {
      metadataService.importTemplateTags(tenant, file);
    } catch (OperationFailedException | IOException e) {
      logger.atError()
        .addKeyValue("tenant", tenant)
        .log("Error while importing template tags for tenant");
      return ResponseEntity.badRequest()
        .body(
          ResponseDTO.builder()
            .statusCode(CommonConstant.FAILURE)
            .message(e.getMessage())
            .build());
    } catch (RuntimeException e) {
      logger.atError()
        .addKeyValue("tenant", tenant)
        .log("Error while importing template tags for tenant", e);
      return ResponseEntity.internalServerError()
        .body(
          ResponseDTO.builder()
            .statusCode(CommonConstant.FAILURE)
            .message(e.getMessage())
            .build());
    }
    return ResponseEntity.ok(
      ResponseDTO.builder().statusCode(CommonConstant.SUCCESS).message("SUCCESS").build());
  }
}
