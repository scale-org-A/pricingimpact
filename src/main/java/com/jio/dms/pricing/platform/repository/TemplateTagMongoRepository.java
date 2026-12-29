package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.TemplateTag;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TemplateTagMongoRepository extends MongoRepository<TemplateTag, String> {
}
