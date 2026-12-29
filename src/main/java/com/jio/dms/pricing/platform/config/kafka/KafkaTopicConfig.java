package com.jio.dms.pricing.platform.config.kafka;

import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaTopicConfig {

  @Value(value = "${pricing.kafka.bootstrap-servers}")
  private String bootstrapAddress;

  @Value(value = "${pricing.price_processor_topic}")
  private String priceProcessorTopic;

  @Value(value = "${pricing.price_processor_topic_partitions}")
  private int priceProcessorTopicPartitions;

  @Value(value = "${pricing.fynd_topic}")
  private String fyndTopic;

  @Value(value = "${pricing.fynd_topic_partitions}")
  private int fyndTopicPartitions;

  @Value(value = "${pricing.hybris_price_topic}")
  private String hybrisPriceTopic;

  @Value(value = "${pricing.hybris_price_topic_partitions}")
  private int hybrisPriceTopicPartitions;

  @Value(value = "${pricing.rules_meta_topic}")
  private String rulesMetaTopic;

  @Value(value = "${pricing.rules_meta_topic_partitions}")
  private int rulesMetaTopicPartitions;

  @Value(value = "${pricing.hybris_price_ack_topic}")
  private String hybrisPriceAckTopic;

  @Value(value = "${pricing.hybris_price_ack_topic_partitions}")
  private int hybrisPriceAckTopicPartitions;

  @Value(value = "${pricing.ajio_dist_price_update_topic}")
  private String ajioDistPriceUpdateTopic;

  @Value(value = "${pricing.ajio_dist_price_update_topic_partitions}")
  private int ajioDistPriceUpdateTopicPartitions;


  @Bean
  public KafkaAdmin kafkaAdmin() {
    Map<String, Object> configs = new HashMap<>();
    configs.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapAddress);
    return new KafkaAdmin(configs);
  }

  @Bean
  public NewTopic priceProcessorTopic() {
    return TopicBuilder.name(priceProcessorTopic)
      .partitions(priceProcessorTopicPartitions)
      .build();
  }

  @Bean
  public NewTopic fyndCatalogueUpdaterTopic() {
    return TopicBuilder.name(fyndTopic)
      .partitions(fyndTopicPartitions)
      .build();
  }

  @Bean
  public NewTopic rulesMetaTopic() {
    return TopicBuilder.name(rulesMetaTopic)
      .partitions(rulesMetaTopicPartitions)
      .build();
  }

  @Bean
  public NewTopic hybrisPriceTopic() {
    return TopicBuilder.name(hybrisPriceTopic)
      .partitions(hybrisPriceTopicPartitions)
      .build();
  }

  @Bean
  public NewTopic hybrisPriceAckTopic() {
    return TopicBuilder.name(hybrisPriceAckTopic)
      .partitions(hybrisPriceAckTopicPartitions)
      .build();
  }
  @Bean
  public NewTopic ajioDistPriceUpdateTopic() {
    return TopicBuilder.name(ajioDistPriceUpdateTopic)
        .partitions(ajioDistPriceUpdateTopicPartitions)
        .build();
  }
}
