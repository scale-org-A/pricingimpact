package com.jio.dms.pricing.platform.repository.impl;

import com.jio.dms.pricing.ajio.constant.CommonConstant;
import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.repository.CustomPromotionRulesRepository;
import com.jio.dms.pricing.platform.repository.model.PromotionRules;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AjioDistPromotionRulesRepositoryImpl implements CustomPromotionRulesRepository {

  @Autowired
  private MongoTemplate mongoTemplate;

  @Override
  public List<PromotionRules> findRulesGroupedByValues(boolean active) {
    Aggregation agg =
      Aggregation.newAggregation(
        Aggregation.match(Criteria.where(CommonConstant.ACTIVE).is(active)),
        Aggregation.match(Criteria.where("tenant").is(Tenant.AJIO_DIST)),
        Aggregation.match(Criteria.where(CommonConstant.STARTDATE).lt(System.currentTimeMillis())),
        Aggregation.group(
            CommonConstant.STARTDATE,
            CommonConstant.ENDDATE,
            CommonConstant.L1,
            CommonConstant.L2,
            CommonConstant.L3,
            CommonConstant.USER_GROUP,
            CommonConstant.BRAND,
            CommonConstant.STYLE,
            CommonConstant.S_VALUE,
            CommonConstant.S_LEVEL,
            CommonConstant.ABSOLUTE_PRICE,
            CommonConstant.RETAILER_MARGIN,
            CommonConstant.ADDITIONAL_SCHEME,
            CommonConstant.FINAL_DISTRIBUTOR_MARGIN,
            CommonConstant.RULE_CREATED_BY,
            CommonConstant.UPDATED_TIME,
                        CommonConstant.ARTICLE_ID)
          .first(CommonConstant.ACTIVE)
          .as(CommonConstant.ACTIVE)
          .first(CommonConstant.STARTDATE)
          .as(CommonConstant.STARTDATE)
          .first(CommonConstant.ENDDATE)
          .as(CommonConstant.ENDDATE)
          .first(CommonConstant.L1)
          .as(CommonConstant.L1)
          .first(CommonConstant.L2)
          .as(CommonConstant.L2)
          .first(CommonConstant.L3)
          .as(CommonConstant.L3)
          .first(CommonConstant.USER_GROUP)
          .as(CommonConstant.USER_GROUP)
          .first(CommonConstant.BRAND)
          .as(CommonConstant.BRAND)
          .first(CommonConstant.STYLE)
          .as(CommonConstant.STYLE)
          .first(CommonConstant.S_VALUE)
          .as(CommonConstant.S_VALUE)
          .first(CommonConstant.S_LEVEL)
          .as(CommonConstant.S_LEVEL)
          .first(CommonConstant.ABSOLUTE_PRICE)
          .as(CommonConstant.ABSOLUTE_PRICE)
          .first(CommonConstant.RETAILER_MARGIN)
          .as(CommonConstant.RETAILER_MARGIN)
          .first(CommonConstant.ADDITIONAL_SCHEME)
          .as(CommonConstant.ADDITIONAL_SCHEME)
          .first(CommonConstant.FINAL_DISTRIBUTOR_MARGIN)
          .as(CommonConstant.FINAL_DISTRIBUTOR_MARGIN)
          .first(CommonConstant.UPDATED_TIME)
          .as(CommonConstant.UPDATED_TIME)
          .first(CommonConstant.RULE_CREATED_BY)
          .as(CommonConstant.RULE_CREATED_BY)
                .first(CommonConstant.ARTICLE_ID)
                .as(CommonConstant.ARTICLE_ID),
          Aggregation.sort(Sort.Direction.ASC, CommonConstant.STARTDATE),
        Aggregation.project()
          .andInclude(
            CommonConstant.ACTIVE,
            CommonConstant.STARTDATE,
            CommonConstant.ENDDATE,
            CommonConstant.L1,
            CommonConstant.L2,
            CommonConstant.L3,
            CommonConstant.USER_GROUP,
            CommonConstant.BRAND,
            CommonConstant.STYLE,
            CommonConstant.S_VALUE,
            CommonConstant.S_LEVEL,
            CommonConstant.ABSOLUTE_PRICE,
            CommonConstant.RETAILER_MARGIN,
            CommonConstant.ADDITIONAL_SCHEME,
            CommonConstant.FINAL_DISTRIBUTOR_MARGIN,
            CommonConstant.RULE_CREATED_BY,
            CommonConstant.ARTICLE_ID,
            CommonConstant.UPDATED_TIME));

    AggregationResults<PromotionRules> results =
      mongoTemplate.aggregate(agg, "promotion_rules", PromotionRules.class);
    return results.getMappedResults();
  }
}
