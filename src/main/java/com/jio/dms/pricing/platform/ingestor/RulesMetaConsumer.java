package com.jio.dms.pricing.platform.ingestor;

import com.jio.dms.pricing.netmeds.consumer.KafkaConsumer;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.dispatcher.BaseDispatcher;
import com.jio.dms.pricing.platform.enums.Tenant;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.ingestor.dto.ProcessPriceDTO;
import com.jio.dms.pricing.platform.model.SearchDTO;
import com.jio.dms.pricing.platform.repository.DLTRecordRepository;
import com.jio.dms.pricing.platform.repository.JioCodePriceComputationLogRepository;
import com.jio.dms.pricing.platform.repository.PrecomputedDataRepository;
import com.jio.dms.pricing.platform.repository.dto.SellingPriceDTO;
import com.jio.dms.pricing.platform.repository.model.DLTRecord;
import com.jio.dms.pricing.platform.repository.model.JioCodePriceComputationLog;
import com.jio.dms.pricing.platform.repository.model.PrecomputedData;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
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

import java.util.Optional;
import java.util.UUID;

@Component
@Slf4j
@ConditionalOnProperty(value = "pricing.kafka.enable", havingValue = "true")
public class RulesMetaConsumer implements KafkaConsumer<Message> {

  private static final Logger logger = LoggerFactory.getLogger(RulesMetaConsumer.class.getName());
  @Autowired
  private BaseDispatcher<SearchDTO, Boolean> ajioFyndSearchDispatcher;
  @Autowired
  private KafkaListenerEndpointRegistry registry;
  @Autowired
  private PrecomputedDataRepository precomputedDataRepository;
  @Autowired
  private JioCodePriceComputationLogRepository computationLogRepository;
  @Autowired
  private DLTRecordRepository dltRecordRepository;

  @Value(value = "${pricing.rules_meta_topic}")
  private String rulesMetaTopic;

  @Override
  @KafkaListener(
    id = Constants.RULES_META_CONSUMER,
    topics = "${pricing.rules_meta_topic}",
    groupId = "${pricing.rules_meta_group}",
    containerFactory = "rulesMetaContainerFactory"
  )
  @RetryableTopic(
    attempts = "3",
    numPartitions = "${pricing.rules_meta_topic_partitions}",
    backoff = @Backoff(value = 3000L),
    kafkaTemplate = "rulesMetaFactoryTemplate",
    include = {OperationFailedException.class}
  )
  public void consume(Message message) throws OperationFailedException {
    Object requestID = message.getHeaders().get(CommonConstant.REQUEST_ID);
    if (requestID == null) {
      MDC.put(CommonConstant.REQUEST_ID, UUID.randomUUID().toString());
    } else {
      MDC.put(CommonConstant.REQUEST_ID, requestID.toString());
    }
    logger.atInfo()
      .addKeyValue("payload", message)
      .log("Consuming rules meta data with message");
    ProcessPriceDTO data = (ProcessPriceDTO) message.getPayload();
    try {
      Optional<PrecomputedData> optionalPrecomputedData = precomputedDataRepository.findFirstByJioCodeAndTenant(data.getJioCode(), Tenant.valueOf(data.getTenant()));
      if (optionalPrecomputedData.isPresent()) {
        PrecomputedData precomputedData = optionalPrecomputedData.get();
        if (precomputedData.getData() != null && precomputedData.getData().getSellingPrices() != null) {
          for (SellingPriceDTO dto : precomputedData.getData().getSellingPrices()) {
            if (dto.getAppliedRules() != null) {
              String ruleId = dto.getAppliedRules().stream().toList().get(0);
              JioCodePriceComputationLog logbuilder = JioCodePriceComputationLog.builder().jioCode(data.getJioCode())
                .ruleId(ruleId)
                .packJioCode(dto.getPackJioCode())
                .mUpDown(dto.getMarkUpMarkDown())
                .userGroup(dto.getUserGroup())
                .revisedWSP(dto.getRevisedWsp())
                .tradeDiscount(dto.getTradeDiscount())
                .createdAt(System.currentTimeMillis())
                .build();
              computationLogRepository.save(logbuilder);
              logger.atInfo().log("Consuming rules meta data saved for retailer");
            }
          }
        }
//				// for distributors
//				if(precomputedData.getData()!= null && precomputedData.getData().getDistPrices() != null){
//					for(DistSellingPriceDTO dto : precomputedData.getData().getDistPrices()){
//						if(dto.getAppliedRules()!=null) {
//							JioCodePriceComputationLog logbuilder = JioCodePriceComputationLog.builder().jioCode(data.getJioCode())
//								.ruleId(dto.getAppliedRules().stream().findFirst().get())
//								.packJioCode(dto.getPackJioCode())
//								.distMarginPrice(dto.getDistMarginPrice())
//								.userGroup(dto.getUserGroup())
//								.merchantCohort(dto.getMerchantCohort())
//								.finalDistMargin(dto.getFinalDistMargin())
//								.addScheme(dto.getAddScheme())
//								.landingPrice(dto.getLandingPrice())
//								.priceWoGst(dto.getPriceWoGst())
//								.retailerMargin(dto.getRetailerMargin())
//								.rlpWoGst(dto.getRlpWoGst())
//								.createdAt(System.currentTimeMillis())
//								.build();
//							computationLogRepository.save(logbuilder);
//							log.info("Consuming rules meta data saved for distributor");
//						}
//					}
//				}

      }
      logger.atInfo()
        .addKeyValue("payload", message)
        .log("RULES META ACKNOWLEDGEMENT: for message");


    } catch (Exception e) {
      logger.atError()
        .addKeyValue("payload", data)
        .log("Error while consuming rules meta for data", e);
      throw new OperationFailedException("Error while consuming data for fynd push for data: " + data);
    }
  }

  @DltHandler
  public void dlt(Message message, @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
    logger.atError()
      .addKeyValue("topic", topic)
      .addKeyValue("payload", message)
      .log("Event from topic is dead lettered - event");
    dltRecordRepository.save(
      DLTRecord.builder()
        .message(message.getPayload())
        .createdAt(System.currentTimeMillis())
        .redrove(false)
        .sourceTopic(rulesMetaTopic)
        .build()
    );
  }

  @Override
  public void run() {
    this.registry.getListenerContainer(Constants.RULES_META_CONSUMER).start();
  }
}

