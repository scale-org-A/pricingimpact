package com.fynd.dms.config.factory;

import com.fynd.dms.config.FyndClient;
import com.sdk.application.ApplicationClient;

import java.util.Map;

public interface FactoryInterface {

  ApplicationClient getApplicationClient();

  FyndClient getFyndClient();

  Map<String,String> getFyndCredentials();
}
