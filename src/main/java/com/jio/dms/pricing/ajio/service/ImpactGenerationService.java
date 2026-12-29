package com.jio.dms.pricing.ajio.service;

import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.repository.model.FileDataRequestLog;
import com.sdk.common.model.FDKException;
import com.sdk.common.model.FDKServerResponseError;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;

public interface ImpactGenerationService {
  boolean isComputionComplete(String shortCode);

  void generateReport(String shortCode, FileDataRequestLog fdrl, String missingJioCodes) throws IOException, OperationFailedException, FDKServerResponseError, FDKException, InvocationTargetException, IllegalAccessException;
}
