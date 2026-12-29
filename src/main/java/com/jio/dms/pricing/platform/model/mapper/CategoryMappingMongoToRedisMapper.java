package com.jio.dms.pricing.platform.model.mapper;

import com.jio.dms.pricing.platform.repository.model.CategoryMapping;
import com.jio.dms.pricing.platform.repository.model.CategoryMappingRedis;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;

@Component
public class CategoryMappingMongoToRedisMapper <A extends CategoryMapping, B extends CategoryMappingRedis>
	implements BaseMapper<A, B> {
	@Override
	public B mapTo(A data) {
		if(data == null)
			return null;
		CategoryMappingRedis categoryMappingRedis =
			CategoryMappingRedis.builder().l1CategorySlug(data.getL1CategorySlug()).l2CategorySlug(data.getL2CategorySlug())
				.l3CategorySlug(data.getL3CategorySlug()).department(data.getDepartment()).family(data.getFamily())
				.status(data.getStatus()).tenantName(data.getTenantName())
				.build();
		return (B) categoryMappingRedis;
	}

	@Override
	public A mapFrom(B data) {
		if(data == null)
			return null;

		CategoryMapping categoryMapping =
			CategoryMapping.builder().l1CategorySlug(data.getL1CategorySlug()).l2CategorySlug(data.getL2CategorySlug())
				.l3CategorySlug(data.getL3CategorySlug()).department(data.getDepartment()).family(data.getFamily())
				.status(data.getStatus()).tenantName(data.getTenantName())
				.build();
		return (A) categoryMapping;
	}
}


