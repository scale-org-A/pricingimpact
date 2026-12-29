package com.jio.dms.pricing.platform.handler;

import com.jio.dms.pricing.platform.repository.CustomBrandMappingRepository;
import com.jio.dms.pricing.platform.repository.dto.BrandMappingDTO;
import com.jio.dms.pricing.platform.enums.ExcelFileExtension;
import com.jio.dms.pricing.platform.enums.PriceStatus;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.repository.model.BrandMapping;
import com.jio.dms.pricing.platform.service.impl.ExcelToDtoConverterServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;
@Component
public class BrandUploadHandler extends BaseUploadHandler {
	@Autowired private ExcelToDtoConverterServiceImpl<BrandMappingDTO> excelToDtoConverterService;
	@Autowired private CustomBrandMappingRepository<BrandMapping> brandMappingRepository;


	@Override
	public void updateData(String tenant, ExcelFileExtension excelType, MultipartFile file) throws OperationFailedException {
		try{
			InputStream stream = file.getInputStream();
			List<BrandMappingDTO> brandMappingDTOS =
				excelToDtoConverterService
					.convertToDto(stream, BrandMappingDTO.class, excelType)
					.stream()
					.distinct()
					.toList();
			brandMappingRepository.deleteAll();
			for (BrandMappingDTO mappingDTO : brandMappingDTOS) {
				if (brandMappingRepository.findByBrandName(mappingDTO.getBrandName()).isEmpty()) {
					BrandMapping brandMapping = BrandMapping.builder()
						.brandUID(mappingDTO.getBrandUID())
						.brandName(mappingDTO.getBrandName())
						.slug(mappingDTO.getSlug())
						.tenantName(tenant)
						.status(PriceStatus.ACTIVE)
						.createdAt(System.currentTimeMillis())
						.build();
					brandMappingRepository.save(brandMapping);
				}
			}
		}catch(Exception e) {
			throw new OperationFailedException("Error while updating brands");
		}
	}
}
