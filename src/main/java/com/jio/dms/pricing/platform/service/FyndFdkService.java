package com.jio.dms.pricing.platform.service;

import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.sdk.common.model.FDKException;
import com.sdk.common.model.FDKServerResponseError;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface FyndFdkService {
  CompletableFuture<String> fileUpload(
    String tenantId,
    String fileName,
    String contentType,
    int size,
    String namespace,
    byte[] bytes,
    String extensionSlug,
    Method method)
    throws IOException, OperationFailedException, InvocationTargetException, IllegalAccessException, FDKException,
    FDKServerResponseError;

  List<String> getSignUrlsForPermanentUrls(String tenantId, List<String> urlList, Integer seconds)
    throws IOException, FDKException, FDKServerResponseError;

  String uploadTemplateToCloud(
    HttpServletRequest request, String filename, String contentType, byte[] file);

  String getType();
}
