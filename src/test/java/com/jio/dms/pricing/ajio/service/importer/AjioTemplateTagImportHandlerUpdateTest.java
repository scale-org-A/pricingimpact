package com.jio.dms.pricing.ajio.service.importer;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import com.jio.dms.pricing.platform.enums.ExcelFileExtension;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.handler.TemplateTagImportHandler;
import com.jio.dms.pricing.platform.model.TemplateTagDTO;
import com.jio.dms.pricing.platform.model.mapper.TemplateTagMapper;
import com.jio.dms.pricing.platform.model.mapper.TemplateTagMongoMapper;
import com.jio.dms.pricing.platform.repository.TemplateTagMongoRepository;
import com.jio.dms.pricing.platform.repository.TemplateTagRepository;
import com.jio.dms.pricing.platform.repository.model.TemplateTagMapping;
import com.jio.dms.pricing.platform.service.impl.ExcelToDtoConverterServiceImpl;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.multipart.MultipartFile;

@ContextConfiguration(classes = {TemplateTagImportHandler.class})
@ExtendWith(SpringExtension.class)
class AjioTemplateTagImportHandlerUpdateTest {
  @Autowired
  private TemplateTagImportHandler<MultipartFile, ExcelFileExtension>
      ajioTemplateTagImportHandler;

  @MockBean private ExcelToDtoConverterServiceImpl<TemplateTagDTO> excelToDtoConverterServiceImpl;

  @MockBean private TemplateTagMapper<TemplateTagDTO, TemplateTagMapping> templateTagMapper;

  @MockBean private TemplateTagRepository templateTagRepository;

  @MockBean private TemplateTagMongoRepository templateTagMongoRepository;

  @MockBean private TemplateTagMongoMapper templateTagMongoMapper;

  /**
   * Method under test: {@link TemplateTagImportHandler#uploadFile(MultipartFile,
   * ExcelFileExtension)}
   */
  @Test
  void testUploadFile() throws OperationFailedException, IOException, IllegalArgumentException {
    when(excelToDtoConverterServiceImpl.convertToDto(
            Mockito.<InputStream>any(),
            Mockito.<Class<Object>>any(),
            Mockito.<ExcelFileExtension>any()))
        .thenReturn(new ArrayList<>());
    when(templateTagRepository.saveAll(Mockito.<Iterable<TemplateTagMapping>>any()))
        .thenReturn(mock(Iterable.class));
    doNothing().when(templateTagRepository).deleteAll();
    ajioTemplateTagImportHandler.uploadFile(
        "Admin Panel",
        new MockMultipartFile("Name", new ByteArrayInputStream("AXAXAXAX".getBytes("UTF-8"))),
        ExcelFileExtension.XLS);
    verify(templateTagRepository).saveAll(Mockito.<Iterable<TemplateTagMapping>>any());
    verify(templateTagRepository).deleteAll();
  }

  /**
   * Method under test: {@link TemplateTagImportHandler#uploadFile(MultipartFile,
   * ExcelFileExtension)}
   */
  @Test
  void testUploadFile2() throws OperationFailedException, IOException, IllegalArgumentException {
    when(excelToDtoConverterServiceImpl.convertToDto(
            Mockito.<InputStream>any(),
            Mockito.<Class<Object>>any(),
            Mockito.<ExcelFileExtension>any()))
        .thenReturn(new ArrayList<>());
    doThrow(new IllegalArgumentException("foo")).when(templateTagRepository).deleteAll();
    assertThrows(
        IllegalArgumentException.class,
        () ->
            ajioTemplateTagImportHandler.uploadFile(
                "ADMIN PANEL",
                new MockMultipartFile(
                    "Name", new ByteArrayInputStream("AXAXAXAX".getBytes("UTF-8"))),
                ExcelFileExtension.XLS));
    verify(excelToDtoConverterServiceImpl)
        .convertToDto(
            Mockito.<InputStream>any(),
            Mockito.<Class<Object>>any(),
            Mockito.<ExcelFileExtension>any());
    verify(templateTagRepository).deleteAll();
  }
}
