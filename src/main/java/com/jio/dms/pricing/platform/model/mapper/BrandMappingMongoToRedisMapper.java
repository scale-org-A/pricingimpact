package com.jio.dms.pricing.platform.model.mapper;

import com.jio.dms.pricing.platform.repository.model.BrandMapping;
import com.jio.dms.pricing.platform.repository.model.BrandMappingRedis;
import org.springframework.stereotype.Component;

@Component
public class BrandMappingMongoToRedisMapper <A extends BrandMapping, B extends BrandMappingRedis>
	implements BaseMapper<A, B> {
	@Override
	public B mapTo(A data) {
		if(data == null)
			return null;
		BrandMappingRedis brandMappingRedis =
			BrandMappingRedis.builder().brandName(data.getBrandName()).brandUID(data.getBrandUID()).tenantName(data.getTenantName())
				.slug(data.getSlug()).status(data.getStatus())
				.build();
		return (B) brandMappingRedis;
	}

	@Override
	public A mapFrom(B data) {
		if(data == null)
			return null;

		BrandMapping brandMapping =
			BrandMapping.builder().brandName(data.getBrandName()).brandUID(data.getBrandUID()).tenantName(data.getTenantName())
				.slug(data.getSlug()).status(data.getStatus())
				.build();
		return (A) brandMapping;
	}
}
