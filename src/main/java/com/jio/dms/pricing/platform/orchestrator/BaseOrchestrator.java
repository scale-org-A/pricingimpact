package com.jio.dms.pricing.platform.orchestrator;

import com.jio.dms.pricing.platform.ingestor.dto.BaseDTO;

public interface BaseOrchestrator<T extends BaseDTO, V> {

  V mediate(T data);

  String getType();
}
