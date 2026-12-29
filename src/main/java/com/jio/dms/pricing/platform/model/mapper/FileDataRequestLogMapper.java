package com.jio.dms.pricing.platform.model.mapper;

import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.model.FileDataRequestLogDTO;
import com.jio.dms.pricing.platform.repository.model.FileDataRequestLog;
import com.jio.dms.pricing.platform.service.FyndFdkService;
import com.jio.dms.pricing.platform.util.CommonUtil;
import com.sdk.common.model.FDKException;
import com.sdk.common.model.FDKServerResponseError;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class FileDataRequestLogMapper<A extends FileDataRequestLogDTO, B extends FileDataRequestLog>
    implements BaseMapper<A, B> {

  private static final Logger logger = Logger.getLogger(FileDataRequestLogMapper.class.getName());

  @Qualifier("FyndFDKAjioServiceImpl")
  @Autowired private FyndFdkService fyndFDKService;

  @Override
  public A mapFrom(B entity) {
    FileDataRequestLogDTO dto = new FileDataRequestLogDTO();
    dto.setId(entity.getId());
    dto.setShortCode(entity.getShortCode());
    dto.setTenant(entity.getTenant());
    dto.setFileType(entity.getFileType());
    dto.setRequestedBy(entity.getRequestedBy());
    DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    Date requestedAt = Date.from(Instant.ofEpochMilli(entity.getRequestedAt()));
    dto.setRequestedAt(dateFormatter.format(requestedAt));
    dto.setStatus(entity.getStatus());
    dto.setFileName(entity.getFileName());
    dto.setActionType(entity.getActionType());

    try {
      if (CommonUtil.isNullOrBlank(entity.getUploadedFilePath())) {
        dto.setUploadedFilePath(null);
      }
      else {
        dto.setUploadedFilePath(
                fyndFDKService
                        .getSignUrlsForPermanentUrls(
                                dto.getTenant(),
                                List.of(entity.getUploadedFilePath()),
                                CommonConstant.SignedUrlExpiry)
                        .get(0));
      }
    } catch (IOException | FDKException | FDKServerResponseError e) {
      logger.log(
          Level.SEVERE,
          String.format(
              "Error wile signing permanent Url, skipping image for %s",
              entity.getUploadedFilePath()),
          e);
    }

    try {
      if (CommonUtil.isNullOrBlank(entity.getErrorFilePath())) {
        dto.setErrorFilePath(null);
      } else {
        dto.setErrorFilePath(
                fyndFDKService
                        .getSignUrlsForPermanentUrls(
                                entity.getTenant(),
                                List.of(entity.getErrorFilePath()),
                                CommonConstant.SignedUrlExpiry)
                        .get(0));
      }
    } catch (IOException | FDKException | FDKServerResponseError e) {
      logger.log(
          Level.SEVERE,
          String.format(
              "Error wile signing permanent Url, skipping image for %s", entity.getErrorFilePath()),
          e);
    }

    try {
      if (CommonUtil.isNullOrBlank(entity.getImpactFilePath())) {
        dto.setImpactFilePath(null);
      } else {
        dto.setImpactFilePath(
          fyndFDKService
            .getSignUrlsForPermanentUrls(
              entity.getTenant(),
              List.of(entity.getImpactFilePath()),
              CommonConstant.SignedUrlExpiry)
            .get(0));
      }
    } catch (IOException | FDKException | FDKServerResponseError e) {
      logger.log(
        Level.SEVERE,
        String.format(
          "Error wile signing permanent Url, skipping image for %s", entity.getErrorFilePath()),
        e);
    }

    return (A) dto;
  }

  public List<A> mapFromList(List<B> entities) {
    List<A> list = new ArrayList<>();
    for (B log : entities) {
      list.add(mapFrom(log));
    }
    return list;
  }

  @Override
  public B mapTo(A dto) {
    FileDataRequestLog entity = new FileDataRequestLog();

    entity.setId(dto.getId());
    entity.setShortCode(dto.getShortCode());
    entity.setTenant(dto.getTenant());
    entity.setFileType(dto.getFileType());
    entity.setRequestedBy(dto.getRequestedBy());
    entity.setStatus(dto.getStatus());
    entity.setActionType(dto.getActionType());
    entity.setUploadedFilePath(dto.getUploadedFilePath());
    entity.setErrorFilePath(dto.getErrorFilePath());
    entity.setFileName(dto.getFileName());
    entity.setImpactFilePath(dto.getImpactFilePath());

    return (B) entity;
  }

  public List<B> mapToList(List<A> dtos) {
    List<FileDataRequestLog> list = new ArrayList<>();
    for (A dto : dtos) {
      list.add(mapTo(dto));
    }
    return (List<B>) list;
  }
}
