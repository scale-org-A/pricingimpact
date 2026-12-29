package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.BaseDiscount;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BaseDiscountRepository extends MongoRepository<BaseDiscount, String> {

  List<BaseDiscount> findBySchedulesScheduleAndStartDateLessThanAndEndDateGreaterThan(
          String schedule, long lessThanTime, long greaterThanTime
  );
}
