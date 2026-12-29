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
@Document("category_mappings")
@NoArgsConstructor
@AllArgsConstructor
public class CategoryMapping extends AuditMetadata implements Serializable {
  @Id
  @Column(name = "category_mapping_id", unique = true)
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private String id;

  @Indexed private String l1CategorySlug;

  @Indexed private String l2CategorySlug;

  @Indexed private String l3CategorySlug;
  private String family;
  @Indexed
  private String department;
  private String tenantName;

  private PriceStatus status;
}
