package com.jio.dms.pricing.platform.model.mapper;

import com.jio.dms.pricing.platform.model.TemplateTagDTO;
import com.jio.dms.pricing.platform.repository.model.TemplateTag;
import org.springframework.stereotype.Component;

@Component
public class TemplateTagMongoMapper<A extends TemplateTagDTO, B extends TemplateTag>
	implements BaseMapper<A, B> {
	@Override
	public B mapTo(A data) {
		TemplateTag templateTagMapping =
			TemplateTag.builder()
				.templateTag(data.getTemplateTag())
				.categorySlug(data.getCategorySlug())
				.build();
		return (B) templateTagMapping;
	}

	@Override
	public A mapFrom(B data) {
		return null;
	}
}
