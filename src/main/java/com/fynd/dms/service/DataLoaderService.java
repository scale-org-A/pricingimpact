package com.fynd.dms.service;

//import com.fynd.dms.model.request.AjioProxyRequest;
import com.sdk.common.model.FDKException;
import com.sdk.common.model.FDKServerResponseError;

public interface DataLoaderService {

  Object getDataLoader(String tenantId);

  Object setDataLoader(String tenantId);

  Object getAjioDataLoader();

  Object setAjioDataLoader();

  Object deleteDataLoader(String tenantId, String id);

  Object deleteAjioDataLoader(String dataLoaderId);

  Object setProxy(String tenantId);

//  Object getAjioProxy() throws FDKServerResponseError, FDKException;

//  Object setAjioProxy(AjioProxyRequest ajioProxyRequest);

  Object deleteProxy() throws FDKServerResponseError, FDKException;
}
