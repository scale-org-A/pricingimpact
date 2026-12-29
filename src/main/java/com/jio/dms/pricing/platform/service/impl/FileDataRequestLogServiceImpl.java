package com.jio.dms.pricing.platform.service.impl;

import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.enums.FileProcessingStatus;
import com.jio.dms.pricing.platform.enums.FileUploadType;
import com.jio.dms.pricing.platform.enums.MasterDataType;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.handler.MasterDataHandler;
import com.jio.dms.pricing.platform.model.FileDataRequestLogDTO;
import com.jio.dms.pricing.platform.model.ImpactFileStatusResponse;
import com.jio.dms.pricing.platform.model.PageResponse;
import com.jio.dms.pricing.platform.model.mapper.FileDataRequestLogMapper;
import com.jio.dms.pricing.platform.repository.FileDataRequestLogRepository;
import com.jio.dms.pricing.platform.repository.TenantFileConfigRepository;
import com.jio.dms.pricing.platform.repository.model.FileDataRequestLog;
import com.jio.dms.pricing.platform.repository.model.TenantFileConfigurations;
import com.jio.dms.pricing.platform.service.FileDataRequestLogService;
import com.jio.dms.pricing.platform.service.FyndFdkService;
import com.jio.dms.pricing.platform.service.FyndFdkServiceFactory;
import com.jio.dms.pricing.platform.util.CommonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.logging.Level;

@Service
public class FileDataRequestLogServiceImpl implements FileDataRequestLogService {

  @Autowired private FileDataRequestLogRepository fileDataRequestLogRepository;

  @Autowired private FileDataRequestLogMapper fileDataRequestLogMapper;

  @Autowired
  @Qualifier("FyndFDKAjioServiceImpl")
  private FyndFdkService fyndFDKService;

  @Autowired private TenantFileConfigRepository tenantFileConfigRepository;
  @Autowired private FyndFdkServiceFactory fyndFdkServiceFactory;
  @Autowired private MasterDataHandler masterDataHandler;


  private static final Logger logger =
      LoggerFactory.getLogger(FileDataRequestLogServiceImpl.class.getName());

  @Override
  public PageResponse<FileDataRequestLogDTO> getUploads(
      String tenant,
      FileUploadType uploadType,
      FileProcessingStatus status,
      int pageNo,
      int pageSize)
      throws IllegalArgumentException, OperationFailedException {
    try {
      List<FileProcessingStatus> statuses = new ArrayList<>();
      Pageable pageable = pageSize == 0 ? Pageable.unpaged() : PageRequest.of(pageNo, pageSize);
      PageResponse<FileDataRequestLogDTO> response = new PageResponse<>();

      if (status == FileProcessingStatus.ALL) {
        statuses = Arrays.asList(FileProcessingStatus.values());
      } else {
        statuses.add(status);
      }

      Page<FileDataRequestLog> data =
          fileDataRequestLogRepository.findByTenantAndActionTypeAndStatusInOrderByRequestedAtDesc(
              tenant, uploadType, statuses, pageable);

      List<FileDataRequestLogDTO> details = fileDataRequestLogMapper.mapFromList(data.getContent());

      response.setData(details);
      response.setTotalCount(fileDataRequestLogRepository.countByTenantAndActionType(tenant, uploadType));
      response.setTotalPages(data.getTotalPages());
      response.setTotalUploaded(fileDataRequestLogRepository.countByTenantAndActionTypeAndStatus(tenant, uploadType, FileProcessingStatus.UPLOADED));
      response.setTotalCompleted(fileDataRequestLogRepository.countByTenantAndActionTypeAndStatus(tenant, uploadType, FileProcessingStatus.IMPACT_PROCESSING_COMPLETE));
      response.setTotalErrored(fileDataRequestLogRepository.countByTenantAndActionTypeAndStatus(tenant, uploadType, FileProcessingStatus.ERROR));
      response.setTotalProcessing(fileDataRequestLogRepository.countByTenantAndActionTypeAndStatus(tenant, uploadType, FileProcessingStatus.PROCESSING));


      return response;

    } catch (Exception e) {
      throw new OperationFailedException("Unable to get details", e);
    }
  }

  public String getSampleFileForDownload(String tenant, FileUploadType type) throws Exception {
    try {
      Optional<TenantFileConfigurations> config =
          tenantFileConfigRepository.findFirstByTenantAndFileUploadType(tenant, type);
      if (config.isEmpty()) {
        throw new OperationFailedException("No Such Config exist");
      }
      String cdn_url = config.get().getSampleFilePath();
      return
          fyndFdkServiceFactory.getFdkServiceInstance(tenant)
              .getSignUrlsForPermanentUrls(tenant, List.of(cdn_url), CommonConstant.SignedUrlExpiry)
              .get(0);
    } catch (Exception e) {
      logger.atError().log("Failed to get the signed url", e);
      throw new Exception(e.getMessage());
    }
  }
  public void updateMasterData(String tenant, MultipartFile file, MasterDataType type) throws Exception {
    masterDataHandler.update(file, CommonUtil.getExcelFileType(file), tenant, type);
  }
  public List<String> getFileOptions(String tenant) throws Exception {
    return CommonConstant.FILE_UPLOAD_OPTIONS.get(tenant);
  }

  @Override
  public ImpactFileStatusResponse getImapactFileStatusAndDownload(String tenant, String shortCode) throws OperationFailedException {
    FileDataRequestLog fileDataRequestLog = fileDataRequestLogRepository.findByShortCodeAndTenant(shortCode, tenant);
    if(Objects.nonNull(fileDataRequestLog)) {
      ImpactFileStatusResponse.ImpactFileStatusResponseBuilder impactFileStatusResponseBuilder =
              ImpactFileStatusResponse.builder().status(fileDataRequestLog.getStatus())
                      .uploadedFilePath(fileDataRequestLog.getUploadedFilePath())
                      .errorFilePath(fileDataRequestLog.getErrorFilePath())
                      .impactFilePath(fileDataRequestLog.getImpactFilePath());
      return impactFileStatusResponseBuilder.build();
    } else {
      throw new OperationFailedException("Invalid short code or tenant");
    }
  }
}
