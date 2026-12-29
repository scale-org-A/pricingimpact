package com.jio.dms.pricing.netmeds.constant;

import java.util.List;
import java.util.Map;

public class CommonConstant {
  public static final String PRICE_FOR_JIOCODE = "PRICE_FOR_JIOCODE";
  public static final List<String> FILE_DETAILS_NETMEDS_BD =
      List.of(
          "User Type",
              "Assignment",
              "Assignment Values",
              "DPCO",
              "Scheudle H",
              "Schedule H1",
              "Schedule NP",
              "Schedule C",
              "Schedule C1",
              "Schedule F",
              "Schedule M",
              "Schedule O",
              "Schedule X",
              "Schedule OTX",
              "Start Date",
              "Start Time",
              "End Date",
              "End Time",
              "Error"
              );

  public static final List<String> FILE_DETAILS_NETMEDS_AD =
          List.of(
                  "User Type",
                  "Assignment",
                  "Assignment Values",
                  "Item Code",
                  "Brand ID",
                  "L1",
                  "L2",
                  "L3",
                  "Discount %age",
                  "Start Date",
                  "Start Time",
                  "End Date",
                  "End Time",
                  "Error"
          );

  public static final List<String> USER_TYPE_LIST =
          List.of(
                  "Retailer",
                  "Wholesaler",
                  "Distributor");

  public static final List<String> ASSIGNMENT_LIST =
          List.of(
                  "Merchant Cohort ID",
                  "Pincode Cohort",
                  "State Cohort",
                  "Global Cohort");

  public static final String USER_TYPE_COLUMN = "User Type";
  public static final String ASSIGNMENT_COLUMN = "Assignment";
  public static final String ASSIGNMENT_VALUES_COLUMN = "Assignment Value";
  public static final String DPCO_COLUMN = "DPCO";
  public static final String SCHEDULE_H_COLUMN = "Schedule H";
  public static final String SCHEDULE_H1_COLUMN = "Schedule H1";
  public static final String SCHEDULE_NP_COLUMN = "Schedule NP";
  public static final String SCHEDULE_C_COLUMN = "Schedule C";
  public static final String SCHEDULE_C1_COLUMN = "Schedule C1";
  public static final String SCHEDULE_F_COLUMN = "Schedule F";
  public static final String SCHEDULE_M_COLUMN = "Schedule M";
  public static final String SCHEDULE_O_COLUMN = "Schedule O";
  public static final String SCHEDULE_X_COLUMN = "Schedule X";
  public static final String SCHEDULE_OTX_COLUMN = "Schedule X";
  public static final String START_DATE_COLUMN = "Start Date";
  public static final String START_TIME_COLUMN = "Start Time";
  public static final String END_DATE_COLUMN = "End Date";
  public static final String END_TIME_COLUMN = "End Time";
  public static final String ERROR_COLUMN = "Error";

  public static final String ITEM_CODE_COLUMN = "Item Code";
  public static final String BRAND_ID_COLUMN = "Brand ID";
  public static final String L1_COLUMN = "L1";
  public static final String L2_COLUMN = "L2";
  public static final String L3_COLUMN = "L3";
  public static final String DISCOUNT_COLUMN = "Discount %";

  // IS_DPCO comes in tags array in netmeds product webhook
  public static final String IS_DPCO = "IS_DPCO";

  // Keys in this map are the tags present on netmeds platform catalogue against a product
  // Values are the ones we store in the database as schedule
  public static final Map<String, String> SCHEDULES_MAP = Map.of(
          "Scheduled-H", "h",
          "Scheduled-O", "o",
          "NP", "np"
  );
}
