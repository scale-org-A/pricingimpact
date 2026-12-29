package com.jio.dms.pricing.platform.processor;

import com.fynd.dms.entity.CronConfig;
import com.fynd.dms.enums.CronType;
import com.fynd.dms.model.dto.CronMeta;
import com.fynd.dms.repository.CronConfigRepository;
import com.fynd.dms.service.CronService;
import com.jio.dms.pricing.ajio.service.impl.AjioB2BImpactGenerationServiceImpl;
import com.jio.dms.pricing.ajio.service.impl.AjioDistImpactGenerationServiceImpl;
import com.jio.dms.pricing.ajio.service.importer.AjioDistImpactRuleImportHandler;
import com.jio.dms.pricing.ajio.service.importer.AjioImpactRuleImportHandler;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.enums.FileProcessingStatus;
import com.jio.dms.pricing.platform.repository.FileDataRequestLogRepository;
import com.jio.dms.pricing.platform.repository.ImpactPrecomputedDataRepository;
import com.jio.dms.pricing.platform.repository.ImpactSheetPartialCompletionInfoRepository;
import com.jio.dms.pricing.platform.repository.model.FileDataRequestLog;
import com.jio.dms.pricing.platform.repository.model.ImpactPrecomputedData;
import com.jio.dms.pricing.platform.repository.model.ImpactSheetPartialCompletionInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component @Slf4j @RequiredArgsConstructor public class ImpactSheetGeneratorCron {
    private final CronConfigRepository cronConfigRepository;
    private final FileDataRequestLogRepository fileDataRequestLogRepository;
    private final AjioDistImpactGenerationServiceImpl distImpactGenerationService;
    private final AjioB2BImpactGenerationServiceImpl b2bImpactGenerationService;
    private final ImpactSheetPartialCompletionInfoRepository impactSheetPartialCompletionInfoRepository;
    private final ImpactPrecomputedDataRepository impactPrecomputedDataRepository;
    private final AjioDistImpactRuleImportHandler ajioDistImpactRuleImportHandler;
    private final AjioImpactRuleImportHandler ajioImpactRuleImportHandler;
    private static final Logger logger = LoggerFactory.getLogger(ImpactSheetGeneratorCron.class.getName());

    public void process(CronService cronService) {
        MDC.put(CommonConstant.REQUEST_ID, UUID.randomUUID().toString());
        CronConfig processRulesCronConfig = cronConfigRepository.findByJobName(CommonConstant.GENERATE_IMPACT_SHEET_CRON);

        HashMap<String, CronMeta> meta = new HashMap<>();
        if (processRulesCronConfig != null && processRulesCronConfig.isActive()) {
            logger.atInfo().log("cron to generate impact sheet has been enabled");
            try {
                List<FileDataRequestLog> fdrls = fileDataRequestLogRepository.findByStatus(FileProcessingStatus.IMPACT_PROCESSING);
                fdrls.forEach(fdrl -> {
                    if (CommonConstant.AJIO_B2B.equalsIgnoreCase(fdrl.getTenant())) {
                        if (b2bImpactGenerationService.isComputionComplete(fdrl.getShortCode())) {
                            try {
                                b2bImpactGenerationService.generateReport(fdrl.getShortCode(), fdrl, null);
                                fdrl.setStatus(FileProcessingStatus.IMPACT_PROCESSING_COMPLETE);
                                fileDataRequestLogRepository.save(fdrl);
                            } catch (Exception e) {
                                logger.atError().log("Error while generating report " + e);
                                throw new RuntimeException(e);
                            }
                        } else {
                            processPartialSheetCompletion(fdrl);
                        }
                    } else if (CommonConstant.AJIO_DIST.equalsIgnoreCase(fdrl.getTenant())) {
                        if (distImpactGenerationService.isComputionComplete(fdrl.getShortCode())) {
                            try {
                                distImpactGenerationService.generateReport(fdrl.getShortCode(), fdrl, null);
                                fdrl.setStatus(FileProcessingStatus.IMPACT_PROCESSING_COMPLETE);
                                fileDataRequestLogRepository.save(fdrl);
                            } catch (Exception e) {
                                logger.atError().log("Error while generating report " + e);
                                throw new RuntimeException(e);
                            }
                        } else {
                            processPartialSheetCompletion(fdrl);
                        }
                    }
                });
                meta.put(CommonConstant.GENERATE_IMPACT_SHEET_CRON, CronMeta.builder().status("SUCCESS").remark("impact sheet generated successfully").build());
            } catch (Exception e) {
                meta.put(CommonConstant.GENERATE_IMPACT_SHEET_CRON, CronMeta.builder().status("ERROR").remark("error while generating impact sheet").build());
                logger.atError().log("Unexpected Exception occurred during generation of impact sheet for pricing engine", e);
            }
            cronService.saveCronStatus(CronType.GENERATE_IMPACT_SHEET_CRON, meta);
        } else {
            logger.atInfo().log("cron to generate impact sheet has been disabled");
        }
    }

    private void processPartialSheetCompletion(FileDataRequestLog fdrl) {
        Optional<ImpactSheetPartialCompletionInfo> impactSheetPartialCompletionInfoOptional = impactSheetPartialCompletionInfoRepository.findBySheetIdAndTenant(fdrl.getShortCode(), fdrl.getTenant());
        if (impactSheetPartialCompletionInfoOptional.isEmpty()) {
            String missingJioCodesStr = getMissingJioCodeString(fdrl);
            persistInDB(fdrl, missingJioCodesStr, FileProcessingStatus.IMPACT_PROCESSING);
        } else {
            ImpactSheetPartialCompletionInfo impactSheetPartialCompletionInfo = impactSheetPartialCompletionInfoOptional.get();
            Instant creationDate = Instant.ofEpochMilli(impactSheetPartialCompletionInfo.getCreatedDate());
            Duration duration = Duration.between(creationDate, Instant.now());
            if (duration.toMinutes() >= 30) {
                String missingJioCodesStr = getMissingJioCodeString(fdrl);
                impactSheetPartialCompletionInfo.setStatus(FileProcessingStatus.IMPACT_PROCESSING_COMPLETE);
                impactSheetPartialCompletionInfo.setErrorJioCodes(missingJioCodesStr);
                impactSheetPartialCompletionInfoRepository.save(impactSheetPartialCompletionInfo);

                if (CommonConstant.AJIO_B2B.equalsIgnoreCase(fdrl.getTenant())) {
                    try {
                        b2bImpactGenerationService.generateReport(fdrl.getShortCode(), fdrl, missingJioCodesStr);
                        fdrl.setStatus(FileProcessingStatus.IMPACT_PROCESSING_COMPLETE);
                        fileDataRequestLogRepository.save(fdrl);
                    } catch (Exception e) {
                        logger.atError().log("Error while generating partial report " + e);
                        throw new RuntimeException(e);
                    }
                } else if (CommonConstant.AJIO_DIST.equalsIgnoreCase(fdrl.getTenant())) {

                    try {
                        distImpactGenerationService.generateReport(fdrl.getShortCode(), fdrl, missingJioCodesStr);
                        fdrl.setStatus(FileProcessingStatus.IMPACT_PROCESSING_COMPLETE);
                        fileDataRequestLogRepository.save(fdrl);
                    } catch (Exception e) {
                        logger.atError().log("Error while generating partial report " + e);
                        throw new RuntimeException(e);
                    }
                }
            }
        }
    }

    private String getMissingJioCodeString(FileDataRequestLog fdrl) {
        List<ImpactPrecomputedData> jioCodesThatAreImpacted = impactPrecomputedDataRepository.findBySheetId(fdrl.getShortCode());
        List<String> impactedJioCodes = jioCodesThatAreImpacted.stream().map(ImpactPrecomputedData::getJioCode).collect(Collectors.toList());
        Set<String> expectedAffectedJioCodes = getExpectedAffectedJioCodes(fdrl);
        Set<String> missingJioCodes = getMissingJioCodes(expectedAffectedJioCodes, impactedJioCodes);
        return String.join(",", missingJioCodes);
    }

    private Set<String> getExpectedAffectedJioCodes(FileDataRequestLog fdrl) {
        Set<String> expectedAffectedJioCodes = null;
        if (CommonConstant.AJIO_B2B.equalsIgnoreCase(fdrl.getTenant())) {
            expectedAffectedJioCodes = ajioImpactRuleImportHandler.getAffectedJioCodes(fdrl);
        } else if (CommonConstant.AJIO_DIST.equalsIgnoreCase(fdrl.getTenant())) {
            expectedAffectedJioCodes = ajioDistImpactRuleImportHandler.getExpectedAffectedJioCodes(fdrl);

        }
        return expectedAffectedJioCodes;
    }

    private Set<String> getMissingJioCodes(Set<String> expectedAffectedJioCodes, List<String> impactedJioCodes) {
        Set<String> impactedJioCodeSet = new HashSet<>(impactedJioCodes);
        return expectedAffectedJioCodes.stream()
                .filter(code -> !impactedJioCodeSet.contains(code))
                .collect(Collectors.toSet());
    }

    private void persistInDB(FileDataRequestLog fdrl, String missingJioCodesStr, FileProcessingStatus status) {
        ImpactSheetPartialCompletionInfo impactSheetPartialCompletionInfo = ImpactSheetPartialCompletionInfo.builder()
                .sheetId(fdrl.getShortCode())
                .tenant(fdrl.getTenant())
                .status(status)
                .errorJioCodes(missingJioCodesStr)
                .build();
        impactSheetPartialCompletionInfoRepository.save(impactSheetPartialCompletionInfo);
    }
}
