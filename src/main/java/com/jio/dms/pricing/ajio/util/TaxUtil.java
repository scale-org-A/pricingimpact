package com.jio.dms.pricing.ajio.util;

import com.fynd.dms.config.FyndClientConfig;
import com.fynd.dms.exception.DmsException;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.handler.external.ExternalClientHandler;
import com.jio.dms.pricing.platform.handler.external.taxengine.model.*;
import com.jio.dms.pricing.platform.handler.external.traffic.AuthTokenResponse;
import com.jio.dms.pricing.platform.handler.external.traffic.AuthTokenResponseWrapper;
import com.sdk.common.model.FDKException;
import com.sdk.common.model.FDKServerResponseError;
import com.sdk.platform.PlatformClient;
import com.sdk.platform.catalog.CatalogPlatformModels;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.*;

@Component
public class TaxUtil {

    @Value("${taxEngine.username}")
    private String username;

    @Value("${taxEngine.password}")
    private String password;

    @Value("${taxEngine.header.lob}")
    private String lob;

    @Value("${taxEngine.traffic.host}")
    private String trafficClientHost;

    @Value("${taxEngine.traffic.username}")
    private String trafficUsername;

    @Value("${taxEngine.traffic.password}")
    private String trafficPassword;

    @Value("${taxEngine.traffic.header.lob}")
    private String trafficLob;

    @Value("${taxEngine.traffic.header.tenantId}")
    private String trafficTenantId;

    @Value("${taxEngine.traffic.tax.endpoint}")
    private String trafficTaxEndpoint;

    @Value("${taxEngine.traffic.breakup.endpoint}")
    private String trafficBreakupEndpoint;

    @Value("${taxEngine.traffic.token.endpoint}")
    private String trafficTokenEndpoint;

    @Autowired
    private HttpService httpService;

    @Autowired
    private ExternalClientHandler<TaxEngineRequest, TaxEngineResponse> taxEngineClientHandler;

    @Autowired
    private FyndClientConfig platformClientConfig;
    private static final Logger logger = LoggerFactory.getLogger(TaxUtil.class.getName());

    public Double calculateTaxFromAjioDhan(Double wsp, String hsnCode) {
        Double taxPercentage = 0.0;
        TaxEngineRequest taxEngineRequest = TaxEngineRequest.builder().hsnTaxDetailRequest(List.of(
                        TaxEngineHsnRequest.builder()
                                .price(String.valueOf(wsp))
                                .hsnCode(hsnCode)
                                .orderLineNumber(CommonConstant.B2B)
                                .build()))
                .build();
        TaxEngineResponse taxEngineResponses = taxEngineClientHandler.call(taxEngineRequest);
        if (taxEngineResponses == null)
            return taxPercentage;
        List<TaxEngineHsnResponse> taxEngineHsnResponseList = taxEngineResponses.getTaxEngineHsnResponseList();
        if (!CollectionUtils.isEmpty(taxEngineHsnResponseList)) {
            taxPercentage = taxEngineHsnResponseList.get(0).getIgstPercentage();
        } else {
            logger.atError().log("GOT NULL RESPONSE FROM TAX ENGINE");
        }
        return taxPercentage;
    }

    public Double getUnitPriceWithoutTaxFromAjioDhan(Double unitMrpWithTax, String hsnCode, int quantity) {
        Double unitMrpWithoutTax = 0.0;
        try {
            unitMrpWithoutTax = unitMrpWithTax;
            TaxBreakUpRequest taxBreakUpRequest = TaxBreakUpRequest.builder()
                    .documentType("0001")
                    .tenantName("AJIO")
                    .orderLines(OrderLines.builder()
                            .orderLine(List.of(OrderLineDetails.builder()
                                    .fromState("KA")
                                    .toState("KA")
                                    .orderedQuantity(String.valueOf(quantity))
                                    .unitPrice(String.valueOf(unitMrpWithTax))
                                    .hsncode(hsnCode)
                                    .build()))
                            .build())
                    .build();

            TaxEngineRequest taxEngineRequest = TaxEngineRequest.builder().taxBreakUpRequest(taxBreakUpRequest).build();

            TaxEngineResponse taxEngineResponses = taxEngineClientHandler.getDetails(taxEngineRequest);
            if (taxEngineResponses == null)
                return unitMrpWithTax;
            TaxBreakUpResponse taxBreakUpResponse = taxEngineResponses.getTaxBreakUpResponse();
            OrderLines orderLinesResp = taxBreakUpResponse.getOrderLines();
            if (orderLinesResp != null) {
                List<OrderLineDetails> orderLineDetailsList = orderLinesResp.getOrderLine();
                if (!orderLineDetailsList.isEmpty()) {
                    OrderLineDetails orderLineDetails = orderLineDetailsList.get(0);
                    unitMrpWithoutTax = Double.valueOf(orderLineDetails.getNewUnitPrice());
                }
            }
        } catch (Exception e) {
            logger.atError().log("GOT error from tax engine" + e);
        }
        return unitMrpWithoutTax;
    }


