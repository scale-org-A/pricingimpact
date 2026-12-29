package com.jio.dms.pricing.platform.repository;

import com.jio.dms.pricing.platform.repository.model.PromotionRules;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data MongoDB repository for the PromotionRules entity.
 */
@Repository
public interface PromotionRulesRepository extends MongoRepository<PromotionRules, String> {

//  List<PromotionRules> findByMerchantCohortIn(List<MerchantCohort> mc);

  @Query(
    "{ $and : [" +
      "{l1 : { $in : [?0, null, all]}}," +
      "{l2 : { $in : [?1, null, all]}}, " +
      "{l3 : { $in : [?2, null, all]}}," +
      "{brand : { $in : [?3, null]}}, " +
      "{style : { $in : ?4}}, " +
      "{startDate : { $lte : ?6}}, " +
      "{endDate : { $gte : ?5}}," +
      "{user_group : { $in : ?7}}, " +
      " {active : true}," +
            "{ $or: [{ duplicate: false }, { duplicate: null}]}" +
      "]}, sort: { 'updatedTime' : -1 }")
  List<PromotionRules> findByProductCategoryAttribute(
    String l1, String l2, String l3, String brand, List<String> styleCode, Long end, Long start, List<String> ug);

  @Query(
    "{ $and: [" +
      "{startDate : { $lte : ?6}}, " +
      "{endDate : { $gte : ?5}}," +
      "{active : true}," +
      "{ $or: [{ duplicate: false }, { duplicate: null}]}," +
      "{tenant: AJIO_DIST}," +
      "    {" + // Additional AND condition
      "$and : [" +
      "{l1 : { $in : [?0, null, all]}}, " +
      "{l2 : { $in : [?1, null, all]}}, " +
      "{l3 : { $in : [?2, null, all]}}, " +
      "{brand : { $in : [?3, null]}}, " +
      "{style : { $in : ?4}}, " +
      "{articleId : { $in : [?7, null]}} " +
      "]" +
      "    }" +
      "]" +
      "}," + // Added comma to separate conditions
      " sort: { 'updatedTime' : -1 }")
  List<PromotionRules> findAllRulesApplicableForDist(
    String l1,
    String l2,
    String l3,
    String brand,
    List<String> styleCode,
    Long end,
    Long start,
    String jioCode);

  List<PromotionRules> findByActiveAndEndDateLessThan(boolean status, Long dateTimeEpoch);

  List<PromotionRules> findByActiveAndStartDateLessThanAndEndDateGreaterThan(boolean status, Long startDate, Long endDate);

  @Query(
    "{ $and : [" +
      "{l1 :  ?0}," +
      "{l2 : ?1}, " +
      "{l3 : ?2}," +
      "{brand :  ?3}, " +
      "{style : ?4}, " +
      "{user_group :?5}, " +
      "{serviceability_level :  ?6}, " +
      "{serviceability_value : { $in : ?7}}, " +
            "{ $or: [{ duplicate: false }, { duplicate: null}]}" +
      "]}, sort: { 'updatedTime' : -1 }")
  List<PromotionRules> getConflictingRules(String l1, String l2, String l3, String brand, String style, String userGroupType, String serviceabilityLevel, List<String> serviceabilityValue);

  @Query("{ " +
          "'active': ?0, " +
          "'startDate': { '$lt': ?2 }, " +
          "'endDate':   { '$gt': ?3 }, " +
          "$or: [ { 'duplicate': false }, { 'duplicate': null } ]" +
          "}")
  List<PromotionRules> findByActiveAndDuplicateAndStartDateLessThanAndEndDateGreaterThan(boolean active, boolean duplicate, Long fifteenMinutesFromNow, Long fifteenMinutesFromNow1);

  @Query("{ " +
          "'active': ?0, " +
          "'endDate': { '$lt': ?2 }, " +
          "$or: [ { 'duplicate': false }, { 'duplicate': null } ]" +
          "}")
  List<PromotionRules> findByActiveAndDuplicateAndEndDateLessThan(boolean active, boolean duplicate, long l);


}
