package com.jio.dms.pricing.platform.constant;

import java.util.List;
import java.util.Map;

public class CommonConstant {
  public static final String AJIO_DIST = "AJIO_DIST";
  public static final String AJIO_B2B = "AJIO_B2B";
  public static final String AJIO = "AJIO";
  public static final String NETMEDS = "NETMEDS";
  public static final String TEXT_CSV_TYPE = "text/csv";

  public static final int SUCCESS = 0;
  public static final int FAILURE = 1;

  public static final String DISABLE_RULES_CRON = "DISABLE_RULES_CRON";
  public static final String REDRIVE_DLT_CRON = "REDRIVE_DLT_CRON";
  public static final String B2B = "b2b";
  public static final String GENERIC = "GENERIC";

  public static final Integer SignedUrlExpiry = 1800;
  public static final String PRODUCT_PRICE = "productPrice";
  public static final String RETAILER_DATA = "retailerData";
  public static final String WHOLESALER_DATA = "wholeSalerData";
  public static final String PRODUCT_PRICE_DIST = "productPriceDist";
  public static final String EXISTING_RULES_EXCEL_NAME = "Existing Rules";
  public static final String EXPIRED_RULES_EXCEL_NAME = "Expired Rules";
//  public static final String XLS_FILE_EXTENSION = "xls";

  public static final String XLSX_FILE_EXTENSION = "xlsx";

  public static final String XLSX_MIME_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
  public static final Map<String, List<String>> FILE_UPLOAD_OPTIONS = Map.of(AJIO_B2B, List.of("RULES_UPLOAD"), NETMEDS, List.of("RULES_UPLOAD"));

  public static final String ACTION_EXISTING_RULES_DOWNLOAD = "Existing Price Mark up / Down";

  public static final String ACTION_EXPIRED_RULES_DOWNLOAD = "Expired Price Mark up / Down";
  public static final String ACTION_TD_CRON = "TD CRON EXPIRY/STARTING";
  public static final String ACTION_PRICE_FEED = "PRICE FEED";

  public static final String ALL = "all";

  public static final String REQUEST_ID = "requestID";
  public static final Long ONE_SECOND = Long.valueOf(1000);
  public static final Long ONE_MINUTE = ONE_SECOND * 60;
  public static final Long ONE_HOUR = ONE_MINUTE * 60;
  public static final Long ONE_DAY = ONE_HOUR * 24;
  public static final Long ONE_WEEK = ONE_DAY * 7;
  public static final Long ONE_MONTH = ONE_DAY * 30;
  public static final Long ONE_YEAR = ONE_DAY * 365;

  public static final String AUTHORIZATION = "Authorization";
  public static final String BEARER = "Bearer ";
  public static final String TENANT_ID ="tenantId" ;
  public static final String LOB = "lob";
  public static final String USER_NAME = "username";
  public static final String HSN_TAX_DETAIL_REQUEST = "hsnTaxDetailRequest";
  public static final String PASSWORD = "password";
  public static final String LOGIN_TYPE = "loginType";
  public static final String DOCUMENT_TYPE = "0001";
  public static final String FYND_PRODUCT_CREATION_FEED = "FYND_PRODUCT_CREATION_FEED";
  public static final String FYND_SIZE_CREATION_FEED = "FYND_SIZE_CREATION_FEED";
  public static final String VMS_FEED = "VMS_FEED";
  public static final Integer BRAND_MOTHERCARE = 1079;
  //Impact
  public static final String DISABLE_IMPACT_SHEET_CRON = "DISABLE_IMPACT_SHEET_CRON";
  public static final String GENERATE_IMPACT_SHEET_CRON = "GENERATE_IMPACT_SHEET_CRON";

}
