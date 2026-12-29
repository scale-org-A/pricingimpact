package com.fynd.dms.service.impl;

import com.fynd.dms.common.DataLoaderProperties;
import com.fynd.dms.config.FyndClientConfig;
import com.fynd.dms.service.DataLoaderService;
import com.sdk.common.model.FDKException;
import com.sdk.common.model.FDKServerResponseError;
import com.sdk.platform.PlatformClient;
import com.sdk.platform.content.ContentPlatformModels;
import com.sdk.platform.partner.PartnerPlatformModels;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

//@Slf4j
//@Service
public class DataLoaderServiceImpl implements DataLoaderService {

  @Autowired private FyndClientConfig fyndClientConfig;

  @Autowired private DataLoaderProperties dataLoaderProperties;

  @Value("${fdk-config.attached_path.dms_path}")
  private String attachedPath;

  @Value("${fdk-config.proxy_url.dms_url}")
  private String proxyUrl;

  @Value("${ext.api_key}")
  private String extId;

  @Value("${ext.ajio_application_id}")
  private String ajioApplicationId;


  @Override
  public Object setDataLoader(String tenantId) {
    List<ContentPlatformModels.DataLoaderResponseSchema> keywords;
    PlatformClient.ApplicationClient applicationClient =
        fyndClientConfig.getFyndClient(tenantId).getApplicationClient();

    List<DataLoaderProperties> dataloaders = new ArrayList<>();

    //     Dataloader 1
    DataLoaderProperties dataloader1 = new DataLoaderProperties();
    dataloader1.setName("DMS_getProducts");
    dataloader1.setService("catalog");
    dataloader1.setOperationId("getProducts");
    dataloader1.setType("url");
    dataloader1.setUrl("/ext/dms-api/catalog/products");
    dataloaders.add(dataloader1);

    // Dataloader 2
    DataLoaderProperties dataloader2 = new DataLoaderProperties();
    dataloader2.setName("DMS_getCategories");
    dataloader2.setService("catalog");
    dataloader2.setOperationId("getCategories");
    dataloader2.setType("url");
    dataloader2.setUrl("/ext/dms-api/catalog/categories");
    dataloaders.add(dataloader2);

    // Dataloader 3
    DataLoaderProperties dataloader3 = new DataLoaderProperties();
    dataloader3.setName("DMS_getBrands");
    dataloader3.setService("catalog");
    dataloader3.setOperationId("getBrands");
    dataloader3.setType("url");
    dataloader3.setUrl("/ext/dms-api/catalog/brands");
    dataloaders.add(dataloader3);

    // Dataloader 4
    DataLoaderProperties dataloader4 = new DataLoaderProperties();
    dataloader4.setName("DMS_getProductSizesBySlug");
    dataloader4.setService("catalog");
    dataloader4.setOperationId("getProductSizesBySlug");
    dataloader4.setType("url");
    dataloader4.setUrl("/ext/dms-api/catalog/products/{slug}/sizes");
    dataloaders.add(dataloader4);

    //     Dataloader 5
    DataLoaderProperties dataloader5 = new DataLoaderProperties();
    dataloader5.setName("DMS_getCart");
    dataloader5.setService("cart");
    dataloader5.setOperationId("getCart");
    dataloader5.setType("url");
    dataloader5.setUrl("/ext/dms-api/cart/detail");
    dataloaders.add(dataloader5);

    // Dataloader 6
    DataLoaderProperties dataloader6 = new DataLoaderProperties();
    dataloader6.setName("DMS_addItemsCart");
    dataloader6.setService("cart");
    dataloader6.setOperationId("addItems");
    dataloader6.setType("url");
    dataloader6.setUrl("/ext/dms-api/cart/detail");
    dataloaders.add(dataloader6);

    // Dataloader 7
    DataLoaderProperties dataloader7 = new DataLoaderProperties();
    dataloader7.setName("DMS_updateCart");
    dataloader7.setService("cart");
    dataloader7.setOperationId("updateCart");
    dataloader7.setType("url");
    dataloader7.setUrl("/ext/dms-api/cart/detail");
    dataloaders.add(dataloader7);

    // Dataloader 8
    DataLoaderProperties dataloader8 = new DataLoaderProperties();
    dataloader8.setName("DMS_getShipments");
    dataloader8.setService("cart");
    dataloader8.setOperationId("getShipments");
    dataloader8.setType("url");
    dataloader8.setUrl("/ext/dms-api/cart/shipment");
    dataloaders.add(dataloader8);

    keywords =
        dataloaders
            .stream()
            .map(
                dataLoaderProperties1 -> {
                  try {
                    return applicationClient.content.addDataLoader(dataLoaderProperties1);
                  } catch (FDKServerResponseError e) {
                    throw new RuntimeException(e);
                  } catch (FDKException e) {
                    throw new RuntimeException(e);
                  }
                })
            .collect(Collectors.toList());

    return keywords;
  }

  @Override
  public Object getDataLoader(String tenantId) {
    ContentPlatformModels.DataLoadersSchema keywords = null;
    try {
      PlatformClient.ApplicationClient applicationClient =
          fyndClientConfig.getFyndClient(tenantId).getApplicationClient();
      keywords = applicationClient.content.getDataLoaders();
    } catch (FDKServerResponseError fdkServerResponseError) {
      fdkServerResponseError.printStackTrace();
    } catch (FDKException e) {
      e.printStackTrace();
    }
    return keywords;
  }

  @Override
  public Object getAjioDataLoader() {
    ContentPlatformModels.DataLoadersSchema keywords = null;
    try {
      PlatformClient.ApplicationClient applicationClient =
          fyndClientConfig.getAjioFyndClient().getApplicationClient();
      keywords = applicationClient.content.getDataLoaders();
    } catch (FDKServerResponseError fdkServerResponseError) {
      fdkServerResponseError.printStackTrace();
    } catch (FDKException e) {
      e.printStackTrace();
    }
    return keywords;
  }

