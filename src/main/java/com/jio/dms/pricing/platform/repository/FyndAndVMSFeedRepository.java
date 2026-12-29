package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.FyndAndVMSFeed;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FyndAndVMSFeedRepository extends MongoRepository<FyndAndVMSFeed, String> {

}
