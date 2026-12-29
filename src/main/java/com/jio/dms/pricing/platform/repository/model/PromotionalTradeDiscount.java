package com.jio.dms.pricing.platform.repository.model;

import com.fynd.dms.entity.Tenant;
import com.jio.dms.pricing.platform.enums.JioCodeType;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.io.Serializable;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("promotional_trade_discount")
@Getter
@Setter
@Builder
public class PromotionalTradeDiscount extends AuditMetadata implements Serializable {

  @Id
  @Column(name = "promo_trade_discount_id", unique = true)
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private String id;

  private Tenant tenant;
  private String jioCode;
  private List<TdPacks> packs;
  private JioCodeType jioCodeType;
}
