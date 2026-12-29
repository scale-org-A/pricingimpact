package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.StateMaster;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StateMasterRepository extends MongoRepository<StateMaster, String> {}
