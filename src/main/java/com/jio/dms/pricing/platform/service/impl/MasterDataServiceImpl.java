package com.jio.dms.pricing.platform.service.impl;

import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.repository.StateMasterRepository;
import com.jio.dms.pricing.platform.repository.model.StateMaster;
import com.jio.dms.pricing.platform.service.MasterDataService;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.logging.Level;

@Service
@AllArgsConstructor
public class MasterDataServiceImpl implements MasterDataService {

    private static final Logger logger =
            LoggerFactory.getLogger(MasterDataServiceImpl.class.getName());

    private StateMasterRepository stateMasterRepository;


    @Override
    public List<StateMaster> getStates() throws OperationFailedException {

        try {

            return stateMasterRepository.findAll();

        } catch (Exception e) {
            logger.atError()
                .log("Failed to create configuration", e);
            throw new OperationFailedException("Failed to create configuration");
        }
    }

}
