package com.jio.dms.pricing.ajio.repository.model;

import com.jio.dms.pricing.platform.repository.model.AuditMetadata;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "pack_variant")
@Getter
@Setter
@Builder
public class PackVariant extends AuditMetadata {

  @Id
  @Column(name = "id", unique = true)
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private String id;

  private String packJioCode;
  private String styleJioCode;
  private List<String> variantJioCode;
}
