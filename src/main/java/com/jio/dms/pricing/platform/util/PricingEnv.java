package com.jio.dms.pricing.platform.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
public class PricingEnv {
  @Autowired
  private Environment environment;

  public boolean isDev() {
    String[] activeProfiles = environment.getActiveProfiles();
    for (String profile : activeProfiles) {
      if (profile.equalsIgnoreCase("local")) {
        return true;
      }
    }
    return false;
  }
}
