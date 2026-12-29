package com.jio.dms.pricing.platform.service.impl;

import static org.mockito.Mockito.*;

import com.jio.dms.pricing.ajio.service.importer.AjioRuleImportHandler;
import com.jio.dms.pricing.platform.enums.ExcelFileExtension;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.importOrchestrator.OrchestratorImportFactory;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.env.Environment;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.multipart.MultipartFile;

@ContextConfiguration(classes = {MetadataServiceImpl.class})
@ExtendWith(SpringExtension.class)
class MetadataServiceImplTest {
  @MockBean private Environment environment;

  @Autowired private MetadataServiceImpl metadataServiceImpl;

  @MockBean
  private OrchestratorImportFactory<MultipartFile, ExcelFileExtension> orchestratorImportFactory;

  /** Method under test: {@link MetadataServiceImpl#importTemplateTags(String, MultipartFile)} */
  @Test
  void testImportTemplateTags()
      throws OperationFailedException, IOException, IllegalArgumentException {
    AjioRuleImportHandler<MultipartFile, ExcelFileExtension> ajioRuleImportHandler =
        mock(AjioRuleImportHandler.class);
//    doNothing()
//        .when(ajioRuleImportHandler)
//        .uploadFile("Admin Panel", Mockito.<MultipartFile>any(), Mockito.<ExcelFileExtension>any());
    when(orchestratorImportFactory.getOrchestratorInstance(Mockito.<String>any()))
        .thenReturn(ajioRuleImportHandler);
    metadataServiceImpl.importTemplateTags(
        "Tenant",
        new MockMultipartFile("Name", new ByteArrayInputStream("AXAXAXAX".getBytes("UTF-8"))));
    verify(orchestratorImportFactory).getOrchestratorInstance(Mockito.<String>any());
    verify(ajioRuleImportHandler)
        .uploadFile(Mockito.anyString(), Mockito.<MultipartFile>any(), Mockito.<ExcelFileExtension>any());
  }

  /** Method under test: {@link MetadataServiceImpl#importTemplateTags(String, MultipartFile)} */
  @Test
  void testImportTemplateTags2()
      throws OperationFailedException, IOException, IllegalArgumentException {
    AjioRuleImportHandler<MultipartFile, ExcelFileExtension> ajioRuleImportHandler =
        mock(AjioRuleImportHandler.class);
//    doNothing()
//        .when(ajioRuleImportHandler)
//        .uploadFile("Admin Panel", Mockito.<MultipartFile>any(), Mockito.<ExcelFileExtension>any());
    when(orchestratorImportFactory.getOrchestratorInstance(Mockito.<String>any()))
        .thenReturn(ajioRuleImportHandler);
    metadataServiceImpl.importTemplateTags("Tenant", null);
    verify(orchestratorImportFactory).getOrchestratorInstance(Mockito.<String>any());
    verify(ajioRuleImportHandler)
        .uploadFile(Mockito.anyString(), Mockito.<MultipartFile>any(), Mockito.<ExcelFileExtension>any());
  }

  /** Method under test: {@link MetadataServiceImpl#importTemplateTags(String, MultipartFile)} */
  @Test
  void testImportTemplateTags3()
      throws OperationFailedException, IOException, IllegalArgumentException {
    AjioRuleImportHandler<MultipartFile, ExcelFileExtension> ajioRuleImportHandler =
        mock(AjioRuleImportHandler.class);
//    doNothing()
//        .when(ajioRuleImportHandler)
//        .uploadFile("Admin Panel", Mockito.<MultipartFile>any(), Mockito.<ExcelFileExtension>any());
    when(orchestratorImportFactory.getOrchestratorInstance(Mockito.<String>any()))
        .thenReturn(ajioRuleImportHandler);
    metadataServiceImpl.importTemplateTags(
        "Tenant",
        new MockMultipartFile(
            ".",
            "foo.txt",
            "text/plain",
            new ByteArrayInputStream(new byte[] {'A', -1, 'A', -1, 'A', -1, 'A', -1})));
    verify(orchestratorImportFactory).getOrchestratorInstance(Mockito.<String>any());
    verify(ajioRuleImportHandler)
        .uploadFile(Mockito.anyString(), Mockito.<MultipartFile>any(), Mockito.<ExcelFileExtension>any());
  }
}
