package com.jio.dms.pricing.platform.handler;

import com.jio.dms.pricing.platform.enums.ExcelFileExtension;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.importOrchestrator.BaseImportOrchestrator;
import com.jio.dms.pricing.platform.model.TemplateTagDTO;
import com.jio.dms.pricing.platform.model.mapper.TemplateTagMapper;
import com.jio.dms.pricing.platform.model.mapper.TemplateTagMongoMapper;
import com.jio.dms.pricing.platform.repository.TemplateTagMongoRepository;
import com.jio.dms.pricing.platform.repository.TemplateTagRepository;
import com.jio.dms.pricing.platform.repository.model.TemplateTag;
import com.jio.dms.pricing.platform.repository.model.TemplateTagMapping;
import com.jio.dms.pricing.platform.service.impl.ExcelToDtoConverterServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TemplateTagImportHandler<T extends MultipartFile, E extends ExcelFileExtension>
    implements BaseImportOrchestrator<T, E> {

  private final ExcelToDtoConverterServiceImpl<TemplateTagDTO> excelToDtoConverterService;
  private final TemplateTagRepository templateTagRepository;
  private final TemplateTagMongoRepository templateTagMongoRepository;
  private final TemplateTagMapper<TemplateTagDTO, TemplateTagMapping> templateTagMapper;
  private final TemplateTagMongoMapper<TemplateTagDTO, TemplateTag> mongoTemplateTagMapper;

  @Override
  public void uploadFile(String requestedBy, MultipartFile file, ExcelFileExtension excelType)
      throws IllegalArgumentException, OperationFailedException, IOException {
    InputStream stream = file.getInputStream();
    // save template tag info in redis
    List<TemplateTagMapping> templateTagMappings =
        excelToDtoConverterService
            .convertToDto(stream, TemplateTagDTO.class, excelType)
            .stream()
            .distinct()
            .map(templateTagMapper::mapTo)
            .toList();
    templateTagRepository.deleteAll();
    templateTagRepository.saveAll(templateTagMappings);
    stream = file.getInputStream();
    // save template tag info in mongo as well
    List<TemplateTag> mongoTemplateTagMappings = excelToDtoConverterService
        .convertToDto(stream, TemplateTagDTO.class, excelType)
        .stream()
        .distinct()
        .map(mongoTemplateTagMapper::mapTo)
        .toList();
    templateTagMongoRepository.deleteAll();
    templateTagMongoRepository.saveAll(mongoTemplateTagMappings);

  }

  @Override
  public String getType() {
    return "TemplateTagImportHandler";
  }
}
