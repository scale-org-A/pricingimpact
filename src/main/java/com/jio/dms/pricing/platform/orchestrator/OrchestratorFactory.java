package com.jio.dms.pricing.platform.orchestrator;

import com.jio.dms.pricing.platform.ingestor.dto.BaseDTO;
import com.jio.dms.pricing.platform.model.PricingDTO;
import jakarta.annotation.PostConstruct;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class OrchestratorFactory<T extends BaseDTO, V> {
  @Autowired private List<BaseOrchestrator<T, V>> baseOrchestrators;

  private final Map<String, BaseOrchestrator<T, V>> baseOrchestratorMap = new HashMap<>();

  @PostConstruct
  public void initUploaderCache() {
    for (BaseOrchestrator<T, V> orchestrator : baseOrchestrators) {
      baseOrchestratorMap.put(orchestrator.getType(), orchestrator);
    }
  }

  public BaseOrchestrator<T, V> getOrchestratorInstance(String type) {
    return Optional.ofNullable(baseOrchestratorMap.get(type))
        .orElseThrow(() -> new NoSuchElementException("Unknown orchestrator type: " + type));
  }
}
