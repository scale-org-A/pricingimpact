package com.jio.dms.pricing.platform.service.impl;

import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.enums.ExcelFileExtension;
import com.jio.dms.pricing.platform.enums.FileUploadType;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.importOrchestrator.OrchestratorImportFactory;
import com.jio.dms.pricing.platform.model.FileUploadRequestDTO;
import com.jio.dms.pricing.platform.service.FileUploadService;
import com.jio.dms.pricing.platform.util.CommonUtil;
import com.jio.dms.pricing.platform.util.ExcelValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service public class FileUploadServiceImpl<A extends MultipartFile, B extends FileUploadType, C extends FileUploadRequestDTO> implements FileUploadService<A, B, C> {
    private static final Logger logger = LoggerFactory.getLogger(FileUploadServiceImpl.class.getName());
    @Autowired
    private OrchestratorImportFactory orchestratorImportFactory;

    @Override
    public void uploadFile(String requestedBy, MultipartFile file, FileUploadType type, FileUploadRequestDTO req) throws IllegalArgumentException, OperationFailedException {
        logger.atInfo().log("INSIDE FILE UPLOAD SERVICE IMPL");
        if (file == null || type == null) {
            throw new IllegalArgumentException("File and file type are required");
        }
        try {
            ExcelFileExtension excelExtension = CommonUtil.getExcelFileType(file);
            if (excelExtension == null)
                throw new OperationFailedException("The excel type is invalid. It should either be XLS or XLSX. The excel type received was " + excelExtension);

            ExcelValidationUtil.validateUploadedExcel(file);

            if (req.getTenant().equalsIgnoreCase(CommonConstant.AJIO_B2B)) {
                if (type.equals(FileUploadType.RULES_UPLOAD)) {
                    logger.atInfo().log("INSIDE AJIO ORCHESTRATOR");
                    orchestratorImportFactory.getOrchestratorInstance("AjioRuleImportHandler").uploadFile(requestedBy, file, excelExtension);
                } else if (type.equals(FileUploadType.B2B_RULES_IMPACT_UPLOAD)) {
                    orchestratorImportFactory.getOrchestratorInstance("AjioImpactRuleImportHandler").uploadFile(requestedBy, file, excelExtension);
                }
            } else if (req.getTenant().equalsIgnoreCase(CommonConstant.AJIO_DIST)) {
                if (type.equals(FileUploadType.DISTRIBUTOR_RULES_UPLOAD)) {
                    orchestratorImportFactory.getOrchestratorInstance("AjioDistRuleImportHandler").uploadFile(requestedBy, file, excelExtension);
                } else if (type.equals(FileUploadType.DISTRIBUTOR_RULES_IMPACT_UPLOAD)) {
                    orchestratorImportFactory.getOrchestratorInstance("AjioDistImpactRuleImportHandler").uploadFile(requestedBy, file, excelExtension);
                }
            } else if (req.getTenant().equalsIgnoreCase(CommonConstant.NETMEDS) && type.equals(FileUploadType.RULES_UPLOAD))
                orchestratorImportFactory.getOrchestratorInstance("NetmedsRuleImportHandler").uploadFile(requestedBy, file, excelExtension);

        } catch (IllegalArgumentException | OperationFailedException oe) {
            throw oe;
        } catch (Exception e) {
            logger.atError().log("Unable to import data", e);
            throw new OperationFailedException("Unable to import data", e);
        }
    }
}
