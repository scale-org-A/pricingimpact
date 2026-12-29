package com.jio.dms.pricing.platform.handler;

import com.jio.dms.pricing.netmeds.service.dto.CategoryMappingDTO;
import com.jio.dms.pricing.platform.enums.ExcelFileExtension;
import com.jio.dms.pricing.platform.enums.PriceStatus;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.importOrchestrator.OrchestratorImportFactory;
import com.jio.dms.pricing.platform.repository.CustomCategoryMappingRepository;
import com.jio.dms.pricing.platform.repository.model.CategoryMapping;
import com.jio.dms.pricing.platform.service.impl.ExcelToDtoConverterServiceImpl;
import com.jio.dms.pricing.platform.util.CommonUtil;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Component
@AllArgsConstructor
public abstract class CategoryUploadHandler extends BaseUploadHandler{
	private final CustomCategoryMappingRepository categoryMappingRepository;
	private final ExcelToDtoConverterServiceImpl<CategoryMappingDTO> excelToDtoConverterService;
	private final OrchestratorImportFactory<MultipartFile, ExcelFileExtension>
		orchestratorImportFactory;

	@Override
	public void updateData(String tenant, ExcelFileExtension excelType, MultipartFile file) throws OperationFailedException {
		try{
			InputStream stream = file.getInputStream();
			updateCategory(excelType, tenant, stream);
			importTemplateTags(tenant, file);
		}catch (Exception e){
			throw new OperationFailedException("Error updating category and template tags", e);
		}

	}
	private void importTemplateTags(String tenant, MultipartFile file) throws OperationFailedException, IOException {
		ExcelFileExtension excelExtension = CommonUtil.getExcelFileType(file);
		orchestratorImportFactory
			.getOrchestratorInstance("TemplateTagImportHandler")
			.uploadFile(tenant, file, excelExtension);
	}
	public void updateCategory(ExcelFileExtension excelType, String tenant, InputStream stream) throws OperationFailedException{
		List<CategoryMappingDTO> categoryMappings =
			excelToDtoConverterService
				.convertToDto(stream, CategoryMappingDTO.class, excelType)
				.stream()
				.distinct()
				.toList();
		categoryMappingRepository.deleteAll();
		for(CategoryMappingDTO mappingDTO: categoryMappings){
			if(categoryMappingRepository.findByDepartmentAndL1CategorySlugAndL2CategorySlugAndL3CategorySlug(mappingDTO.getDepartment(), mappingDTO.getL1CategorySlug(), mappingDTO.getL2CategorySlug(), mappingDTO.getL3CategorySlug()).isEmpty()){
				CategoryMapping categoryMapping = CategoryMapping.builder()
					.l1CategorySlug(mappingDTO.getL1CategorySlug())
					.l2CategorySlug(mappingDTO.getL2CategorySlug())
					.l3CategorySlug(mappingDTO.getL3CategorySlug())
					.tenantName(tenant)
					.status(PriceStatus.ACTIVE)
					.department(mappingDTO.getDepartment())
					.build();
				categoryMappingRepository.save(categoryMapping);
			}
		}
	}
}