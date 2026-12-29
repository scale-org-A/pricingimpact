package com.fynd.dms.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fynd.dms.entity.CronSync;
import com.fynd.dms.enums.CronType;
import com.fynd.dms.model.dto.CronMeta;
import com.fynd.dms.repository.CronSyncRepository;
import com.fynd.dms.service.CronService;
import com.jio.dms.pricing.platform.processor.DLTProcessorCron;
import com.jio.dms.pricing.platform.processor.DisableImpactSheetCron;
import com.jio.dms.pricing.platform.processor.ImpactSheetGeneratorCron;
import com.jio.dms.pricing.platform.processor.RuleProcessorCron;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.jio.dms.pricing.platform.constant.CommonConstant.*;
import static com.jio.dms.pricing.platform.constant.CommonConstant.DISABLE_IMPACT_SHEET_CRON;

@Service
@Slf4j
public class CronServiceImpl implements CronService {
    private static final Logger logger = LoggerFactory.getLogger(CronServiceImpl.class.getName());
    @Autowired
    ApplicationContext context;
    @Autowired
    private DLTProcessorCron dltProcessorCron;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private CronSyncRepository cronSyncRepository;
    @Autowired
    private RuleProcessorCron ruleProcessorCron;
    @Autowired
    private ImpactSheetGeneratorCron impactSheetGeneratorCron;
    @Autowired
    private DisableImpactSheetCron disableImpactSheetCron;

    @Override
    public void runCron(String cronValue) {
        if (cronValue == null) {
            log.warn("No environment variable found");
            return;
        }
        try {
            switch (cronValue) {
                case DISABLE_RULES_CRON -> ruleProcessorCron.process(this);
                case REDRIVE_DLT_CRON -> dltProcessorCron.process(this);
                case GENERATE_IMPACT_SHEET_CRON -> impactSheetGeneratorCron.process(this);
                case DISABLE_IMPACT_SHEET_CRON -> disableImpactSheetCron.process(this);
                //beatPlan timings needs to change in Fik
                //case CRON_BEAT_PLAN -> beatPlanningScheduler.process(this);
            }
            SpringApplication.exit(context);
        } catch (Throwable th) {
            logger.atError()
                    .addKeyValue("message", th.getMessage())
                    .log("Error in cron");
            SpringApplication.exit(context);
        }
    }

    @Override
    public void saveCronStatus(CronType cronType, Map<String, CronMeta> meta) {
        String data = null;
        try {
            data = objectMapper.writeValueAsString(meta);
        } catch (Throwable th) {
            logger.atError()
                    .addKeyValue("message", th.getMessage())
                    .log("Error in parsing meta");
        }
        CronSync cronSync = CronSync.builder().type(cronType).meta(data).build();
        cronSyncRepository.save(cronSync);
        deleteCron();
    }

    private void deleteCron() {
        try {
            LocalDateTime localDateTime = LocalDateTime.now().minusWeeks(1);
            List<CronSync> list = cronSyncRepository.findByCreatedDateLessThan(localDateTime);
            cronSyncRepository.deleteAll(list);
        } catch (Throwable th) {
            logger.atError()
                    .addKeyValue("message", th.getMessage())
                    .log("Error in deleting cron");
        }
    }

    @Override
    public void saveMeta(String key, String status, List<String> ids, HashMap<String, CronMeta> meta, String remark) {
        meta.put(key, CronMeta.builder().remark(remark).status(status).ids(ids).build());
    }
}
