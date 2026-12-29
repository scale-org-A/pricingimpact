package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.AdditionalDiscount;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdditionalDiscountRepository extends MongoRepository<AdditionalDiscount, String> {

@Query(
        "{$and : [" +
                "{start_date : { $lte : ?2}}," +
                "{end_date : { $gte : ?2}},"+
        "{$or : [" +
                "{$and : [" +
                "{item_code : { $in : [null]}}," +
                "{brand_id : { $in : [null]}}" +
                "]}," +
                "{$and : [" +
                "{item_code : {$all : ?0 }}" +
                "]}," +
                "{$and : [" +
                "{item_code : { $in : [null]}}," +
                "{brand_id : {$all : ?1 }}" +
                "]}" +
                "]" +
                "}" +
                "]}"
)
List<AdditionalDiscount> findByItemCodeOrBrandId(String[] ic, String[] bId, long time);

}
