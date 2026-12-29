package com.jio.dms.pricing.platform.config.kafka;

import com.jio.dms.pricing.ajio.model.VMSDataDTO;
import com.jio.dms.pricing.platform.ingestor.dto.HybrisAckDTO;
import com.jio.dms.pricing.platform.ingestor.dto.ProcessPriceDTO;
import com.jio.dms.pricing.platform.repository.model.PrecomputedData;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class DMSProducerConfig {
  @Value("${pricing.kafka.bootstrap_servers}")
  private String pricingBootstrapServers;

  @Bean
  public ProducerFactory<String, ProcessPriceDTO> fyndProducerFactory() {
    Map<String, Object> configProps = new HashMap<>();
    configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, pricingBootstrapServers);
    configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
    configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
    return new DefaultKafkaProducerFactory<>(configProps);
  }


  @Bean
  @Qualifier("fyndProducerFactoryTemplate")
  public KafkaTemplate<String, ProcessPriceDTO> fyndProducerFactoryTemplate() {
    return new KafkaTemplate<>(fyndProducerFactory());
  }

  @Bean
  public ProducerFactory<String, ProcessPriceDTO> processPriceFactory() {
    Map<String, Object> configProps = new HashMap<>();
    configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, pricingBootstrapServers);
    configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
    configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
    return new DefaultKafkaProducerFactory<>(configProps);
  }


  @Bean
  @Qualifier("processPriceFactoryTemplate")
  public KafkaTemplate<String, ProcessPriceDTO> processPriceFactoryTemplate() {
    return new KafkaTemplate<>(processPriceFactory());
  }

  @Bean
  public ProducerFactory<String, ProcessPriceDTO> rulesMetaFactory() {

    Map<String, Object> configProps = new HashMap<>();
    configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, pricingBootstrapServers);
    configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
    configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
    return new DefaultKafkaProducerFactory<>(configProps);
  }

  @Bean
  @Qualifier("rulesMetaFactoryTemplate")
  public KafkaTemplate<String, ProcessPriceDTO> rulesMetaFactoryTemplate() {
    return new KafkaTemplate<>(rulesMetaFactory());
  }

  @Bean
  public ProducerFactory<String, VMSDataDTO> hybrisPriceFactory() {
    Map<String, Object> configProps = new HashMap<>();
    configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, pricingBootstrapServers);
    configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
    configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
    return new DefaultKafkaProducerFactory<>(configProps);
  }

  @Bean
  @Qualifier("hybrisPriceFactoryTemplate")
  public KafkaTemplate<String, VMSDataDTO> hybrisPriceFactoryTemplate() {
    return new KafkaTemplate<>(hybrisPriceFactory());
  }

  @Bean
  public ProducerFactory<String, HybrisAckDTO> hybrisPriceAckFactory() {
    Map<String, Object> configProps = new HashMap<>();
    configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, pricingBootstrapServers);
    configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
    configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
    return new DefaultKafkaProducerFactory<>(configProps);
  }

  @Bean
  @Qualifier("hybrisPriceAckFactoryTemplate")
  public KafkaTemplate<String, HybrisAckDTO> hybrisPriceAckFactoryTemplate() {
    return new KafkaTemplate<>(hybrisPriceAckFactory());
  }

  @Bean
  public ProducerFactory<String, PrecomputedData> ajioDistPriceUpdateFactory() {
    Map<String, Object> configProps = new HashMap<>();
    configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, pricingBootstrapServers);
    configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
    configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
    return new DefaultKafkaProducerFactory<>(configProps);
  }

  @Bean
  @Qualifier("ajioDistPriceUpdateFactoryTemplate")
  public KafkaTemplate<String, PrecomputedData> ajioDistPriceUpdateFactoryTemplate() {
    return new KafkaTemplate<>(ajioDistPriceUpdateFactory());
  }

  @Bean
  public ProducerFactory<String, ProcessPriceDTO> processPriceImpactFactory() {
    Map<String, Object> configProps = new HashMap<>();
    configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, pricingBootstrapServers);
    configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
    configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
    return new DefaultKafkaProducerFactory<>(configProps);
  }

  @Bean
  @Qualifier("processPriceImpactFactoryTemplate")
  public KafkaTemplate<String, ProcessPriceDTO> processPriceImpactFactoryTemplate() {
    return new KafkaTemplate<>(processPriceImpactFactory());
  }

}
