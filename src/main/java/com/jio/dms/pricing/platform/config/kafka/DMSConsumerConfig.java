package com.jio.dms.pricing.platform.config.kafka;

import com.fynd.dms.constants.AppLaunchMode;
import com.jio.dms.pricing.ajio.model.VMSDataDTO;
import com.jio.dms.pricing.platform.ingestor.Constants;
import com.jio.dms.pricing.platform.ingestor.dto.ProcessPriceDTO;
import com.jio.dms.pricing.platform.util.PricingEnv;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.HashMap;
import java.util.Map;
@EnableKafka
@Configuration
@ConditionalOnProperty(value="pricing.kafka.enable", havingValue = "true")
public class DMSConsumerConfig {
	@Value("${pricing.kafka.bootstrap_servers}")
	private String pricingBootstrapServers;

	@Value("${pricing.price_processor_group}")
	private String priceProcessorGroupId;

	@Value("${pricing.fynd_group}")
	private String fyndGroupId;

	@Value("${pricing.hybris_price_group}")
	private String hybrisPriceGroupId;

	@Value("${pricing.rules_meta_group}")
	private String rulesMetaGroupId;

	@Value("${pricing.ajio_dist_cohort_group}")
	private String ajioDistCohortGroupId;

	@Value("${pricing.kafka.auto_startup}")
	private boolean autoStartup;

	@Value("${pricing.price_impact_processor_group}")
	private String priceImpactProcessorGroupId;

	@Autowired
	private PricingEnv pricingEnv;

	private boolean shouldStart(String consumerType) {
		if (pricingEnv.isDev()) {
			return autoStartup;
		}

		String launchMode = System.getenv("MODE");

		String type = System.getenv("CONSUMER_TYPE");
		boolean isConsumer = AppLaunchMode.CONSUMER.name().equalsIgnoreCase(launchMode);
		return isConsumer && Constants.CONSUMERS.contains(consumerType) && consumerType.equalsIgnoreCase(type);
	}

