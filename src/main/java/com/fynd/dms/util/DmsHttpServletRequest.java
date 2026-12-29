package com.fynd.dms.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import java.util.HashMap;
import java.util.Map;

public class DmsHttpServletRequest extends HttpServletRequestWrapper {

  private Map<String, String> dmsHeaderMap = null;

  public DmsHttpServletRequest(HttpServletRequest request) {
    super(request);
    dmsHeaderMap = new HashMap();
  }

  public void addHeader(String name, String value) {
    dmsHeaderMap.put(name, value);
  }

  @Override
  public String getParameter(String name) {
    String paramValue = super.getParameter(name); // query Strings
    if (paramValue == null) {
      paramValue = dmsHeaderMap.get(name);
    }
    return paramValue;
  }
}
