package com.jio.dms.pricing.ajio.dispatcher;

import com.fynd.dms.config.FyndClientConfig;
import com.jio.dms.pricing.platform.dispatcher.BaseDispatcher;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.ingestor.dto.ProcessPriceDTO;
import com.jio.dms.pricing.platform.model.SearchDTO;
import com.jio.dms.pricing.platform.repository.CohortToSellingLocationRepository;
import com.sdk.common.model.FDKException;
import com.sdk.common.model.FDKServerResponseError;
import com.sdk.platform.PlatformClient;
import com.sdk.platform.catalog.CatalogPlatformModels;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component("ajioDistFyndInventoryDispatcher")
@RequiredArgsConstructor
public class AjioDistFyndInventoryDispatcher<A extends SearchDTO> implements BaseDispatcher<A, Boolean> {
  private static final Logger logger = LoggerFactory.getLogger(AjioDistFyndInventoryDispatcher.class.getName());
  private final FyndClientConfig fyndClientConfig;
  private final CohortToSellingLocationRepository cohortToSellingLocationRepository;
  @Value("${ext.ajio_dist_company_id}")
  private String companyId;

  @Override
  public Boolean dispatch(SearchDTO dto) throws OperationFailedException {
    PlatformClient platformClient = fyndClientConfig.getAjioCompanyFyndClient().getPlatformClient();

    CatalogPlatformModels.InventoryRequestSchemaV2 inventoryRequest = new CatalogPlatformModels.InventoryRequestSchemaV2();
    inventoryRequest.setCompanyId(Integer.parseInt(companyId));
    ArrayList<CatalogPlatformModels.InventoryPayload> payloadList = new ArrayList<>();

    cohortToSellingLocationRepository.findAll().forEach(record -> {
      CatalogPlatformModels.InventoryPayload payload = new CatalogPlatformModels.InventoryPayload();
      // TODO: fix this
      payload.setPriceEffective(0.0);
      payload.setPriceMarked(0.0);
      payload.setStoreId(Integer.parseInt(record.getLocationCode()));
      payload.setSellerIdentifier(dto.getJioCode());

      payloadList.add(payload);
    });

    inventoryRequest.setPayload(payloadList);

    try {
      platformClient.catalog.updateInventories(inventoryRequest);
    } catch (FDKServerResponseError | FDKException e) {
      logger.atError().log("Error while pushing to Fynd; FDK Error", e);
      throw new OperationFailedException("Error in FDK method", e);
    } catch (Exception e) {
      throw new OperationFailedException("Error while pushing to fynd", e);
    }

    return true;
  }
}
