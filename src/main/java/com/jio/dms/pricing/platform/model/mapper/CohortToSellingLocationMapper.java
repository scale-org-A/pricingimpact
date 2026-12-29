package com.jio.dms.pricing.platform.model.mapper;

import com.jio.dms.pricing.platform.ingestor.dto.CohortToSellerLocDTO;
import com.jio.dms.pricing.platform.repository.model.CohortToSellingLocation;
import org.springframework.stereotype.Component;

@Component
public class CohortToSellingLocationMapper<A extends CohortToSellerLocDTO, B extends CohortToSellingLocation> implements BaseMapper<A, B> {
  @Override
  public B mapTo(A dto) {
    CohortToSellingLocation entity = new CohortToSellingLocation();
    entity.setTenant(dto.getTenant());
    entity.setCohortId(dto.getCohortId());
    entity.setCohortName(dto.getCohortName());
    entity.setLocationId(dto.getLocationId());
    entity.setLocationCode(dto.getLocationCode());
    entity.setLocationName(dto.getLocationName());

    return (B) entity;
  }

  @Override
  public A mapFrom(B entity) {
    return null;
  }
}
