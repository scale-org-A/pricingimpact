package com.jio.dms.pricing.platform.processor;

import com.fynd.dms.entity.CronConfig;
import com.fynd.dms.enums.CronType;
import com.fynd.dms.model.dto.CronMeta;
import com.fynd.dms.repository.CronConfigRepository;
import com.fynd.dms.service.impl.CronServiceImpl;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.enums.FileProcessingStatus;
import com.jio.dms.pricing.platform.repository.FileDataRequestLogRepository;
import com.jio.dms.pricing.platform.repository.model.FileDataRequestLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;

@Component @Slf4j public class DisableImpactSheetCron {
    @Autowired private FileDataRequestLogRepository fileDataRequestLogRepository;
    @Autowired private CronConfigRepository cronConfigRepository;

    public void process(CronServiceImpl cronService) {
        CronConfig disableImpactSheetCronConfig = cronConfigRepository.findByJobName(CommonConstant.DISABLE_IMPACT_SHEET_CRON);

        HashMap<String, CronMeta> meta = new HashMap<>();

        if (disableImpactSheetCronConfig != null && disableImpactSheetCronConfig.isActive()) {
            log.info("Cron to disable impact sheet has been enabled");
            try {
                long expiryTime = Instant.now().minusSeconds(3 * 60 * 60).toEpochMilli();
                List<FileDataRequestLog> fileDataRequestLogList = fileDataRequestLogRepository.findByStatusAndLastModifiedDateLessThanEqual(FileProcessingStatus.IMPACT_PROCESSING_COMPLETE, expiryTime);
                fileDataRequestLogList.forEach(fileDataRequestLog -> fileDataRequestLog.setStatus(FileProcessingStatus.IMPACT_SHEET_EXPIRED));
                fileDataRequestLogRepository.saveAll(fileDataRequestLogList);
                meta.put(CommonConstant.DISABLE_IMPACT_SHEET_CRON, CronMeta.builder().status("SUCCESS").remark("impact sheet disabled successfully").build());
            } catch (Exception e) {
                meta.put(CommonConstant.DISABLE_IMPACT_SHEET_CRON, CronMeta.builder().status("ERROR").remark("error while disabling impact sheet").build());
                log.error("Unexpected Exception occurred during disabling of impact sheet for pricing engine", e);
            }
            cronService.saveCronStatus(CronType.DISABLE_IMPACT_SHEET_CRON, meta);

        } else {
            log.info("Cron to disable impact sheet has been disabled");
        }
    }
}
