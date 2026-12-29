package com.jio.dms.pricing.platform.service.impl;

import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.enums.ExcelFileExtension;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.model.FileConfigRequestDTO;
import com.jio.dms.pricing.platform.repository.TenantFileConfigRepository;
import com.jio.dms.pricing.platform.repository.model.TenantFileConfigurations;
import com.jio.dms.pricing.platform.service.FyndFdkServiceFactory;
import com.jio.dms.pricing.platform.service.TenantFileConfigService;
import com.jio.dms.pricing.platform.util.CommonUtil;
import com.jio.dms.pricing.platform.util.ExcelValidationUtil;
import com.sdk.common.model.FDKException;
import com.sdk.common.model.FDKServerResponseError;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

import static com.fynd.dms.constants.CommonConstants.AWS_NAMESPACE;
import static com.fynd.dms.constants.CommonConstants.EXTENSION_SLUG;

@Service @AllArgsConstructor public class TenantFileConfigServiceImpl<A extends FileConfigRequestDTO> implements TenantFileConfigService<A> {

    private static final Logger logger = LoggerFactory.getLogger(TenantFileConfigServiceImpl.class.getName());

    private TenantFileConfigRepository tenantFileConfigRepository;

    private FyndFdkServiceFactory fyndFdkServiceFactory;

    @Override public void createConfig(FileConfigRequestDTO req, MultipartFile file) throws OperationFailedException {

        try {
            Optional<TenantFileConfigurations> configurations = tenantFileConfigRepository.findFirstByTenantAndFileUploadType(req.getTenant(), req.getFileUploadType());

            ExcelFileExtension excelExtension = CommonUtil.getExcelFileType(file);
            if (excelExtension == null)
                throw new OperationFailedException("The excel type is invalid. It should either be XLS or XLSX. The excel type received was " + excelExtension);
            ExcelValidationUtil.validateUploadedExcel(file);
            String cdn_url = uploadIncomingFileToAWS(file, req.getTenant());
            if (configurations.isEmpty()) {
                tenantFileConfigRepository.save(TenantFileConfigurations.builder().fileType(req.getFileType()).fileUploadType(req.getFileUploadType()).sampleFilePath(cdn_url).fileLabel(req.getFileLabel()).fileUploadID(req.getFileUploadId()).tenant(req.getTenant()).build());
            } else {
                TenantFileConfigurations entity = configurations.get();
                entity.setSampleFilePath(cdn_url);
                entity.setFileType(req.getFileType());
                entity.setFileUploadID(req.getFileUploadId());
                entity.setFileLabel(req.getFileLabel());
                tenantFileConfigRepository.save(entity);
            }
        } catch (Exception e) {
            logger.atError().log("Failed to create configuration", e);
            throw new OperationFailedException("Failed to create configuration : " + e);
        }
    }

    private String uploadIncomingFileToAWS(MultipartFile file, String tenant) {
        Path dir = Path.of("");
        Path filepath = Paths.get(dir.toString(), file.getOriginalFilename());
        try (OutputStream os = Files.newOutputStream(filepath)) {
            os.write(file.getBytes());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        File files = filepath.toFile();
        return uploadFile(files, tenant);
    }

    private String uploadFile(File file, String tenant) {
        try {
            String cdn_url = fyndFdkServiceFactory.getFdkServiceInstance(tenant).fileUpload(tenant, file.getName(), CommonConstant.XLSX_MIME_TYPE, (int) file.length(), AWS_NAMESPACE, Files.readAllBytes(file.toPath()), EXTENSION_SLUG, null).get();
            logger.atInfo().addKeyValue("cdn_url", cdn_url).log("File uploaded");
            return cdn_url;
        } catch (IOException | InvocationTargetException | FDKException | IllegalAccessException | FDKServerResponseError | InterruptedException | ExecutionException | OperationFailedException e) {
            throw new RuntimeException(e);
        }
    }

    @Override public List<TenantFileConfigurations> getConfigs(String tenant) {
        return tenantFileConfigRepository.findByTenant(tenant);
    }
}
