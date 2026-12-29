package com.fynd.dms.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fynd.dms.util.CommonUtils;
import com.google.gson.Gson;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.web.client.RestTemplate;

@Configuration
public class ApplicationConfig {

  @Value("${spring.data.mongodb.uri}")
  private String mongoDbUri;

  @Bean
  public RestTemplate restTemplate() {
    return new RestTemplate();
  }

  @Bean
  public ObjectMapper objectMapper() {
    return new ObjectMapper();
  }

  @Bean
  public MongoClient mongo() {
    ConnectionString connectionString = new ConnectionString(mongoDbUri);
    MongoClientSettings mongoClientSettings =
        MongoClientSettings.builder().applyConnectionString(connectionString).build();

    return MongoClients.create(mongoClientSettings);
  }

  @Bean
  public MongoTemplate mongoTemplate() {
    return new MongoTemplate(mongo(), CommonUtils.getDatabaseNameFromUri(mongoDbUri));
  }

  @Bean
  public Gson gson() {
    return new Gson();
  }
}