	@Bean
	public ConsumerFactory<String, ProcessPriceDTO> consumerFactory() {
		Map<String, Object> props = new HashMap<>();
		props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, pricingBootstrapServers);
		props.put(ConsumerConfig.GROUP_ID_CONFIG, priceProcessorGroupId);
		props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
		props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
		props.put(ErrorHandlingDeserializer.KEY_DESERIALIZER_CLASS, StringDeserializer.class);
		props.put(JsonDeserializer.KEY_DEFAULT_TYPE, String.class);
		props.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JsonDeserializer.class.getName());
		props.put(JsonDeserializer.VALUE_DEFAULT_TYPE, ProcessPriceDTO.class);
		props.put(JsonDeserializer.TRUSTED_PACKAGES, "*");
		props.put(ConsumerConfig.MAX_POLL_INTERVAL_MS_CONFIG, 1800000);
		return new DefaultKafkaConsumerFactory<>(props);
	}

	@Bean
	public ConcurrentKafkaListenerContainerFactory<String, ProcessPriceDTO> processPriceContainerFactory() {
		ConcurrentKafkaListenerContainerFactory<String, ProcessPriceDTO> factory = new ConcurrentKafkaListenerContainerFactory<>();
		factory.setConsumerFactory(consumerFactory());
		factory.setAutoStartup(shouldStart(Constants.PROCESS_PRICE_CONSUMER));
		return factory;
	}

	@Bean
	public ConsumerFactory<String, String> fyndConsumerFactory() {
		Map<String, Object> props = new HashMap<>();
		props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, pricingBootstrapServers);
		props.put(ConsumerConfig.GROUP_ID_CONFIG, fyndGroupId);
		props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
		props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
		props.put(ErrorHandlingDeserializer.KEY_DESERIALIZER_CLASS, StringDeserializer.class);
		props.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JsonDeserializer.class.getName());
		props.put(JsonDeserializer.VALUE_DEFAULT_TYPE, ProcessPriceDTO.class);
		props.put(JsonDeserializer.TRUSTED_PACKAGES, "*");
		props.put(ConsumerConfig.MAX_POLL_INTERVAL_MS_CONFIG, 1800000);
		props.put(ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG, 5000);
		return new DefaultKafkaConsumerFactory<>(props);
	}

	@Bean
	public ConcurrentKafkaListenerContainerFactory<String, String> fyndContainerFactory() {
		ConcurrentKafkaListenerContainerFactory<String, String> factory = new ConcurrentKafkaListenerContainerFactory<>();
		factory.setConsumerFactory(fyndConsumerFactory());
		factory.setAutoStartup(shouldStart(Constants.FYND_CONSUMER));
		return factory;
	}

	@Bean
	public ConsumerFactory<String, String> rulesMetaConsumerFactory() {
		Map<String, Object> props = new HashMap<>();
		props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, pricingBootstrapServers);
		props.put(ConsumerConfig.GROUP_ID_CONFIG, rulesMetaGroupId);
		props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
		props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
		props.put(ErrorHandlingDeserializer.KEY_DESERIALIZER_CLASS, StringDeserializer.class);
		props.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JsonDeserializer.class.getName());
		props.put(JsonDeserializer.VALUE_DEFAULT_TYPE, ProcessPriceDTO.class);
		props.put(JsonDeserializer.TRUSTED_PACKAGES, "*");
		props.put(ConsumerConfig.MAX_POLL_INTERVAL_MS_CONFIG, 1800000);
		return new DefaultKafkaConsumerFactory<>(props);
	}

	@Bean
	public ConcurrentKafkaListenerContainerFactory<String, String> rulesMetaContainerFactory() {
		ConcurrentKafkaListenerContainerFactory<String, String> factory = new ConcurrentKafkaListenerContainerFactory<>();
		factory.setConsumerFactory(rulesMetaConsumerFactory());
		factory.setAutoStartup(shouldStart(Constants.RULES_META_CONSUMER));
		return factory;
	}

	@Bean
	public ConsumerFactory<String, String> hybrisPriceConsumerFactory() {
		Map<String, Object> props = new HashMap<>();
		props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, pricingBootstrapServers);
		props.put(ConsumerConfig.GROUP_ID_CONFIG, hybrisPriceGroupId);
		props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
		props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
		props.put(ErrorHandlingDeserializer.KEY_DESERIALIZER_CLASS, StringDeserializer.class);
		props.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JsonDeserializer.class.getName());
		props.put(JsonDeserializer.VALUE_DEFAULT_TYPE, VMSDataDTO.class);
		props.put(JsonDeserializer.TRUSTED_PACKAGES, "*");
		props.put(ConsumerConfig.MAX_POLL_INTERVAL_MS_CONFIG, 1800000);
		return new DefaultKafkaConsumerFactory<>(props);
	}
	@Bean
	public ConcurrentKafkaListenerContainerFactory<String, String> hybrisPriceContainerFactory() {
		ConcurrentKafkaListenerContainerFactory<String, String> factory = new ConcurrentKafkaListenerContainerFactory<>();
		factory.setConsumerFactory(hybrisPriceConsumerFactory());
		factory.setAutoStartup(shouldStart(Constants.HYBRIS_PRICE_CONSUMER));
		return factory;
	}

	@Bean
	public ConsumerFactory<String, String> ajioDistCohortConsumerFactory() {
		Map<String, Object> props = new HashMap<>();
		props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, pricingBootstrapServers);
		props.put(ConsumerConfig.GROUP_ID_CONFIG, ajioDistCohortGroupId);
		props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
		props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
		props.put(ErrorHandlingDeserializer.KEY_DESERIALIZER_CLASS, StringDeserializer.class);
		props.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JsonDeserializer.class.getName());
		props.put(JsonDeserializer.VALUE_DEFAULT_TYPE, VMSDataDTO.class);
		props.put(JsonDeserializer.TRUSTED_PACKAGES, "*");
		props.put(ConsumerConfig.MAX_POLL_INTERVAL_MS_CONFIG, 1800000);
		return new DefaultKafkaConsumerFactory<>(props);
	}
	@Bean
	public ConcurrentKafkaListenerContainerFactory<String, String> ajioDistCohortContainerFactory() {
		ConcurrentKafkaListenerContainerFactory<String, String> factory = new ConcurrentKafkaListenerContainerFactory<>();
		factory.setConsumerFactory(ajioDistCohortConsumerFactory());
		factory.setAutoStartup(shouldStart(Constants.AJIO_DIST_COHORT_CONSUMER));
		return factory;
	}

	@Bean
	public ConsumerFactory<String, ProcessPriceDTO> processPriceImpactConsumerFactory() {
		Map<String, Object> props = new HashMap<>();
		props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, pricingBootstrapServers);
		props.put(ConsumerConfig.GROUP_ID_CONFIG, priceImpactProcessorGroupId);
		props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
		props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
		props.put(ErrorHandlingDeserializer.KEY_DESERIALIZER_CLASS, StringDeserializer.class);
		props.put(JsonDeserializer.KEY_DEFAULT_TYPE, String.class);
		props.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JsonDeserializer.class.getName());
		props.put(JsonDeserializer.VALUE_DEFAULT_TYPE, ProcessPriceDTO.class);
		props.put(JsonDeserializer.TRUSTED_PACKAGES, "*");
		props.put(ConsumerConfig.MAX_POLL_INTERVAL_MS_CONFIG, 1800000);
		return new DefaultKafkaConsumerFactory<>(props);
	}
	@Bean
	public ConcurrentKafkaListenerContainerFactory<String, ProcessPriceDTO> processPriceImpactContainerFactory() {
		ConcurrentKafkaListenerContainerFactory<String, ProcessPriceDTO> factory = new ConcurrentKafkaListenerContainerFactory<>();
		factory.setConsumerFactory(processPriceImpactConsumerFactory());
		factory.setAutoStartup(shouldStart(Constants.PROCESS_IMPACT_PRICE_CONSUMER));
		return factory;
	}
}
