package com.jio.dms.pricing.netmeds.service.impl;

import com.fynd.dms.config.FyndClientConfig;
import com.fynd.dms.service.FyndFDKService;
import com.fynd.dms.util.DmsApiHeadersUtil;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.service.FyndFdkService;
import com.sdk.common.RetrofitServiceFactory;
import com.sdk.common.model.FDKException;
import com.sdk.common.model.FDKServerResponseError;
import com.sdk.platform.PlatformClient;
import com.sdk.platform.filestorage.FileStoragePlatformModels;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import okhttp3.RequestBody;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.PUT;
import retrofit2.http.Url;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.security.InvalidParameterException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import static com.fynd.dms.constants.CommonConstants.AWS_NAMESPACE;
import static com.fynd.dms.constants.CommonConstants.EXTENSION_SLUG;

@Slf4j
@Component
@Qualifier("FyndFDKNetmedsServiceImpl")
public class FyndFDKNetmedsServiceImpl implements FyndFdkService {

  private static final Logger logger = LoggerFactory.getLogger(FyndFDKNetmedsServiceImpl.class.getName());
  private static final RetrofitServiceFactory retrofitServiceFactory = new RetrofitServiceFactory();
  @Autowired
  FyndClientConfig platformClientConfig;
  @Autowired
  DmsApiHeadersUtil dmsApiHeadersUtil;

  @Override
  public String uploadTemplateToCloud(
    HttpServletRequest request, String filename, String contentType, byte[] file) {
    String url;
    try {
      String tenantId = dmsApiHeadersUtil.getTenantIdFromRequest(request);
      url =
        fileUpload(
          tenantId,
          filename,
          contentType,
          file.length,
          AWS_NAMESPACE,
          file,
          EXTENSION_SLUG,
          null)
          .get();
    } catch (Exception e) {
      logger.atError()
        .log("Failed to upload file", e);
      throw new RuntimeException(e);
    }
    logger.atInfo().addKeyValue("url", url).log();
    return url;
  }

  @Async
  public CompletableFuture<String> fileUpload(
    String tenantId,
    String fileName,
    String contentType,
    int size,
    String namespace,
    byte[] bytes,
    String extensionSlug,
    Method method)
    throws IOException, InvocationTargetException, IllegalAccessException, FDKException,
    FDKServerResponseError {
    PlatformClient platformClient =
      platformClientConfig.getNetmedsCompanyFyndClient().getPlatformClient();
    FyndFDKNetmedsServiceImpl.AwsApiList awsApiList = getOrGenerateAwsApiList(platformClient.getConfig().getDomain());
    if (StringUtils.isNotEmpty(fileName)
      && StringUtils.isNotEmpty(contentType)
      && StringUtils.isNotEmpty(namespace)) {
      FileStoragePlatformModels.StartRequest startRequest =
        new FileStoragePlatformModels.StartRequest();
      startRequest.setFileName(fileName);
      startRequest.setContentType(contentType);
      startRequest.setSize(size);
//			startRequest.setParams(
//				FyndFileUploadParamsRequest.builder().extension_slug(extensionSlug).build());
//			startRequest.setParams(new FileStoragePlatformModels.Params(extensionSlug));
      HashMap<String, Object> params = new HashMap();
      params.put("extension_slug", extensionSlug);
      startRequest.setParams(params);
      FileStoragePlatformModels.StartResponse startResponse =
        platformClient.fileStorage.startUpload(namespace, startRequest);
      String cdnUrl = startResponse.getCdn().getUrl();
      String uploadUrl = startResponse.getUpload().getUrl();
      if (StringUtils.isNotEmpty(cdnUrl)
        && StringUtils.isNotEmpty(uploadUrl)
        && Objects.nonNull(bytes)) {
        String contentTypeFromResponse =
          StringUtils.isNotEmpty(startResponse.getContentType())
            ? startResponse.getContentType()
            : "";
        awsApiList
          .updateAWSMedia(
            contentTypeFromResponse,
            uploadUrl,
            RequestBody.create(okhttp3.MediaType.parse(contentTypeFromResponse), bytes))
          .execute();
        FileStoragePlatformModels.CompleteResponse completeResponse =
          platformClient.fileStorage.completeUpload(namespace, startResponse);
        if (method == null) {
          return CompletableFuture.completedFuture(completeResponse.getCdn().getUrl());
        }
        method.invoke(null, completeResponse.getCdn().getUrl());
      }
    }
    throw new InvalidParameterException();
  }

  private FyndFDKNetmedsServiceImpl.AwsApiList getOrGenerateAwsApiList(String baseUrl) {
    FyndFDKNetmedsServiceImpl.AwsApiList awsApiList = null;
    synchronized (FyndFDKService.class) {
      awsApiList =
        retrofitServiceFactory.createService(baseUrl, AwsApiList.class, new ArrayList<>());
    }
    return awsApiList;
  }

  public List<String> getSignUrlsForPermanentUrls(
    String tenantId, List<String> urlList, Integer seconds)
    throws IOException, FDKException, FDKServerResponseError {
    PlatformClient platformClient =
      platformClientConfig.getNetmedsCompanyFyndClient().getPlatformClient();
    FileStoragePlatformModels.SignUrlRequest request =
      new FileStoragePlatformModels.SignUrlRequest();
    request.setUrls(urlList);
    request.setExpiry(seconds);
    FileStoragePlatformModels.SignUrlResponse response =
      platformClient.fileStorage.getSignUrls(request);
    return response
      .getUrls()
      .stream()
      .map(FileStoragePlatformModels.Urls::getSignedUrl)
      .collect(Collectors.toList());
  }

  public String getType() {
    return CommonConstant.NETMEDS;
  }

  interface AwsApiList {
    @PUT
    Call<Void> updateAWSMedia(
      @Header("Content-type") String header, @Url String url, @Body RequestBody file);
  }
}

