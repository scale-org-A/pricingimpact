package com.jio.dms.pricing.platform.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.enums.ExcelFileExtension;
import com.jio.dms.pricing.platform.repository.model.PromotionRules;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Date;
import java.util.Objects;

public class CommonUtil {
  // Replaces spaces with underscores in a string
  public static String convertToSnakeCase(String word) {
    if(word == null) { return null; }

    return String.join("_", word.split(" "));
  }

  public static ExcelFileExtension getExcelFileType(MultipartFile file) {
    if (file == null || file.getOriginalFilename() == null) return null;

    String extension = getMultipartFileExtension(file);
    if (extension == null) return null;
    if (extension.equalsIgnoreCase("xls")) return ExcelFileExtension.XLS;
    else if (extension.equalsIgnoreCase("xlsx")) return ExcelFileExtension.XLSX;
    return null;
  }

  public static String getMultipartFileExtension(MultipartFile file) {
    if (file == null || file.getOriginalFilename() == null) return null;

    String fileName = file.getOriginalFilename();
    if (fileName.lastIndexOf(".") == -1) return null;
    return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
  }

  public static boolean isNullOrBlank(String s) {
    return s == null || s.isBlank();
  }

  public static boolean isPresent(String s) {
    return !isNullOrBlank(s);
  }

  public static ObjectMapper getObjectMapper() {
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
    objectMapper.registerModule(new JavaTimeModule());
    return objectMapper;
  }

  public static boolean isCaseInSensitiveAll(String str) {
    return CommonConstant.ALL.equalsIgnoreCase(str);
  }

  public static String stripPercentageFromString(String str) {
    return str.charAt(str.length() - 1) == '%' ? str.substring(0, str.length() - 1) : str;
  }

  public static Double roundToNDecimals(Double value, int n) {
    if(value == null) return value;

    double scale = Math.pow(10, n);
    return Math.round(value * scale) / scale;
  }

  public static boolean isCollectionNotEmpty(Collection<?> collection) {
    return !CollectionUtils.isEmpty(collection);
  }

  public static Boolean isPorticoRule(PromotionRules rule){
    return Objects.nonNull(rule.getArticleId()) && Objects.isNull(rule.getL1()) && Objects.isNull(rule.getL2()) && Objects.isNull(rule.getL3()) && Objects.isNull(rule.getBrand()) && Objects.isNull(rule.getStyle());
  }

  public static long parseDateOrDefault(String dateString, long defaultValue) {
    if (CommonUtil.isNullOrBlank(dateString)) return defaultValue;
    try {
      SimpleDateFormat df = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");
      Date date = df.parse(dateString);
      return date.toInstant().toEpochMilli();
    } catch (Exception e) {

      return defaultValue;
    }
  }

  public static String hashTheString(String input) throws NoSuchAlgorithmException {
    String hashtext;
    MessageDigest md = MessageDigest.getInstance("MD5");
    byte[] messageDigest = md.digest(input.getBytes());
    hashtext = convertToHex(messageDigest);
    return hashtext;
  }

  public static String convertToHex(final byte[] messageDigest) {
    BigInteger bigint = new BigInteger(1, messageDigest);
    String hexText = bigint.toString(16);
    while (hexText.length() < 32) {
      hexText = "0".concat(hexText);
    }
    return hexText;
  }

  public static String formatDate(Long date) {
    Instant instant = Instant.ofEpochMilli(date);
    LocalDateTime localDateTime = instant.atZone(ZoneId.systemDefault()).toLocalDateTime();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy hh:mm:ss a");
    return localDateTime.format(formatter);
  }

  public static boolean isDateRangeConflicting(long existingRuleStart, long existingRuleEnd, long newRuleStart, long newRuleEnd) {
    return existingRuleEnd >= newRuleStart && existingRuleStart <= newRuleEnd;
  }

}
