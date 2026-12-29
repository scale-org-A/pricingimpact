package com.jio.dms.pricing.ajio.service.importer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import com.jio.dms.pricing.platform.enums.ExcelFileExtension;
import com.jio.dms.pricing.platform.handler.TemplateTagImportHandler;
import com.jio.dms.pricing.platform.model.TemplateTagDTO;
import com.jio.dms.pricing.platform.model.mapper.TemplateTagMapper;
import com.jio.dms.pricing.platform.model.mapper.TemplateTagMongoMapper;
import com.jio.dms.pricing.platform.repository.TemplateTagMongoRepository;
import com.jio.dms.pricing.platform.repository.TemplateTagRepository;
import com.jio.dms.pricing.platform.service.impl.ExcelToDtoConverterServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.web.multipart.MultipartFile;

class TemplateTagImportHandlerTest {
  /** Method under test: {@link TemplateTagImportHandler#getType()} */
  @Test
  void testGetType() {
    ExcelToDtoConverterServiceImpl<TemplateTagDTO> excelToDtoConverterService =
        new ExcelToDtoConverterServiceImpl<>();
    TemplateTagRepository templateTagRepository = mock(TemplateTagRepository.class);
    TemplateTagMongoRepository templateTagMongoRepository = mock(TemplateTagMongoRepository.class);
    TemplateTagImportHandler<MultipartFile, ExcelFileExtension> ajioTemplateTagImportHandler =
        new TemplateTagImportHandler<>(
            excelToDtoConverterService, templateTagRepository, templateTagMongoRepository, new TemplateTagMapper<>(), new TemplateTagMongoMapper<>());
    assertEquals("TemplateTagImportHandler", ajioTemplateTagImportHandler.getType());
  }
}
