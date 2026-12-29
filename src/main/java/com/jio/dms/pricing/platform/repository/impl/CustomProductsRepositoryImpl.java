package com.jio.dms.pricing.platform.repository.impl;

import com.jio.dms.pricing.ajio.constant.CommonConstant;
import com.jio.dms.pricing.platform.repository.CustomProductsRepository;
import com.jio.dms.pricing.platform.repository.model.Products;
import com.jio.dms.pricing.platform.util.CommonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Repository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.limit;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.skip;

@Repository
public class CustomProductsRepositoryImpl implements CustomProductsRepository {
  @Autowired
  private MongoTemplate mongoTemplate;

  @Override
  public List<Products> filterByCategoriesBrandStyle(
          String l1, String l2, String l3, String brand, String style
  ) {

    boolean l1QueryOnNotPresent = CommonUtil.isNullOrBlank(l1) || CommonUtil.isCaseInSensitiveAll(l1);
    boolean l2QueryOnNotPresent = CommonUtil.isNullOrBlank(l2) || CommonUtil.isCaseInSensitiveAll(l2);
    boolean l3QueryOnNotPresent = CommonUtil.isNullOrBlank(l3) || CommonUtil.isCaseInSensitiveAll(l3);
    boolean brandQueryOnNotPresent = CommonUtil.isNullOrBlank(brand);
    boolean styleQueryOnNotPresent = CommonUtil.isNullOrBlank(style);

    Criteria l1Criteria = Criteria.where(CommonConstant.L1);
    Criteria l2Criteria = Criteria.where(CommonConstant.L2);
    Criteria l3Criteria = Criteria.where(CommonConstant.L3);

    Criteria brandCriteria = Criteria.where(CommonConstant.BRAND);
    Criteria styleCriteria = Criteria.where(CommonConstant.STYLE_CODES);

    Criteria l1MatchCriteria = l1QueryOnNotPresent ? l1Criteria.exists(true) : l1Criteria.is(l1);
    Criteria l2MatchCriteria = l2QueryOnNotPresent ? l2Criteria.exists(true) : l2Criteria.is(l2);
    Criteria l3MatchCriteria = l3QueryOnNotPresent ? l3Criteria.exists(true) : l3Criteria.is(l3);
    Criteria brandMatchCriteria = brandQueryOnNotPresent ? brandCriteria.exists(true) : brandCriteria.is(brand);
    Criteria styleMatchCriteria = styleQueryOnNotPresent ? styleCriteria.exists(true) : styleCriteria.in(style);

    Aggregation agg = Aggregation.newAggregation(
            Aggregation.match(new Criteria().andOperator(l1MatchCriteria, l2MatchCriteria, l3MatchCriteria, brandMatchCriteria, styleMatchCriteria))
    );

    AggregationResults<Products> results =
            mongoTemplate.aggregate(agg, "products", Products.class);
    return results.getMappedResults();
  }

