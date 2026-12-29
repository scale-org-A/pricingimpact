package com.jio.dms.pricing.platform.service;

import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.ingestor.dto.CohortToSellerLocDTO;

public interface CohortToSellingLocationService {
	void save(CohortToSellerLocDTO dto) throws OperationFailedException;
}
