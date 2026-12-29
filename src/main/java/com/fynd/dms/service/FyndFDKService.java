package com.fynd.dms.service;

import com.sdk.common.model.FDKException;
import com.sdk.common.model.FDKServerResponseError;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface FyndFDKService {
  CompletableFuture<String> fileUpload(
      String tenantId,
      String fileName,
      String contentType,
      int size,
      String namespace,
      byte[] bytes,
      String extensionSlug,
      Method method)
      throws IOException, InvocationTargetException, IllegalAccessException, FDKException,
          FDKServerResponseError;

  List<String> getSignUrlsForPermanentUrls(String tenantId, List<String> urlList, Integer seconds)
      throws IOException, FDKException, FDKServerResponseError;

  String uploadTemplateToCloud(String tenantId, String filename, String contentType, byte[] file);
}
