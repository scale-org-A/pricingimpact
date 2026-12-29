package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.ImpactPromotionRules;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ImpactPromotionRulesRepository extends MongoRepository<ImpactPromotionRules, String> {
    List<ImpactPromotionRules> findBySheetId(String sheetId);

    Optional<List<ImpactPromotionRules>> findAllBySheetId(String sheetId);

    Optional<ImpactPromotionRules> findByIdAndSheetId(String id, String sheetId);

    @Query(
      "{ $and : [" +
        "{l1 : { $in : [?0, null, all]}}," +
        "{l2 : { $in : [?1, null, all]}}, " +
        "{l3 : { $in : [?2, null, all]}}," +
        "{brand : { $in : [?3, null]}}, " +
        "{style : { $in : ?4}}, " +
        "{user_group : { $in : ?5}}, " +
        "{sheet_id: { $in : ?6}}," +
              "{ tenant : ?7 }," +
              "{ articleId : { $in : [?8, null] } }" +
        "]}, sort: { 'updatedTime' : -1 }")
    List<ImpactPromotionRules> findByProductAttrAndSheetId(
            String l1, String l2, String l3, String brand, List<String> styleCode, List<String> ug, List<String> sheetId, String tenant, String jioCode);
}
