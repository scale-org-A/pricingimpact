package com.jio.dms.pricing.platform.service;

import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.model.ClientRequestDTO;
import com.jio.dms.pricing.platform.model.ClientResponseDTO;

public interface ClientService<T extends ClientRequestDTO, A extends ClientResponseDTO> {
  A onboard(T request) throws OperationFailedException;
}
