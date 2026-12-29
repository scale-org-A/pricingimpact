package com.fynd.dms.service.impl;

import com.fynd.dms.common.DataLoaderProperties;
import com.fynd.dms.config.factory.AJIOB2BFactory;
import com.sdk.common.model.FDKException;
import com.sdk.common.model.FDKServerResponseError;
import com.sdk.platform.PlatformClient;
import com.sdk.platform.content.ContentPlatformModels;
import com.sdk.platform.partner.PartnerPlatformModels;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

//@Service
//@Slf4j
public class AjioB2BDataLoaderAndProxyService {

    @Value("${fdk-config.proxy_url.dms_url}")
    private String proxyUrl;

    @Value("${fdk-config.attached_path.dms_path}")
    private String attachedPath;

    @Value("${ext.api_key}")
    private String extId;

    private final AJIOB2BFactory ajiob2BFactory;

    public AjioB2BDataLoaderAndProxyService(AJIOB2BFactory ajiob2BFactory) {
        this.ajiob2BFactory = ajiob2BFactory;
    }

    public Object getDataLoader() {
        ContentPlatformModels.DataLoadersSchema keywords = null;
        try {
            PlatformClient.ApplicationClient applicationClient =
                    ajiob2BFactory.getFyndClient().getApplicationClient();
            keywords = applicationClient.content.getDataLoaders();
        } catch (FDKServerResponseError fdkServerResponseError) {
            fdkServerResponseError.printStackTrace();
        } catch (FDKException e) {
            e.printStackTrace();
        }
        return keywords;
    }

    public Object setDataLoader() {
        List<ContentPlatformModels.DataLoaderResponseSchema> keywords;
        PlatformClient.ApplicationClient applicationClient =
                ajiob2BFactory.getFyndClient().getApplicationClient();

        List<DataLoaderProperties> dataloaders = new ArrayList<>();


        //     Dataloader 1
        DataLoaderProperties dataloader1 = new DataLoaderProperties();
        dataloader1.setName("DMS_getCart_AjioB2B");
        dataloader1.setService("cart");
        dataloader1.setOperationId("getCart");
        dataloader1.setType("url");
        dataloader1.setUrl("/ext/dms-api/cart/detail");
        dataloaders.add(dataloader1);

        // Dataloader 2
        DataLoaderProperties dataloader2 = new DataLoaderProperties();
        dataloader2.setName("DMS_updateCart_AjioB2B");
        dataloader2.setService("cart");
        dataloader2.setOperationId("updateCart");
        dataloader2.setType("url");
        dataloader2.setUrl("/ext/dms-api/cart/detail");
        dataloaders.add(dataloader2);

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
                        .toList();

        return keywords;
    }

    public Object deleteDataLoader(String dataLoaderId) {
        ContentPlatformModels.DataLoaderResponseSchema keywords = null;
        try {
            PlatformClient.ApplicationClient applicationClient =
                    ajiob2BFactory.getFyndClient().getApplicationClient();
            keywords = applicationClient.content.deleteDataLoader(dataLoaderId);
        } catch (FDKServerResponseError fdkServerResponseError) {
            fdkServerResponseError.printStackTrace();
        } catch (FDKException e) {
            e.printStackTrace();
        }
        return keywords;
    }

    public Object setProxy() {
        PartnerPlatformModels.AddProxyReq addProxyReq = new PartnerPlatformModels.AddProxyReq();
        addProxyReq.setProxyUrl(proxyUrl);
        addProxyReq.setAttachedPath(attachedPath);
        PartnerPlatformModels.AddProxyResponse keywords = null;
        try {
            PlatformClient.ApplicationClient applicationClient =
                    ajiob2BFactory.getFyndClient().getApplicationClient();
            keywords = applicationClient.partner.addProxyPath(extId, addProxyReq);
        } catch (FDKServerResponseError | FDKException exception) {
//            log.error("error occurred while setting proxy", exception);
        }
//        log.error("Proxy set successfully :{}", keywords);
        return keywords;
    }
}
