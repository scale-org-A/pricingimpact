package com.jio.dms.pricing.platform.controller;

import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.enums.FileUploadType;
import com.jio.dms.pricing.platform.model.FileConfigRequestDTO;
import com.jio.dms.pricing.platform.model.ResponseDTO;
import com.jio.dms.pricing.platform.model.mapper.TenantFileConfigResponseMapper;
import com.jio.dms.pricing.platform.repository.model.TenantFileConfigurations;
import com.jio.dms.pricing.platform.service.TenantFileConfigService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/pricing/api/v1/tenant/config")
@AllArgsConstructor
@Slf4j
public class TenantConfigController {

  private TenantFileConfigService tenantFileConfigService;
  private TenantFileConfigResponseMapper tenantFileConfigResponseMapper;

//  private static final Logger logger = Logger.getLogger(TenantConfigController.class.getName());

  @PostMapping(value = "/file", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<ResponseDTO> configureFileDetails(
    @RequestParam("file") MultipartFile file,
    @RequestParam String tenant,
    @RequestParam FileUploadType fileUploadType,
    @RequestParam FileUploadType fileUploadID,
    @RequestParam String fileType,
    @RequestParam String fileLabel
  ) {
    try {

      List<String> fileTypes = Arrays.asList(fileType.split(","));
      FileConfigRequestDTO req =
        FileConfigRequestDTO.builder()
          .tenant(tenant)
          .fileUploadType(fileUploadType)
          .fileType(fileTypes)
          .fileUploadId(fileUploadID)
          .fileLabel(fileLabel)
          .build();
      tenantFileConfigService.createConfig(req, file);
      return ResponseEntity.ok()
        .body(
          ResponseDTO.builder()
            .statusCode(CommonConstant.SUCCESS)
            .message("Successfully created the configuration")
            .build());
    } catch (Exception e) {
      return ResponseEntity.ok()
        .body(
          ResponseDTO.builder()
            .statusCode(CommonConstant.FAILURE)
            .message(e.getMessage())
            .build());
    }
  }

  @GetMapping(value = "/{tenant}", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<ResponseDTO> configDetails(@PathVariable String tenant) {
    log.info("fetching config for tenant : {}", tenant);
    try {
      List<TenantFileConfigurations> tenantFileConfigurations = tenantFileConfigService.getConfigs(tenant);

      return ResponseEntity.ok()
        .body(
          ResponseDTO.builder()
            .statusCode(CommonConstant.SUCCESS)
            .data(tenantFileConfigResponseMapper.mapTo(tenantFileConfigurations))
            .build());
    } catch (Exception e) {
      log.error("encountered error while fetching config for tenant : {}, {}", tenant, e);
      return ResponseEntity.ok()
        .body(
          ResponseDTO.builder()
            .statusCode(CommonConstant.FAILURE)
            .message("Failed to get configurations")
            .build());
    }
  }
}
