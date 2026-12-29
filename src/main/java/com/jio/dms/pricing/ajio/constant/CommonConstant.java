package com.jio.dms.pricing.ajio.constant;

import com.jio.dms.pricing.platform.util.CommonUtil;

import java.util.List;
import java.util.stream.Stream;

public class CommonConstant {
  public static final String PRICE_FOR_JIOCODE = "PRICE_FOR_JIOCODE";
  public static final List<String> FILE_DETAILS_AJIO =
    List.of(
      "User Group Type",
      "Serviceability Level",
      "Serviceability Value",
      "L1(Family)",
      "L2(Class)",
      "L3(Brick)",
      "Brand ID",
      "Style ID",
      "startdate",
      "endDate",
      "Mark up/down %age",
      "Error");
  public static final List<String> FILE_DETAILS_AJIO_DIST =
          List.of(
                  "Serviceability Level",
                  "Serviceability Value",
                  "L1(Family)",
                  "L2(Class)",
                  "L3(Brick)",
                  "Brand ID",
                  "Style ID",
                  "Article ID",
                  "Absolute Price",
                  "Retailer Margin %",
                  "Additional Scheme %",
                  "Distributor Margin %",
                  "startdate",
                  "enddate",
                  "Error"
          );
  public static final String USER_GROUP_COLUMN = "User Group Type";
  public static final String SERVICEABILITY_LEVEL_COLUMN = "Serviceability Level";
  public static final String SERVICEABILITY_VALUE_COLUMN = "Serviceability Value";
  public static final String L1_COLUMN = "L1(Family)";
  public static final String L2_COLUMN = "L2(Class)";
  public static final String L3_COLUMN = "L3(Brick)";
  public static final String BRAND_ID_COLUMN = "Brand ID";
  public static final String STYLE_ID_COLUMN = "Style ID";
  public static final String ARTICLE_ID_COLUMN = "Article ID";
  public static final String ABSOLUTE_PRICING_COLUMN = "Absolute Price";
  public static final String RETAILER_MARGIN_COLUMN = "Retailer Margin %";
  public static final String ADDITIONAL_SCHEME_COLUMN = "Additional Scheme %";
  public static final String DISTRIBUTOR_MARGIN_COLUMN = "Distributor Margin %";
  public static final String FINAL_DISTRIBUTOR_MARGIN_COLUMN = "Final Distributor Margin % / Absolute Price";
  public static final String START_DATE_COLUMN = "startdate";
  public static final String END_DATE_COLUMN = "endDate";
  public static final String VALUE_COLUMN = "Mark up/down %age";
  public static final String CB_COLUMN = "Rule Created/Modified by";
  public static final String CA_COLUMN = "Rule upload time stamp";
  public static final String ERROR_COLUMN = "Error";
  public static final String OB_ADDRESS_TYPE = "BILL_TO_PARTY";
  public static final String L1 = "l1";
  public static final String L2 = "l2";
  public static final String L3 = "l3";
  public static final String USER_GROUP = "user_group";
  public static final String STYLE = "style";
  public static final String STYLE_CODES = "style_codes";
  public static final String BRAND = "brand";
  public static final String S_VALUE = "serviceability_value";
  public static final String ARTICLE_ID = "articleId";
  public static final String S_LEVEL = "serviceability_level";
  public static final String RULE_CREATED_BY = "ruleCreatedBy";
  public static final String UPDATED_TIME = "updatedTime";
  public static final String VALUE = "value";
  public static final String ACTIVE = "active";
  public static final String STARTDATE = "startDate";
  public static final String ENDDATE = "endDate";

  public static final String RETAILER = "Retailer";
  public static final String DISTRIBUTOR = "Distributor";
  public static final String WHOLESALE_STORE = "Wholesale Store";
  public static final String WHOLESALE_PROGRAM = "Wholesale Program";
  public static final String RETAILER_MARGIN = "retailerMargin";
  public static final String ADDITIONAL_SCHEME = "additionalScheme";
  public static final String FINAL_DISTRIBUTOR_MARGIN = "finalDistributorMargin";
  public static final String ABSOLUTE_PRICE = "absolutePrice";
  public static final String VIRTUAL = "VIRTUAL";

  public static final List<String> MERCHANT_TYPES = List.of(RETAILER, DISTRIBUTOR, WHOLESALE_STORE, WHOLESALE_PROGRAM);
  public static final List<String> B2B_MERCHANT_ENUMS = Stream.of(
      RETAILER, WHOLESALE_STORE, WHOLESALE_PROGRAM).map(type -> CommonUtil.convertToSnakeCase(type.toUpperCase())).toList();
  public static final List<String> AJIO_DIST_MERCHANT_TYPES = List.of(DISTRIBUTOR);
}
