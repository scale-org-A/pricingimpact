package com.jio.dms.pricing.platform.model.mapper;

import com.jio.dms.pricing.platform.model.TemplateTagDTO;
import com.jio.dms.pricing.platform.repository.model.TemplateTagMapping;
import org.springframework.stereotype.Component;

@Component
public class TemplateTagMapper<A extends TemplateTagDTO, B extends TemplateTagMapping>
    implements BaseMapper<A, B> {
  @Override
  public B mapTo(A data) {
    TemplateTagMapping templateTagMapping =
        TemplateTagMapping.builder()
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
