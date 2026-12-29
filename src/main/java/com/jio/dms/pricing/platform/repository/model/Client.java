package com.jio.dms.pricing.platform.repository.model;

import com.jio.dms.pricing.platform.config.AttributeEncryptorUtil;
import jakarta.persistence.Convert;
import jakarta.persistence.Id;
import lombok.*;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "clients")
@Getter
@Builder
public class Client {

  @Id private String id;
  private String clientId;

  @Convert(converter = AttributeEncryptorUtil.class)
  private String clientAccessKey;

  private String name;
}
