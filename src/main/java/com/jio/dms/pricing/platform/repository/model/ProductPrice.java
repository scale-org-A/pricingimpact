package com.jio.dms.pricing.platform.repository.model;

import com.fynd.dms.entity.Tenant;
import com.jio.dms.pricing.platform.enums.ProductType;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "product_price")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductPrice extends AuditMetadata {

  @Id
  @Column(name = "product_price_id", unique = true)
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private String id;

  private String jioCode;
  private boolean rrlEntity;
  private Tenant tenant;
  private ProductType productType;
  private Double wspListPrice;
  private Double mrp;
}