  @Override
  public Page<Products> getProductsByStyleCodeBrandL1L2L3Pageable(String l1, String l2, String l3, String brand, String style, Pageable pageable) {
    boolean l1QueryOnNotPresent = CommonUtil.isNullOrBlank(l1) || CommonUtil.isCaseInSensitiveAll(l1);
    boolean l2QueryOnNotPresent = CommonUtil.isNullOrBlank(l2) || CommonUtil.isCaseInSensitiveAll(l2);
    boolean l3QueryOnNotPresent = CommonUtil.isNullOrBlank(l3) || CommonUtil.isCaseInSensitiveAll(l3);
    boolean brandQueryOnNotPresent = CommonUtil.isNullOrBlank(brand);
    boolean styleQueryOnNotPresent = CommonUtil.isNullOrBlank(style);

    Criteria l1Criteria = Criteria.where(CommonConstant.L1);
    Criteria l2Criteria = Criteria.where(CommonConstant.L2);
    Criteria l3Criteria = Criteria.where(CommonConstant.L3);

    Criteria brandCriteria = Criteria.where(CommonConstant.BRAND);
    Criteria styleCriteria = Criteria.where(CommonConstant.STYLE_CODES);

    Criteria l1MatchCriteria = l1QueryOnNotPresent ? l1Criteria.exists(true) : l1Criteria.is(l1);
    Criteria l2MatchCriteria = l2QueryOnNotPresent ? l2Criteria.exists(true) : l2Criteria.is(l2);
    Criteria l3MatchCriteria = l3QueryOnNotPresent ? l3Criteria.exists(true) : l3Criteria.is(l3);
    Criteria brandMatchCriteria = brandQueryOnNotPresent ? brandCriteria.exists(true) : brandCriteria.is(brand);
    Criteria styleMatchCriteria = styleQueryOnNotPresent ? styleCriteria.exists(true) : styleCriteria.in(style);

    Aggregation agg = Aggregation.newAggregation(
            Aggregation.match(new Criteria().andOperator(l1MatchCriteria, l2MatchCriteria,
                    l3MatchCriteria, brandMatchCriteria, styleMatchCriteria)),
            skip(pageable.getPageNumber() * pageable.getPageSize()),
            limit(pageable.getPageSize())
    );

    Aggregation agg1 = Aggregation.newAggregation(
            Aggregation.match(new Criteria().andOperator(l1MatchCriteria, l2MatchCriteria,
                    l3MatchCriteria, brandMatchCriteria, styleMatchCriteria))
    );

    AggregationResults<Products> totalResults =
            mongoTemplate.aggregate(agg1, "products", Products.class);


    final List<Products> results = mongoTemplate
            .aggregate(agg, "products", Products.class)
            .getMappedResults();

    return new PageImpl<>(results, pageable, totalResults.getMappedResults().size());


  }

  @Override
  public Set<Products> getJioCodesByStyleCodeBrandL1L2L3(String l1, String l2, String l3, String brand, String style) {
    boolean l1QueryOnNotPresent = CommonUtil.isNullOrBlank(l1) || CommonUtil.isCaseInSensitiveAll(l1);
    boolean l2QueryOnNotPresent = CommonUtil.isNullOrBlank(l2) || CommonUtil.isCaseInSensitiveAll(l2);
    boolean l3QueryOnNotPresent = CommonUtil.isNullOrBlank(l3) || CommonUtil.isCaseInSensitiveAll(l3);
    boolean brandQueryOnNotPresent = CommonUtil.isNullOrBlank(brand);
    boolean styleQueryOnNotPresent = CommonUtil.isNullOrBlank(style);

    Criteria l1Criteria = Criteria.where(CommonConstant.L1);
    Criteria l2Criteria = Criteria.where(CommonConstant.L2);
    Criteria l3Criteria = Criteria.where(CommonConstant.L3);
    Criteria brandCriteria = Criteria.where(CommonConstant.BRAND);
    Criteria styleCriteria = Criteria.where(CommonConstant.STYLE_CODES);

    Criteria l1MatchCriteria = l1QueryOnNotPresent ? l1Criteria.exists(true) : l1Criteria.is(l1);
    Criteria l2MatchCriteria = l2QueryOnNotPresent ? l2Criteria.exists(true) : l2Criteria.is(l2);
    Criteria l3MatchCriteria = l3QueryOnNotPresent ? l3Criteria.exists(true) : l3Criteria.is(l3);
    Criteria brandMatchCriteria = brandQueryOnNotPresent ? brandCriteria.exists(true) : brandCriteria.is(brand);
    Criteria styleMatchCriteria = styleQueryOnNotPresent ? styleCriteria.exists(true) : styleCriteria.in(style);

    // Create aggregation pipeline
    Aggregation aggregation = Aggregation.newAggregation(
            Aggregation.match(new Criteria().andOperator(l1MatchCriteria, l2MatchCriteria,
                    l3MatchCriteria, brandMatchCriteria, styleMatchCriteria)),
            Aggregation.project().andExclude("_id")
    );

    // Execute aggregation
    AggregationResults<Products> results = mongoTemplate.aggregate(aggregation, "products", Products.class);

    return new HashSet<>(results.getMappedResults());
  }
}
