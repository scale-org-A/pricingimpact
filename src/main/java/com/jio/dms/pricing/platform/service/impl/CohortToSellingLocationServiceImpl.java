package com.jio.dms.pricing.platform.service.impl;

import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.ingestor.dto.CohortToSellerLocDTO;
import com.jio.dms.pricing.platform.model.mapper.CohortToSellingLocationMapper;
import com.jio.dms.pricing.platform.repository.CohortToSellingLocationRepository;
import com.jio.dms.pricing.platform.repository.model.CohortToSellingLocation;
import com.jio.dms.pricing.platform.service.CohortToSellingLocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CohortToSellingLocationServiceImpl implements CohortToSellingLocationService {
	@Autowired
	private CohortToSellingLocationRepository repository;
	@Autowired
	private CohortToSellingLocationMapper<CohortToSellerLocDTO, CohortToSellingLocation> mapper;
	@Override
	public void save(CohortToSellerLocDTO dto) throws OperationFailedException {
		try{
			CohortToSellingLocation entity = mapper.mapTo(dto);
			repository.save(entity);
		}catch (Exception e){
			throw new OperationFailedException("Error saving cohortToSellingLoc data in db");
		}
	}
}
