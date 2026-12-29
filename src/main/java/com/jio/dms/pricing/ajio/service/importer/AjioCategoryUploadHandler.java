package com.jio.dms.pricing.ajio.service.importer;

import com.jio.dms.pricing.ajio.dispatcher.AjioFyndSearchDispatcher;
import com.jio.dms.pricing.netmeds.service.dto.CategoryMappingDTO;
import com.jio.dms.pricing.platform.enums.ExcelFileExtension;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.handler.CategoryUploadHandler;
import com.jio.dms.pricing.platform.importOrchestrator.OrchestratorImportFactory;
import com.jio.dms.pricing.platform.repository.CustomCategoryMappingRepository;
import com.jio.dms.pricing.platform.service.impl.ExcelToDtoConverterServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
@Component
public class AjioCategoryUploadHandler extends CategoryUploadHandler {
	@Autowired private CustomCategoryMappingRepository categoryMappingRepository;
	@Autowired private ExcelToDtoConverterServiceImpl<CategoryMappingDTO> excelToDtoConverterService;
	@Autowired private OrchestratorImportFactory<MultipartFile, ExcelFileExtension>
		orchestratorImportFactory;

	private static final Logger logger = LoggerFactory.getLogger(AjioCategoryUploadHandler.class.getName());

	public AjioCategoryUploadHandler(CustomCategoryMappingRepository categoryMappingRepository, ExcelToDtoConverterServiceImpl<CategoryMappingDTO> excelToDtoConverterService, OrchestratorImportFactory<MultipartFile, ExcelFileExtension> orchestratorImportFactory) {
		super(categoryMappingRepository, excelToDtoConverterService, orchestratorImportFactory);
	}

	@Override
	public void updateCategory(ExcelFileExtension excelType, String tenant, InputStream stream) throws OperationFailedException {
		super.updateCategory(excelType,tenant,stream);
	}


}
