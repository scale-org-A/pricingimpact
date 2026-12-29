package com.jio.dms.pricing.platform.repository.model;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

@RedisHash("dms:pricing:templateTagMapping")
@Getter
@Builder
public class TemplateTagMapping extends AuditMetadata{
  @Id
  @Column(name = "template_tag_mapping_id", unique = true)
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private String id;

  private String templateTag;

  @Indexed private String categorySlug;
}
