package com.jio.dms.pricing.platform.repository.model;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Builder
@Document(collection = "template_tags")
public class TemplateTag extends AuditMetadata{
	@Id
	@Column(name = "template_tag_mapping_id", unique = true)
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private String id;

	private String templateTag;

	private String categorySlug;
}

