package com.fynd.dms;

import com.jio.dms.pricing.netmeds.consumer.KafkaConsumer;
import com.jio.dms.pricing.platform.ingestor.*;
import com.jio.dms.pricing.platform.util.CommonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DmsApplicationConsumer implements CommandLineRunner {
  @Autowired
  private FyndConsumer fyndConsumer;
  @Autowired
  private ProcessPriceConsumer processPriceConsumer;
  @Autowired
  private RulesMetaConsumer rulesMetaConsumer;
  @Autowired
  private HybrisPriceConsumer hybrisPriceConsumer;
  @Autowired
  private ProcessPriceProducer processPriceProducer;
  @Autowired
  private AjioDistCohortConsumer ajioDistCohortConsumer;
  @Autowired
  private ProcessImpactPriceConsumer processImpactPriceConsumer;


  @Override
  public void run(String[] args) {
    String consumerType = System.getenv("CONSUMER_TYPE");

    if (CommonUtil.isNullOrBlank(consumerType)) return;

    KafkaConsumer kafkaConsumer = getConsumer(consumerType);
    kafkaConsumer.run();
  }

  private KafkaConsumer getConsumer(String consumerType) {
    return switch (consumerType) {
      case Constants.FYND_CONSUMER -> fyndConsumer;
      case Constants.PROCESS_PRICE_CONSUMER -> processPriceConsumer;
      case Constants.RULES_META_CONSUMER -> rulesMetaConsumer;
      case Constants.HYBRIS_PRICE_CONSUMER -> hybrisPriceConsumer;
      case Constants.AJIO_DIST_COHORT_CONSUMER -> ajioDistCohortConsumer;
      case Constants.PROCESS_IMPACT_PRICE_CONSUMER -> processImpactPriceConsumer;
      default -> throw new IllegalArgumentException("Invalid consumer type: " + consumerType);
    };
  }
}
