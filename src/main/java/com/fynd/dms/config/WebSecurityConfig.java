package com.fynd.dms.config;

import com.fynd.dms.util.AuthUrls;
import com.fynd.dms.util.DMSRequestFilter;
import com.jio.dms.pricing.platform.config.basicAuth.AuthRequestFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class WebSecurityConfig {


  //Update white list in jwt request filter
  public static final String[] WHITELIST = {
      "/tenants/*",
      "/_healthz",
      "/_readyz",
      "/dms/pricing/api/v1/product/test/getDetails",
      "/dms/pricing/api/v1/product/test/pushProducts",
      "/dms/pricing/api/v1/product/testCron/rules",
      "/dms/pricing/api/testCron/impact",
      "/api/v1/tenants",
      "/event/webhook",
      "/pricing/api/v1/tenant/config/file",
  };

  private static final String[] TO_BE_AUTHENTICATED_LIST = {
          "/dms/pricing/webhook/api/v1/ajio",
          "/dms/pricing/api/v1/product/price",
          "/dms/pricing/api/v2/product/price",
  };

  @Autowired
  private AuthRequestFilter authRequestFilter;
  @Autowired
  private DMSRequestFilter dmsRequestFilter;
  @Value("${spring.profiles.active}")
  private String activeProfile;

  @Autowired
  public void configureGlobal(AuthenticationManagerBuilder auth) throws Exception {
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return NoOpPasswordEncoder.getInstance();
  }

  @Bean
  public AuthenticationManager authenticationManagerBean(
      AuthenticationConfiguration authenticationConfiguration) throws Exception {
    return authenticationConfiguration.getAuthenticationManager();
  }

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception {
    httpSecurity
        .cors().and()
        .csrf()
        .disable()
        .authorizeRequests()
        .requestMatchers(WHITELIST)
        .permitAll()
        .requestMatchers(AuthUrls.JWT_AUTH).permitAll()
        .and()
        .addFilterBefore(authRequestFilter, UsernamePasswordAuthenticationFilter.class)
        .authorizeRequests()
        .requestMatchers(TO_BE_AUTHENTICATED_LIST).authenticated()
        .anyRequest()
        .permitAll()
        .and()
        .sessionManagement()
        .sessionCreationPolicy(SessionCreationPolicy.STATELESS);
    httpSecurity.headers().frameOptions().disable();
    //  httpSecurity.addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);
    return httpSecurity.build();
  }

  @Bean
  CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(Arrays.asList("http://localhost:8080", "https://*.jmpx2.de", "http://*.jmpx3.de", "http://*reliancedms.com"));
    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "OPTIONS"));
    configuration.setAllowedHeaders(Arrays.asList("Authorization", "Cache-Control", "Content-Type"));
    configuration.setExposedHeaders(Arrays.asList("Authorization", "Access-Control-Allow-Origin"));
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }
}