  @Override
  public Object setAjioDataLoader() {
    List<ContentPlatformModels.DataLoaderResponseSchema> keywords = null;
    PlatformClient.ApplicationClient applicationClient =
        fyndClientConfig.getAjioFyndClient().getApplicationClient();

    List<DataLoaderProperties> dataloaders = new ArrayList<>();

    //     Dataloader 1
   /* DataLoaderProperties dataloader1 = new DataLoaderProperties();
    dataloader1.setName("AJIO_getProducts");
    dataloader1.setService("catalog");
    dataloader1.setOperationId("getProducts");
    dataloader1.setType("url");
    dataloader1.setUrl("/ext/ajio-api/catalog1/getproducts");
    dataloaders.add(dataloader1);*/

    /*DataLoaderProperties dataloader5 = new DataLoaderProperties();
    DataLoaderProperties dataloader5 = new DataLoaderProperties();
    dataloader5.setName("Ajio_getCart");
    dataloader5.setService("cart");
    dataloader5.setOperationId("getCart");
    dataloader5.setType("url");
    dataloader5.setUrl("/ext/ajio-api/cart/detail");
    dataloaders.add(dataloader5);*/

    DataLoaderProperties dataloader6 = new DataLoaderProperties();
    dataloader6.setName("Ajio_addItemsCart1");
    dataloader6.setService("cart");
    dataloader6.setOperationId("addItems");
    dataloader6.setType("url");
    dataloader6.setUrl("/ext/ajio-api/cart/detail");
    dataloaders.add(dataloader6);

    keywords =
        dataloaders
            .stream()
            .map(
                dataLoaderProperties1 -> {
                  try {
                    return applicationClient.content.addDataLoader(dataLoaderProperties1);
                  } catch (FDKServerResponseError e) {
                    throw new RuntimeException(e);
                  } catch (FDKException e) {
                    throw new RuntimeException(e);
                  }
                })
            .collect(Collectors.toList());

    return keywords;
  }

  public Object deleteDataLoader(String tenantId, String dataLoaderId) {
    ContentPlatformModels.DataLoaderResponseSchema keywords = null;
    try {
      PlatformClient.ApplicationClient applicationClient =
              fyndClientConfig.getAjioFyndClient().getApplicationClient();
      keywords = applicationClient.content.deleteDataLoader(dataLoaderId);
    } catch (FDKServerResponseError fdkServerResponseError) {
      fdkServerResponseError.printStackTrace();
    } catch (FDKException e) {
      e.printStackTrace();
    }
    return keywords;
  }

  @Override
  public Object deleteAjioDataLoader(String dataLoaderId) {
    ContentPlatformModels.DataLoaderResponseSchema keywords = null;
    try {
      PlatformClient.ApplicationClient applicationClient =
          fyndClientConfig.getAjioFyndClient().getApplicationClient();
      keywords = applicationClient.content.deleteDataLoader(dataLoaderId);
    } catch (FDKServerResponseError fdkServerResponseError) {
      fdkServerResponseError.printStackTrace();
    } catch (FDKException e) {
      e.printStackTrace();
    }
    return keywords;
  }

  @Override
  public Object setProxy(String tenantId) {
    PartnerPlatformModels.AddProxyReq addProxyReq = new PartnerPlatformModels.AddProxyReq();
    addProxyReq.setProxyUrl(proxyUrl);
    addProxyReq.setAttachedPath(attachedPath);
    PartnerPlatformModels.AddProxyResponse keywords = null;
    try {
      PlatformClient.ApplicationClient applicationClient =
              fyndClientConfig.getFyndClient(tenantId).getApplicationClient();
      keywords = applicationClient.partner.addProxyPath(extId, addProxyReq);
    } catch (FDKServerResponseError | FDKException exception) {
//      log.error("error occurred while setting proxy", exception);
    }
//    log.error("Proxy set successfully :{}", keywords);
    return keywords;
  }

//  @Override
//  public Object setAjioProxy(AjioProxyRequest ajioProxyRequest) {
//    PartnerPlatformModels.AddProxyResponse keywords = null;
//    try {
//      PlatformClient.ApplicationClient applicationClient =
//              fyndClientConfig.getAjioFyndClient().getApplicationClient();
////      keywords =
////              applicationClient.partner.addProxyPath(ajioApplicationId, new PartnerPlatformModels.AddProxyReq(attachedPath,proxyUrl));
//      keywords =
//              applicationClient.partner.addProxyPath(ajioApplicationId, new PartnerPlatformModels.AddProxyReq(ajioProxyRequest.getAttachedPath(),ajioProxyRequest.getProxyUrl()));
//    } catch (FDKServerResponseError | FDKException exception) {
//      log.error("error occurred while setting proxy", exception);
//    }
//    return keywords;
//  }


//  @Override
//  public Object getAjioProxy() throws FDKServerResponseError, FDKException {
//    PlatformClient.ApplicationClient applicationClient =
//            fyndClientConfig.getAjioFyndClient().getApplicationClient();
//    return applicationClient.partner.getProxyPath(ajioApplicationId);
//  }

  @Override
  public Object deleteProxy() throws FDKServerResponseError, FDKException {
    PlatformClient.ApplicationClient applicationClient =
            fyndClientConfig.getAjioFyndClient().getApplicationClient();
    PartnerPlatformModels.RemoveProxyResponse res = applicationClient.partner.removeProxyPath(ajioApplicationId,"ajio-api");
//    log.info("proxy removed "+ res);
    return null;
  }
}
