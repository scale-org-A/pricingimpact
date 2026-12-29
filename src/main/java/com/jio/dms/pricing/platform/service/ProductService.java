package com.jio.dms.pricing.platform.service;

public interface ProductService {
  boolean isRRLEntity(String jioCode);

  boolean isVirtual(String jiocode);

  boolean isPack(String jiocode, String tenant);

  boolean isVirtualByPackJioCode(String packJioCode);

  boolean isPackByPackJioCode(String packJioCode);
}
