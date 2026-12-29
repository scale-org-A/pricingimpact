package com.jio.dms.pricing.platform.controller;

import static org.mockito.Mockito.*;

import com.jio.dms.pricing.platform.service.MetadataService;
import java.io.DataInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.multipart.MultipartFile;

@ContextConfiguration(classes = {MetadataController.class})
@ExtendWith(SpringExtension.class)
class MetadataControllerTest {
  @Autowired private MetadataController metadataController;

  @MockBean private MetadataService metadataService;

  /** Method under test: {@link MetadataController#updateTemplateTags(MultipartFile, String)} */
  @Test
  void testUpdateTemplateTags() throws Exception {
    MockHttpServletRequestBuilder postResult =
        MockMvcRequestBuilders.post("/{tenant}/pricing/api/v1/metadata/template-tag", "Tenant");
    MockHttpServletRequestBuilder requestBuilder =
        postResult.param("file", String.valueOf(new MockMultipartFile("Name", (InputStream) null)));
    ResultActions actualPerformResult =
        MockMvcBuilders.standaloneSetup(metadataController).build().perform(requestBuilder);
    actualPerformResult.andExpect(MockMvcResultMatchers.status().is(415));
  }

  /** Method under test: {@link MetadataController#updateTemplateTags(MultipartFile, String)} */
  @Test
  void testUpdateTemplateTags2() throws Exception {
    DataInputStream contentStream = mock(DataInputStream.class);
    when(contentStream.transferTo(Mockito.<OutputStream>any())).thenReturn(1L);
    doNothing().when(contentStream).close();
    MockHttpServletRequestBuilder requestBuilder =
        MockMvcRequestBuilders.post("/{tenant}/pricing/api/v1/metadata/template-tag", "Tenant")
            .param("file", String.valueOf(new MockMultipartFile("Name", contentStream)));
    ResultActions actualPerformResult =
        MockMvcBuilders.standaloneSetup(metadataController).build().perform(requestBuilder);
    actualPerformResult.andExpect(MockMvcResultMatchers.status().is(415));
  }
}
