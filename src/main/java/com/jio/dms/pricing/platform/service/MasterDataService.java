package com.jio.dms.pricing.platform.service;

import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.repository.model.StateMaster;

import java.util.List;

public interface MasterDataService {

    List<StateMaster> getStates() throws OperationFailedException;
}
