package com.jio.dms.pricing.platform.handler.external.taxengine;

import com.jio.dms.pricing.platform.handler.external.ExternalClientHandler;
import com.jio.dms.pricing.platform.handler.external.taxengine.client.TaxEngineClient;
import com.jio.dms.pricing.platform.handler.external.taxengine.model.*;

import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TaxEngineClientHandler
    implements ExternalClientHandler<TaxEngineRequest, TaxEngineResponse> {

  private final TaxEngineClient client;

  private static final Logger logger = LoggerFactory.getLogger(ExternalClientHandler.class.getName());


  @Override
  public TaxEngineResponse call(TaxEngineRequest data) {
    try {
      TaxEngineRequest taxEngineRequest = TaxEngineRequest.builder().hsnTaxDetailRequest(data.getHsnTaxDetailRequest()).build();
      List<TaxEngineHsnResponse> result = client.fetchTaxForHsn(taxEngineRequest).getBody().getResult();
      return TaxEngineResponse.builder().taxEngineHsnResponseList(result).build();
    } catch (RuntimeException e) {
      logger.atError()
        .addKeyValue("data", data)
          .log("Error while getting response from tax engine for request", e);
      return null;
    }
  }

  @Override
  public TaxEngineResponse getDetails(TaxEngineRequest data) {
    try {
      TaxEngineRequest taxEngineRequest = TaxEngineRequest.builder().taxBreakUpRequest(data.getTaxBreakUpRequest()).build();
      TaxBreakUpResponse taxBreakUpResponse = client.getTaxBreakUp(data.getTaxBreakUpRequest()).getBody();
      return TaxEngineResponse.builder().taxBreakUpResponse(taxBreakUpResponse).build();
    } catch (RuntimeException e) {
      logger.atError()
              .addKeyValue("data", data)
              .log("Error while getting response from tax engine for request", e);
      return null;
    }
  }

}
