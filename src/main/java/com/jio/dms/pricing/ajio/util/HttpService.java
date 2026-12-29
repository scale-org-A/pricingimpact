package com.jio.dms.pricing.ajio.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@Slf4j
public class HttpService {

  private final RestTemplate restTemplate;

  @Autowired
  public HttpService(RestTemplate restTemplate) {
    this.restTemplate = restTemplate;
  }

  // GET request with response type
  public <T> T get(String url, Class<T> responseType) throws Exception {
    try {
      ResponseEntity<T> responseEntity = restTemplate.exchange(url, HttpMethod.GET, null, responseType);
      return responseEntity.getBody();
    } catch (Exception e) {
      log.error("Error during GET request to URL: {}", url, e);
      throw new Exception("Error during GET request: " + e.getMessage());
    }
  }

  // GET request with custom headers
  public <T> T get(String url, HttpHeaders customHeaders, Class<T> responseType) throws Exception {
    try {
      HttpEntity<String> entity = new HttpEntity<>(customHeaders);
      ResponseEntity<T> responseEntity = restTemplate.exchange(url, HttpMethod.GET, entity, responseType);
      return responseEntity.getBody();
    } catch (Exception e) {
      log.error("Error during GET request with headers to URL: {}", url, e);
      throw new Exception("Error during GET request with headers: " + e.getMessage());
    }
  }

  // POST request with custom headers and body
  public <T> T post(String url, HttpHeaders customHeaders, Object body, Class<T> responseType) throws Exception {
    try {
      HttpEntity<Object> entity = new HttpEntity<>(body, customHeaders);
      ResponseEntity<T> responseEntity = restTemplate.exchange(url, HttpMethod.POST, entity, responseType);
      log.info("Response status code: {}", responseEntity.getStatusCode());
      return responseEntity.getBody();
    } catch (Exception e) {
      log.error("Error during POST request to URL: {}", url, e);
      throw new Exception("Error during POST request: " + e.getMessage());
    }
  }

  public <T> T post(String url, HttpHeaders customHeaders, Object body, ParameterizedTypeReference<T> responseType) throws Exception {
    try {
      HttpEntity<Object> entity = new HttpEntity<>(body, customHeaders);

      // Use exchange method with ParameterizedTypeReference to handle the list response
      ResponseEntity<T> responseEntity = restTemplate.exchange(url, HttpMethod.POST, entity, responseType);

      log.info("Response status code: {}", responseEntity.getStatusCode());
      return responseEntity.getBody();
    } catch (Exception e) {
      log.error("Error during POST request to URL: {}", url, e);
      throw new Exception("Error during POST request: " + e.getMessage());
    }
  }

}
