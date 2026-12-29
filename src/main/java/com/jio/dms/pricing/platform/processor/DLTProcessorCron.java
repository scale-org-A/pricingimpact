package com.jio.dms.pricing.platform.processor;

import com.fynd.dms.entity.CronConfig;
import com.fynd.dms.enums.CronType;
import com.fynd.dms.model.dto.CronMeta;
import com.fynd.dms.repository.CronConfigRepository;
import com.fynd.dms.service.CronService;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.ingestor.FyndProducer;
import com.jio.dms.pricing.platform.ingestor.ProcessPriceProducer;
import com.jio.dms.pricing.platform.ingestor.RulesMetaProducer;
import com.jio.dms.pricing.platform.ingestor.dto.ProcessPriceDTO;
import com.jio.dms.pricing.platform.repository.DLTCronConfigRepository;
import com.jio.dms.pricing.platform.repository.DLTRecordRepository;
import com.jio.dms.pricing.platform.repository.model.DLTCronConfig;
import com.jio.dms.pricing.platform.repository.model.DLTRecord;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;

@Component
@Slf4j
public class DLTProcessorCron {
  private static final Logger logger = LoggerFactory.getLogger(DLTProcessorCron.class.getName());

  @Autowired private CronConfigRepository cronConfigRepository;
  @Autowired private DLTCronConfigRepository dltCronConfigRepository;
  @Autowired private DLTRecordRepository dltMessageRepository;
  @Autowired private ProcessPriceProducer processPriceProducer;
  @Autowired private FyndProducer fyndProducer;
  @Autowired private RulesMetaProducer rulesMetaProducer;

  @Value(value = "${pricing.price_processor_topic}")
  private String priceProcessorTopic;
  @Value(value = "${pricing.fynd_topic}")
  private String fyndTopic;
  @Value(value = "${pricing.rules_meta_topic}")
  private String rulesMetaTopic;
  private final Long THREE_MONTHS_AGO = System.currentTimeMillis() - (3 * CommonConstant.ONE_MONTH);

  public void process(CronService cronService) {
    CronConfig requeDLTCronConfig =
      cronConfigRepository.findByJobName(CommonConstant.REDRIVE_DLT_CRON);

    HashMap<String, CronMeta> meta = new HashMap<>();

    if (requeDLTCronConfig != null && requeDLTCronConfig.isActive()) {
      logger.atInfo()
          .log("Cron to redrive DLT messages has been enabled");
      try {
        dltMessageRepository.deleteDLTMessageByCreatedAtLessThan(THREE_MONTHS_AGO);

        List<DLTCronConfig> dltCronConfigs = dltCronConfigRepository.findByRedriveMode(true);

        for (DLTCronConfig dltCronConfig: dltCronConfigs) {
          redriveToTopic(dltCronConfig);
        }

      } catch (Exception e) {
        meta.put(
          CommonConstant.REDRIVE_DLT_CRON,
          CronMeta.builder().status("ERROR").remark("Error while redriving DLT messages")
            .build()
        );
        logger.atError()
            .log("Unexpected Exception occurred while redriving messages to source topics. Exception details are as below", e);
      }
      cronService.saveCronStatus(CronType.REDRIVE_DLT_MESSAGES, meta);
    } else {
      logger.atInfo()
          .log("Cron to redrive DLT messages has been disabled");
    }
  }

  private void redriveToTopic(DLTCronConfig dltCronConfig) {
    int pageNo = 0;
    Pageable pageable = Pageable.unpaged();

    Page<DLTRecord> page = dltMessageRepository.findByRedroveAndSourceTopicAndCreatedAtBetween(
      false,
      dltCronConfig.getTopic(),
      dltCronConfig.getAfter(),
      dltCronConfig.getBefore(),
      pageable
    );

    while (page.getContent().size() > 0) {
      int pageLimit = 1000;

      page = dltMessageRepository.findByRedroveAndSourceTopicAndCreatedAtBetween(
        false,
        dltCronConfig.getTopic(),
        dltCronConfig.getAfter(),
        dltCronConfig.getBefore(),
        pageable
      );

      List<DLTRecord> records = page.getContent();
      String currentTime = String.valueOf(System.currentTimeMillis());

      for (DLTRecord record: records) {
        if(priceProcessorTopic.equalsIgnoreCase(record.getSourceTopic())) {
          processPriceProducer.sendMessage((ProcessPriceDTO) record.getMessage(), currentTime);
        } else if (fyndTopic.equalsIgnoreCase(record.getSourceTopic())) {
          fyndProducer.sendMessage((ProcessPriceDTO) record.getMessage(), currentTime);
        } else if (rulesMetaTopic.equalsIgnoreCase(record.getSourceTopic())) {
          rulesMetaProducer.sendMessage((ProcessPriceDTO) record.getMessage(), currentTime);
        }
      }

      records.forEach(dltRecord -> dltRecord.setRedrove(true));

      dltMessageRepository.saveAll(records);

      pageable = PageRequest.of(++pageNo, pageLimit);
    }
  }
}
