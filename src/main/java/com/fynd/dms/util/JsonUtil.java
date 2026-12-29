package com.fynd.dms.util;

import static com.fynd.dms.enums.ErrorCode.INTERNAL_SERVER_ERROR;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;

/** Utility class to convert Json to Object And Object to Json String */
public class JsonUtil {
  private static final ObjectMapper mapper = new ObjectMapper();

  public static String toJson(Object object) {
    try {
      return mapper.writeValueAsString(object);
    } catch (JsonProcessingException e) {
      throw new RuntimeException(e);
    }
  }

  public static <T> T fromJson(String json, Class<T> clazz) {
    try {
      return mapper.readValue(json, clazz);
    } catch (JsonProcessingException e) {
      throw new RuntimeException(e);
    }
  }

  static Gson gson = new Gson();

  public static String getErrorMessageFromResponse(String response) {

    try {
      JsonObject jsonObject = gson.fromJson(response, JsonObject.class);
      if (jsonObject.keySet().contains("message")) {
        JsonElement message = jsonObject.get("message");
        if (message.isJsonPrimitive()) {
          return message.getAsString();
        } else if (message.isJsonArray()) {
          JsonArray messages = message.getAsJsonArray();
          StringBuffer sb = new StringBuffer();
          for (int i = 0; i < messages.size(); i++) {
            String value = messages.get(i).getAsString();
            if (i != 0) {
              sb.append(", ");
            }
            sb.append(value);
          }
          return sb.toString();
        }
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
    return INTERNAL_SERVER_ERROR.getMessage();
  }

  public static String getApplicationId(HttpServletRequest request) {

    try {
      String header = request.getHeader("x-application-data");
      if (StringUtils.isBlank(header)) return null;
      JsonObject jsonObject = gson.fromJson(header, JsonObject.class);
      if (jsonObject.keySet().contains("_id")) {
        return jsonObject.get("_id").getAsString();
      } else {
        return null;
      }
    } catch (Exception e) {
      return null;
    }
  }
}
