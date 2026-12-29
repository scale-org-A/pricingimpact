package com.jio.dms.pricing.platform.controller;

import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.enums.FileProcessingStatus;
import com.jio.dms.pricing.platform.enums.FileUploadType;
import com.jio.dms.pricing.platform.enums.MasterDataType;
import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.importOrchestrator.OrchestratorImportFactory;
import com.jio.dms.pricing.platform.model.FileDataRequestLogDTO;
import com.jio.dms.pricing.platform.model.FileUploadRequestDTO;
import com.jio.dms.pricing.platform.model.PageResponse;
import com.jio.dms.pricing.platform.model.ResponseDTO;
import com.jio.dms.pricing.platform.repository.FileDataRequestLogRepository;
import com.jio.dms.pricing.platform.repository.model.FileDataRequestLog;
import com.jio.dms.pricing.platform.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/pricing/api/v1")
public class FileUploadController {
  private static final Logger logger = LoggerFactory.getLogger(FileUploadController.class.getName());
  @Autowired
  FileUploadService<MultipartFile, FileUploadType, FileUploadRequestDTO> fileUploadService;
  @Autowired
  private FileDataRequestLogService fileDataRequestLogService;
  @Autowired
  private PlatformRulesService platformRulesService;
  @Autowired
  private OrchestratorImportFactory orchestratorImportFactory;
  @Autowired
  private FileDataRequestLogRepository fileDataRequestLogRepository;
  @Autowired
  private FileIdGeneratorService fileIdGeneratorService;
  @Autowired
  private FyndFdkServiceFactory fyndFdkServiceFactory;

  /**
   * RULES UPLOAD
   *
   * @param file
   * @param tenant
   * @param importType
   * @return
   */
  @PostMapping(
    value = "/import/{importType}",
    consumes = {"multipart/form-data"})
  public ResponseEntity<ResponseDTO> importData(
    Authentication authentication,
    @RequestParam("file") MultipartFile file,
    @RequestParam String tenant,
    @PathVariable FileUploadType importType) {
    try {
      logger.atInfo()
        .log("INSIDE FILE UPLOAD CONTROLLER");
      FileUploadRequestDTO req = FileUploadRequestDTO.builder().tenant(tenant).build();
      fileUploadService.uploadFile(authentication.getCredentials().toString(), file, importType, req);
      return ResponseEntity.ok(
        ResponseDTO.builder()
          .message("Data imported Successfully")
          .statusMessage("File uploaded successfully")
          .statusCode(CommonConstant.SUCCESS)
          .build());
    } catch (OperationFailedException oe) {
      logger.atError()
        .log(oe.getMessage(), oe);
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(
          ResponseDTO.builder()
            .message(oe.getMessage())
            .statusMessage(oe.getMessage())
            .statusCode(CommonConstant.FAILURE)
            .build());
    } catch (Exception e) {
      logger.atError()
        .log(e.getMessage(), e);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(
          ResponseDTO.builder()
            .message(e.getMessage())
            .statusMessage(e.getMessage())
            .statusCode(CommonConstant.FAILURE)
            .build());
    }
  }

