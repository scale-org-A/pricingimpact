package com.jio.dms.pricing.platform.handler;

import com.jio.dms.pricing.platform.model.CashDiscountDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CashDiscountHandler implements BaseHandler<CashDiscountDTO, CashDiscountDTO> {

  private final Environment env;

  @Override
  public CashDiscountDTO handle(CashDiscountDTO data) {
    String tenant = data.getTenant();
    data.setDiscount(
      Double.valueOf(0.0));
    return data;
  }
}
