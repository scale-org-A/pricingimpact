package com.jio.dms.pricing.platform.importOrchestrator;

import com.jio.dms.pricing.platform.enums.ExcelFileExtension;
import jakarta.annotation.PostConstruct;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class OrchestratorImportFactory<T extends MultipartFile, E extends ExcelFileExtension> {
  @Autowired private List<BaseImportOrchestrator<T, E>> baseImportOrchestrators;

  private final Map<String, BaseImportOrchestrator<T, E>> baseOrchestratorMap = new HashMap<>();

  @PostConstruct
  public void initUploaderCache() {
    for (BaseImportOrchestrator<T, E> orchestrator : baseImportOrchestrators) {
      baseOrchestratorMap.put(orchestrator.getType(), orchestrator);
    }
  }

  public BaseImportOrchestrator<T, E> getOrchestratorInstance(String type) {
    return Optional.ofNullable(baseOrchestratorMap.get(type))
        .orElseThrow(() -> new NoSuchElementException("Unknown orchestrator type: " + type));
  }
}
