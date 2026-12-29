package com.jio.dms.pricing.platform.config;

import com.jio.dms.pricing.platform.repository.model.AuditMetadata;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.mongodb.core.mapping.event.AbstractMongoEventListener;
import org.springframework.data.mongodb.core.mapping.event.BeforeConvertEvent;
import org.springframework.stereotype.Component;

@Component
public class ModelEventListener extends AbstractMongoEventListener<AuditMetadata> {

  @Override
  public void onBeforeConvert(@NotNull BeforeConvertEvent<AuditMetadata> event) {
    super.onBeforeConvert(event);
    if(event.getSource().getCreatedDate() == null) {
      event.getSource().setCreatedDate(System.currentTimeMillis());
    }

    event.getSource().setLastModifiedDate(System.currentTimeMillis());
  }
}
