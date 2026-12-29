package com.jio.dms.pricing.platform.service;

import com.jio.dms.pricing.platform.exception.OperationFailedException;

import java.io.File;

public interface PlatformRulesService {
  File downloadActiveRules(String tenant) throws OperationFailedException;

  File downloadExpiredRules(String tenant) throws OperationFailedException;
}