  /**
   * GET LIST OF ALL UPLOAD AND DOWNLOADS (including rules upload, sample file, active/expired rules download
   *
   * @param status
   * @param pageNo
   * @param pageSize
   * @param uploadType
   * @param tenant
   * @return
   */
  @GetMapping("/uploads/{tenant}/{uploadType}")
  ResponseEntity<?> getList(
    @RequestParam(defaultValue = "ALL") FileProcessingStatus status,
    @RequestParam(defaultValue = "0") int pageNo,
    @RequestParam(defaultValue = "10") int pageSize,
    @PathVariable FileUploadType uploadType,
    @PathVariable String tenant) {
    try {
      PageResponse<FileDataRequestLogDTO> list =
        fileDataRequestLogService.getUploads(tenant, uploadType, status, pageNo, pageSize);
      return new ResponseEntity<>(ResponseDTO.builder().data(list).build(), HttpStatus.OK);
    } catch (OperationFailedException e) {
      logger.atError()
        .log(e.getMessage(), e);
      return new ResponseEntity<>(
        ResponseDTO.builder().data(e.getMessage()).build(), HttpStatus.BAD_REQUEST);
    } catch (Exception e) {
      logger
        .atError().log(e.getMessage(), e);
      return new ResponseEntity<>(
        ResponseDTO.builder().data(e.getMessage()).build(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }

  /**
   * GET SAMPLE FILE FOR RULES UPLOAD
   *
   * @param downloadType
   * @param tenant
   * @return
   */
  @GetMapping("/download/{tenant}/{downloadType}")
  ResponseEntity<ResponseDTO> getSampleFile(
    @PathVariable FileUploadType downloadType, @PathVariable String tenant) {
    try {
      String signedUrl = fileDataRequestLogService.getSampleFileForDownload(tenant, downloadType);
      return new ResponseEntity<>(ResponseDTO.builder().data(signedUrl).build(), HttpStatus.OK);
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

  /**
   * UPDATE CATEGORY AND BRAND MASTER DATA
   *
   * @param file
   * @param tenant
   * @param dataType
   * @return
   */
  @PostMapping(
    value = "/{tenant}/{dataType}",
    consumes = {"multipart/form-data"})
  public ResponseEntity<ResponseDTO> updateCategoryBrandMasterData(@RequestParam("file") MultipartFile file, @PathVariable String tenant, @PathVariable MasterDataType dataType) {
    try {
      fileDataRequestLogService.updateMasterData(tenant, file, dataType);
      return new ResponseEntity<>(ResponseDTO.builder().build(), HttpStatus.OK);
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

  /**
   * GET FILE OPTIONS - TO LIST IN UI DROPDOWN
   *
   * @param tenant
   * @return
   */
  @GetMapping("/{tenant}/fileOptions")
  ResponseEntity<ResponseDTO> getFileDownloadOptions(@PathVariable String tenant) {
    try {
      List<String> fileOptions = fileDataRequestLogService.getFileOptions(tenant);
      return new ResponseEntity<>(ResponseDTO.builder().data(fileOptions).build(), HttpStatus.OK);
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


  @GetMapping("/rules/{tenant}/download/{status}")
  ResponseEntity<ResponseDTO> downloadRulesRequest(
    Authentication authentication,
    @PathVariable String status,
    @PathVariable String tenant
  ) {
    boolean isExisting = Objects.equals(status, "active");

    FileDataRequestLog log =
      FileDataRequestLog.builder()
        .requestedBy(authentication.getCredentials().toString())
        .requestedAt(System.currentTimeMillis())
        .tenant(tenant)
        .actionType(tenant == Tenant.AJIO_DIST.name() ? FileUploadType.DISTRIBUTOR_RULES_DOWNLOAD : FileUploadType.RULES_DOWNLOAD)
        .fileType(isExisting ? CommonConstant.ACTION_EXISTING_RULES_DOWNLOAD : CommonConstant.ACTION_EXPIRED_RULES_DOWNLOAD)
        .status(FileProcessingStatus.COMPLETED)
        .shortCode(fileIdGeneratorService.generateUniqueFileId())
        .build();

    try {
      File file;
      if (isExisting) {
        file = platformRulesService.downloadActiveRules(tenant);
      } else {
        file = platformRulesService.downloadExpiredRules(tenant);
      }

      // TODO: Change to configurable tenant
      String cdnUrl =
        orchestratorImportFactory
          .getOrchestratorInstance("AjioRuleImportHandler")
          .uploadFileToFynd(
            fyndFdkServiceFactory.getFdkServiceInstance(CommonConstant.AJIO_B2B),
            file, file.getName(), CommonConstant.XLSX_MIME_TYPE
          );

      log.setUploadedFilePath(cdnUrl);
      log.setFileName(file.getName());

      fileDataRequestLogRepository.save(log);

      return null;
    } catch (OperationFailedException e) {
      logger.atError()
        .log(e.getMessage(), e);

      log.setStatus(FileProcessingStatus.ERROR);

      fileDataRequestLogRepository.save(log);

      return new ResponseEntity<>(
        ResponseDTO.builder().data(e.getMessage()).build(), HttpStatus.BAD_REQUEST);
    } catch (Exception e) {
      logger.atError()
        .log(e.getMessage(), e);

      log.setStatus(FileProcessingStatus.ERROR);

      fileDataRequestLogRepository.save(log);

      return new ResponseEntity<>(
        ResponseDTO.builder().data(e.getMessage()).build(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }
}
