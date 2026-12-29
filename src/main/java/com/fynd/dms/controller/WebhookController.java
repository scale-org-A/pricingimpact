package com.fynd.dms.controller;

import com.fynd.extension.error.FdkWebhookHandlerNotFound;
import com.fynd.extension.error.FdkWebhookProcessError;
import com.fynd.extension.middleware.EventHandler;
import com.fynd.extension.model.EventMapProperties;
import com.fynd.extension.model.ExtensionProperties;
import com.fynd.extension.service.WebhookService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@RestController
public class WebhookController {

  private static final Logger logger = LoggerFactory.getLogger(WebhookController.class.getName());


  @Autowired WebhookService webhookService;

  @Autowired(required = false)
  Map<String, EventHandler> eventHandlerMap;

  @Autowired ExtensionProperties extensionProperties;

  @PostMapping(path = "/event/webhook")
  public void receiveWebhookProductEvents(HttpServletRequest httpServletRequest)
      throws IOException {
    logger.atInfo().log("PRODUCT CREATE : Received product create / update event");
    try {
      String responseBody =
          (String)
              httpServletRequest
                  .getReader()
                  .lines()
                  .collect(Collectors.joining(System.lineSeparator()));
      logger.atDebug()
        .addKeyValue("responseBody", responseBody)
          .log("Event received in receiveWebhookProductEvents");

      JSONObject response = new JSONObject(responseBody);
      String companyID = response.has("company_id") ? response.get("company_id").toString() : "";
      String applicationID =
          response.has("application_id") ? response.get("application_id").toString() : "";
      JSONObject event = response.getJSONObject("event");

      if (!event.getString("name").equals("ping")) {

        String var10000 = event.getString("name");
        String eventName = var10000 + "/" + event.getString("type");
        String eventCategory = event.has("category") ? event.getString("category") : "";
        String eventVersion = event.has("version") ? event.getString("version") : "";
        String instanceName = "";
        Iterator var12 = this.extensionProperties.getWebhook().getEventMap().iterator();

        while (true) {

          while (var12.hasNext()) {
            EventMapProperties eventMap = (EventMapProperties) var12.next();
            if (eventMap.getName().equals(eventName)
                && StringUtils.isNotEmpty(eventMap.getCategory())
                && eventMap.getCategory().equals(eventCategory)
                && StringUtils.isNotEmpty(eventMap.getVersion())
                && eventMap.getVersion().equals(eventVersion)) {
              instanceName = eventMap.getHandler();
            } else if ((!eventMap.getName().equals(eventName)
                    || !StringUtils.isEmpty(eventMap.getCategory()))
                && (!eventMap.getName().equals(eventName)
                    || !StringUtils.isEmpty(eventMap.getVersion()))) {
              if (eventMap.getName().equals(eventName) && StringUtils.isEmpty(eventCategory)
                  || eventMap.getName().equals(eventName) && StringUtils.isEmpty(eventVersion)) {
                instanceName = eventMap.getHandler();
              }
            } else {
              instanceName = eventMap.getHandler();
            }
          }

          if (StringUtils.isNotEmpty(instanceName)
              && Objects.nonNull(this.eventHandlerMap.get(instanceName))) {
            logger.atInfo()
                .addKeyValue("handlerInstance", instanceName)
                  .log("Handler chosen for execution");
            ((EventHandler) this.eventHandlerMap.get(instanceName))
                .handle(eventName, response, companyID, applicationID);
            return;
          }

          throw new FdkWebhookHandlerNotFound("Webhook handler not assigned: " + eventName);
        }
      }
    } catch (Exception var14) {
      logger.atError()
          .addKeyValue("message", var14.getMessage())
            .log("PRODUCT CREATE : Exception occurred during Pricing Webhook Event processing for product " + var14);
      throw new FdkWebhookProcessError(var14.getMessage());
    }
  }
}
