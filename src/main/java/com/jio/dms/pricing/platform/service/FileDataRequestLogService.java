package com.jio.dms.pricing.platform.service;

import com.jio.dms.pricing.platform.enums.FileProcessingStatus;
import com.jio.dms.pricing.platform.enums.FileUploadType;
import com.jio.dms.pricing.platform.enums.MasterDataType;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.model.FileDataRequestLogDTO;
import com.jio.dms.pricing.platform.model.ImpactFileStatusResponse;
import com.jio.dms.pricing.platform.model.PageResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileDataRequestLogService {
  PageResponse<FileDataRequestLogDTO> getUploads(
      String tenant,
      FileUploadType uploadType,
      FileProcessingStatus status,
      int pageNo,
      int pageSize)
      throws IllegalArgumentException, OperationFailedException;

  String getSampleFileForDownload(String tenant, FileUploadType type) throws Exception;

  void updateMasterData(String tenant, MultipartFile file, MasterDataType masterDataType) throws Exception ;

  List<String> getFileOptions(String tenant) throws Exception;

  ImpactFileStatusResponse getImapactFileStatusAndDownload(String tenant, String shortCode) throws OperationFailedException;

}
