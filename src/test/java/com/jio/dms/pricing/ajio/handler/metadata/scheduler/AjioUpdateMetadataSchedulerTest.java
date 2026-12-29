package com.jio.dms.pricing.ajio.handler.metadata.scheduler;

import static org.mockito.Mockito.*;

import com.fynd.dms.exception.DmsException;
import com.jio.dms.pricing.platform.handler.BaseHandler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ContextConfiguration(classes = {AjioUpdateMetadataScheduler.class})
@ExtendWith(SpringExtension.class)
class AjioUpdateMetadataSchedulerTest {
  @Autowired private AjioUpdateMetadataScheduler ajioUpdateMetadataScheduler;

  @MockBean private BaseHandler<String, Boolean> baseHandler;

  /** Method under test: {@link AjioUpdateMetadataScheduler#updateMetadata()} */
  @Test
  void testUpdateMetadata() {
    when(baseHandler.handle(Mockito.<String>any())).thenReturn(true);
    ajioUpdateMetadataScheduler.updateMetadata();
    verify(baseHandler, atLeast(1)).handle(Mockito.<String>any());
  }

  /** Method under test: {@link AjioUpdateMetadataScheduler#updateMetadata()} */
  @Test
  void testUpdateMetadata2() {
    when(baseHandler.handle(Mockito.<String>any()))
        .thenThrow(new DmsException("An error occurred"));
    ajioUpdateMetadataScheduler.updateMetadata();
    verify(baseHandler).handle(Mockito.<String>any());
  }
}
