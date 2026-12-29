package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.TemplateTagMapping;
import java.util.Optional;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TemplateTagRepository extends CrudRepository<TemplateTagMapping, String> {

  Optional<TemplateTagMapping> findByCategorySlug(String category);
}
