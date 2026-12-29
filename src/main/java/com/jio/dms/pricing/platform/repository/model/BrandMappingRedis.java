package com.jio.dms.pricing.platform.repository.model;

import com.jio.dms.pricing.platform.enums.PriceStatus;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

import java.io.Serializable;

@Getter
@Builder
@RedisHash("dms:pricing:brandMapping")
@NoArgsConstructor
@AllArgsConstructor
public class BrandMappingRedis implements Serializable {
	@Id
	@Column(name = "brand_mapping_id", unique = true)
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private String id;

	@Indexed
	private String brandUID;
	@Indexed private String brandName;
	private String slug;
	private PriceStatus status;
	private String tenantName;

	private Long createdAt;
}