    public Double getTaxFromTraffic(Double wsp, String hsnCode) {
        logger.atInfo().log("Fetching tax percentage for WSP: {} and hsnCode: {} from tax engine.", wsp, hsnCode);
        HttpHeaders headers = new HttpHeaders();
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(trafficClientHost + trafficTaxEndpoint);
        String authToken = generateAuthTokenSync();

        Map<String, List> request = new HashMap<>();
        List<TaxEngineHsnRequest> hsnTaxDetailRequest = new ArrayList<>();
        hsnTaxDetailRequest.add(
                TaxEngineHsnRequest.builder().price(String.valueOf(wsp)).hsnCode(hsnCode).orderLineNumber(CommonConstant.B2B).build());
        request.put(CommonConstant.HSN_TAX_DETAIL_REQUEST, hsnTaxDetailRequest);
        try {
            headers.add(CommonConstant.AUTHORIZATION, CommonConstant.BEARER + authToken);
            headers.add(CommonConstant.TENANT_ID, trafficTenantId);
            headers.add(CommonConstant.LOB, trafficLob);
            ParameterizedTypeReference<List<TaxEngineHsnResponse>> responseType = new ParameterizedTypeReference<List<TaxEngineHsnResponse>>() {
            };
            List<TaxEngineHsnResponse> response = httpService.post(uriBuilder.build().toUriString(), headers, request, responseType);
            return response.get(0).getIgstPercentage();
        } catch (Exception e) {
            logger.error("Error while trying to get the tax percentage: {}", e.getMessage(), e);
            return 0.0;
        }
    }

    public Double getBreakUpOfPriceFromTraffic(Double unitMrpWithTax, String hsnCode, int quantity) {
        logger.atInfo().log("calling tax Engine to get unit price without GST for mrp: {}, hsnCode: {} and quantity: {} ", unitMrpWithTax, hsnCode,
                quantity);
        Double unitMrpWithoutTax = unitMrpWithTax;
        HttpHeaders headers = new HttpHeaders();
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(trafficClientHost + trafficBreakupEndpoint);
        String authToken = generateAuthTokenSync();

        TaxBreakUpRequest request = TaxBreakUpRequest.builder().documentType(CommonConstant.DOCUMENT_TYPE)
                .tenantName(CommonConstant.AJIO)
                .orderLines(OrderLines.builder()
                        .orderLine(List.of(OrderLineDetails.builder()
                                .fromState("KA").toState("KA").orderedQuantity(String.valueOf(quantity))
                                .unitPrice(String.valueOf(unitMrpWithTax)).hsncode(hsnCode)
                                .build())).build())
                .build();
        try {
            headers.add(CommonConstant.AUTHORIZATION, CommonConstant.BEARER + authToken);
            headers.add(CommonConstant.TENANT_ID, trafficTenantId);
            headers.add(CommonConstant.LOB, trafficLob);
            TaxBreakUpResponse response = httpService.post(uriBuilder.build().toUriString(), headers, request, TaxBreakUpResponse.class);
            if (Objects.isNull(response)) {
                logger.info("No response received from tax engine. Returning mrp.");
                return unitMrpWithTax;
            }

            OrderLines orderLinesResp = response.getOrderLines();
            if (Objects.nonNull(orderLinesResp) && org.apache.commons.collections4.CollectionUtils.isNotEmpty(orderLinesResp.getOrderLine())) {
                logger.atInfo().log("Fetching unit MRP from order line items.");
                List<OrderLineDetails> orderLineDetailsList = orderLinesResp.getOrderLine();
                OrderLineDetails orderLineDetails = orderLineDetailsList.get(0);
                unitMrpWithoutTax = Double.valueOf(orderLineDetails.getNewUnitPrice());
                logger.atInfo().log("Unit MRP without tax of {} received for mrp: {}", unitMrpWithoutTax, unitMrpWithTax);
            }
        } catch (Exception e) {
            logger.error("Error while trying fetch the breakup of mrp: {}", e.getMessage(), e);
        }
        return unitMrpWithoutTax;
    }

    public String generateAuthTokenSync() {
        HttpHeaders headers = new HttpHeaders();
        headers.add(CommonConstant.LOB, lob);
        headers.add(CommonConstant.TENANT_ID, trafficTenantId);

        String url = trafficClientHost + trafficTokenEndpoint;
        Map<String, String> request = new HashMap<>();
        request.put(CommonConstant.USER_NAME, username);
        request.put(CommonConstant.PASSWORD, password);
        request.put(CommonConstant.LOGIN_TYPE, "EXT");

        try {
            AuthTokenResponseWrapper responseWrapper = httpService.post(url, headers, request, AuthTokenResponseWrapper.class);
            logger.info("[generateAuthTokenSync] response taxEngine client: {}", responseWrapper);
            AuthTokenResponse authTokenResponse = responseWrapper.getResult();
            return authTokenResponse.getAccessToken();
        } catch (Exception error) {
            logger.error("[TaxUtil] Error occurred while fetching auth token", error);
            throw new RuntimeException("Failed to fetch or refresh auth token", error);
        }
    }


    public Double getTaxFromFynd(String reportingHsnCode) throws FDKServerResponseError, FDKException {
        logger.info("Fetching tax information from Fynd.");
        PlatformClient platformClient = platformClientConfig.getAjioDistCompanyFyndClient().getPlatformClient();
        CatalogPlatformModels.HSNDataInsertV2 singleProductHSNCode = platformClient.catalog.getSingleProductHSNCode(reportingHsnCode);
        if (Objects.isNull(singleProductHSNCode) || CollectionUtils.isEmpty(singleProductHSNCode.getTaxes())) {
            throw new DmsException(" No tax information present in Fynd for the HSN Code: " + reportingHsnCode);
        }
        return singleProductHSNCode.getTaxes().get(0).getRate();

    }
}
