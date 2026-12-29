package com.fynd.dms.util;

import com.fynd.dms.constants.CommonConstants;
import com.google.common.io.Files;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@Slf4j
public class CommonUtils {

  private final Gson gson;

  private static final Logger logger = LoggerFactory.getLogger(CommonUtils.class.getName());



  public CommonUtils(
      Gson gson
      ) {
    this.gson = gson;
  }

  public static boolean validate(Pattern regex, String pattern) {
    Matcher matcher = regex.matcher(pattern);
    return matcher.find();
  }

  public static boolean isValidLocalDate(String dateStr) {
    try {
      LocalDate.parse(dateStr);
      return true;
    } catch (DateTimeParseException e) {
      return false;
    }
  }

  public static String getDatabaseNameFromUri(String uri) {
    String[] intermediateArray = uri.contains("?") ? uri.split("/?")[0].split("/") : uri.split("/");
    return StringUtils.trim(intermediateArray[intermediateArray.length - 1]);
  }


  public static Integer getDiscountPercentage(Double marked, Double effective) {
    return Double.valueOf(((marked - effective) / effective) * 100.0).intValue();
  }

  public static Double getDecimalValueWithFractionDigits(Double value, Integer fractionDigits) {
    if (value != null) {
      DecimalFormat df = new DecimalFormat();
      df.setMaximumFractionDigits(fractionDigits);
      return Double.parseDouble(df.format(value).replace(",", StringUtils.EMPTY));
    }
    return 0.0;
  }

  public static String convertDate(String beatDate) {
    try {
      SimpleDateFormat excelFormat = new SimpleDateFormat(CommonConstants.EXCEL_FORMAT_DATE);
      SimpleDateFormat dbFormat = new SimpleDateFormat(CommonConstants.DB_FORMAT_DATE);
      Date date = excelFormat.parse(beatDate);
      String beatDateUpdated = dbFormat.format(date);
      logger.atInfo()
          .addKeyValue("beatDate", beatDateUpdated);
      return beatDateUpdated;
    } catch (Exception e) {
      logger.atError()
          .log("Error while converting to beatDate format", e);
      return null;
    }
  }

  public static String convertDateFromOneFormatToOther(
      String beatDate, String fromFormatString, String toFormatString) {
    try {
      SimpleDateFormat fromFormat = new SimpleDateFormat(fromFormatString);
      SimpleDateFormat toFormat = new SimpleDateFormat(toFormatString);
      Date date = fromFormat.parse(beatDate);
      String updatedDate = toFormat.format(date);
      logger.atInfo().addKeyValue("updatedDate", updatedDate);
      return updatedDate;
    } catch (Exception e) {
      logger.atError().log("Error while converting to beatDate format", e);
      return null;
    }
  }

  public static File convertToXlsFile(ByteArrayInputStream inputStream, String fileName)
      throws IOException {
    File file = new File(Files.createTempDir(), fileName + ".xlsx");
    byte[] buffer = new byte[inputStream.available()];
    inputStream.read(buffer);
    Files.write(buffer, file);
    return file;
  }

  public static byte[] convertFileToByteArray(File file) throws IOException {
    FileInputStream fl = new FileInputStream(file);
    byte[] arr = new byte[(int) file.length()];

    fl.read(arr);
    fl.close();
    return arr;
  }

  public static Map<String, String> extractBuyersData(String cookieString) {
    Pattern pattern = Pattern.compile("buyersData=([^;]+)");
    Matcher matcher = pattern.matcher(cookieString);
    String buyersData = matcher.find() ? matcher.group(1) : null;
    if (StringUtils.isNotBlank(buyersData)) {
      return decryptBase64(buyersData);
    }
    return null;
  }

  private static Map<String, String> decryptBase64(String data) {
    byte[] decodedBytes = Base64.getDecoder().decode(data);
    String decryptedData = new String(decodedBytes, StandardCharsets.UTF_8);

    return parseBuyersData(decryptedData);
  }

  private static Map<String, String> parseBuyersData(String buyersData) {
    String dataWithoutBraces = buyersData.substring(1, buyersData.length() - 1);
    String[] keyValuePairs = dataWithoutBraces.split(",");

    Map<String, String> buyersDataMap = new HashMap<>();
    for (String pair : keyValuePairs) {
      String[] keyValue = pair.split(":");
      if (keyValue.length == 2) {
        String key = keyValue[0].trim().replace("\"", "");
        String value = keyValue[1].trim().replace("\"", "");
        buyersDataMap.put(key, value);
      }
    }
    return buyersDataMap;
  }

  public static Boolean safeBoolean(Object value) {
    if (Objects.isNull(value)) {
      return false;
    }
    return Boolean.parseBoolean(String.valueOf(value));
  }
  public static boolean isValidMobileNumber(String mobileNumber) {
    return Pattern.compile("^\\d{10}$").matcher(mobileNumber).matches();
  }
}
