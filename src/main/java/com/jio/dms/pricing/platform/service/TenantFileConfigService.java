package com.jio.dms.pricing.platform.service;

import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.model.FileConfigRequestDTO;
import com.jio.dms.pricing.platform.repository.model.TenantFileConfigurations;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface TenantFileConfigService<A extends FileConfigRequestDTO> {

  void createConfig(A req, MultipartFile file) throws OperationFailedException;

  List<TenantFileConfigurations> getConfigs(String tenant);
}
