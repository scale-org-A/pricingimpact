package com.jio.dms.pricing.platform.processor;

import com.fynd.dms.entity.CronConfig;
import com.fynd.dms.enums.CronType;
import com.fynd.dms.model.dto.CronMeta;
import com.fynd.dms.repository.CronConfigRepository;
import com.fynd.dms.service.CronService;
import com.jio.dms.pricing.ajio.service.RulesService;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.UUID;

@Component
@Slf4j
public class RuleProcessorCron {

  @Autowired private CronConfigRepository cronConfigRepository;

  @Autowired private RulesService rulesService;

  private static final Logger logger = LoggerFactory.getLogger(RuleProcessorCron.class.getName());

  public void process(CronService cronService) {
    MDC.put(CommonConstant.REQUEST_ID, UUID.randomUUID().toString());
    CronConfig processRulesCronConfig =
        cronConfigRepository.findByJobName(CommonConstant.DISABLE_RULES_CRON);

    HashMap<String, CronMeta> meta = new HashMap<>();
    if (processRulesCronConfig != null && processRulesCronConfig.isActive()) {
      logger.atInfo()
          .log("Cron to process expired / to be started pricing engine rules has been enabled");
      try {
        rulesService.processRulesAndRecompute();
        rulesService.processTDAndRecompute();
        meta.put(
                CommonConstant.DISABLE_RULES_CRON,
                CronMeta.builder().status("SUCCESS").remark("Rules processed successfully")
                        .build()
        );
      } catch (Exception e) {
        meta.put(
                CommonConstant.DISABLE_RULES_CRON,
                CronMeta.builder().status("ERROR").remark("Error while processing rules.")
                        .build()
        );
        logger.atError()
            .log("Unexpected Exception occurred processing expired rules / to be started rules for pricing engine", e);
      }
      cronService.saveCronStatus(CronType.CRON_PROCESS_RULES, meta);
    } else {
      logger.atInfo().log("Cron to process expired / to be started pricing engine rules has been disabled");
    }
  }
}
