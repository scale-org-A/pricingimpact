package com.jio.dms.pricing.platform.ingestor;

import com.jio.dms.pricing.ajio.ingestor.webhook.AjioPriceDataConsumer;
import com.jio.dms.pricing.ajio.model.AjioPricingDTO;
import com.jio.dms.pricing.ajio.model.VMSDataDTO;
import com.jio.dms.pricing.ajio.model.VMSPricingDTO;
import com.jio.dms.pricing.netmeds.consumer.KafkaConsumer;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.ingestor.dto.HybrisAckDTO;
import com.jio.dms.pricing.platform.orchestrator.OrchestratorFactory;
import com.jio.dms.pricing.platform.repository.DLTRecordRepository;
import com.jio.dms.pricing.platform.repository.TenantDataConfigurationRepository;
import com.jio.dms.pricing.platform.repository.model.DLTRecord;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@ConditionalOnProperty(value = "pricing.kafka.enable", havingValue = "true")
public class HybrisPriceConsumer implements KafkaConsumer<Message> {
  private static final Logger logger = LoggerFactory.getLogger(HybrisPriceConsumer.class.getName());
  @Value("${instance.orchestrator.AJIO_B2B}")
  String orchestrator;
  @Autowired
  private AjioPriceDataConsumer ajioPriceDataConsumer;
  @Autowired
  private KafkaListenerEndpointRegistry registry;
  @Autowired
  private TenantDataConfigurationRepository tenantDataConfigurationRepository;
  @Autowired
  private OrchestratorFactory<AjioPricingDTO, Boolean> orchestratorFactory;
  @Autowired
  private DLTRecordRepository dltRecordRepository;
  @Autowired
  private HybrisAckProducer hybrisAckProducer;
  @Value(value = "${pricing.hybris_price_topic}")
  private String hybrisPriceTopic;

  @KafkaListener(id = Constants.HYBRIS_PRICE_CONSUMER, topics = "${pricing.hybris_price_topic}", groupId = "${pricing.hybris_price_group}", containerFactory = "hybrisPriceContainerFactory")
  @RetryableTopic(attempts = "3", numPartitions = "${pricing.hybris_price_topic_partitions}", backoff = @Backoff(value = 3000L), kafkaTemplate = "hybrisPriceFactoryTemplate", include = {
    OperationFailedException.class})
  public void consume(Message message) throws OperationFailedException {
    logger.atInfo().addKeyValue("message", message)
      .log("Consuming migration data with message");
    VMSDataDTO data = (VMSDataDTO) message.getPayload();
    try {
      if (tenantDataConfigurationRepository.findFirstByTenantAndInMigrationPeriod(CommonConstant.AJIO_B2B, true)
        .isPresent()) {
        VMSPricingDTO vmsPricingDTO = data.getPrice();
        AjioPricingDTO ajioPricingDTO = AjioPricingDTO.builder().vmsPricingDTO(vmsPricingDTO).build();
        orchestratorFactory.getOrchestratorInstance(orchestrator).mediate(ajioPricingDTO);
        // success ack
        hybrisAckProducer.sendMessage(
          HybrisAckDTO.builder().header(vmsPricingDTO.getListingPriceInfo().getHeader())
            .body(HybrisAckDTO.ListingBody.builder()
              .jioCode(vmsPricingDTO.getListingPriceInfo().getBody().getInventory().getJiooCode())
              .status("SUCCESS").build())
            .build(),
          String.valueOf(System.currentTimeMillis()));
        logger.atInfo()
          .addKeyValue("message", message)
          .log("Acknowledgement given: Consumed migration data with message");
      } else {

        // error ack
        hybrisAckProducer.sendMessage(
          HybrisAckDTO.builder().header(data.getPrice().getListingPriceInfo().getHeader())
            .body(HybrisAckDTO.ListingBody.builder()
              .jioCode(data.getPrice().getListingPriceInfo().getBody().getInventory().getJiooCode())
              .message("Tenant not in migration period").status("ERROR").build())
            .build(),
          String.valueOf(System.currentTimeMillis()));
        logger.atError()
          .addKeyValue("message", message)
          .log("Tenant not in migration period for message");
      }
    } catch (Exception e) {
      // error ack
      hybrisAckProducer.sendMessage(
        HybrisAckDTO.builder().header(data.getPrice().getListingPriceInfo().getHeader())
          .body(HybrisAckDTO.ListingBody.builder()
            .jioCode(data.getPrice().getListingPriceInfo().getBody().getInventory().getJiooCode())
            .message(e.getMessage()).status("ERROR").build())
          .build(),
        String.valueOf(System.currentTimeMillis()));

      logger.atError().addKeyValue("feed", data.getPrice())
        .log("Feed invalid and rejected", e);
      throw new OperationFailedException("Error while consuming data from hybris price topic: " + data);
    }
  }

  @DltHandler
  public void dlt(Message message, @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
    logger.atError()
      .addKeyValue("topic", topic)
      .addKeyValue("data", message)
      .log("Event from topic is dead lettered");
    dltRecordRepository.save(
      DLTRecord.builder()
        .message(message.getPayload())
        .createdAt(System.currentTimeMillis())
        .redrove(false)
        .sourceTopic(hybrisPriceTopic)
        .build());
  }

  @Override
  public void run() {
    this.registry.getListenerContainer(Constants.HYBRIS_PRICE_CONSUMER).start();
  }
}
