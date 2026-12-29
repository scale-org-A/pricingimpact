package com.jio.dms.pricing.ajio.ingestor.webhook;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jio.dms.pricing.ajio.model.AjioPricingDTO;
import com.jio.dms.pricing.ajio.model.VMSDataDTO;
import com.jio.dms.pricing.ajio.model.VMSPricingDTO;
import com.jio.dms.pricing.platform.orchestrator.OrchestratorFactory;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ContextConfiguration(classes = {AjioPriceDataConsumer.class})
@ExtendWith(SpringExtension.class)
class AjioPriceDataConsumerTest {
  @Autowired private AjioPriceDataConsumer ajioPriceDataConsumer;

  @MockBean private OrchestratorFactory<AjioPricingDTO, Boolean> orchestratorFactory;

  /** Method under test: {@link AjioPriceDataConsumer#consume(VMSDataDTO)} */
  @Test
  void testConsume() throws Exception {
    VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory inventory =
        new VMSPricingDTO.ListingPriceInfo.ListingBody.ListingInventory();
    inventory.setFulfillmentTypeOfSeller("Fulfillment Type Of Seller");
    inventory.setJiooCode("Jioo Code");
    inventory.setPrice(new ArrayList<>());
    inventory.setProductCode("productCode");
    inventory.setSellerPackVariantPrices(new ArrayList<>());

    VMSPricingDTO.ListingPriceInfo.ListingBody body =
        new VMSPricingDTO.ListingPriceInfo.ListingBody();
    body.setInventory(inventory);
    body.setInventoryChanged(true);
    body.setPriceChanged(true);

    VMSPricingDTO.ListingPriceInfo.ListingHeader header =
        new VMSPricingDTO.ListingPriceInfo.ListingHeader();
    header.setRequestId("42");

    VMSPricingDTO.ListingPriceInfo listingPriceInfo = new VMSPricingDTO.ListingPriceInfo();
    listingPriceInfo.setBody(body);
    listingPriceInfo.setHeader(header);

    VMSPricingDTO price = new VMSPricingDTO();
    price.setListingPriceInfo(listingPriceInfo);

    VMSDataDTO vmsDataDTO = new VMSDataDTO();
    vmsDataDTO.setPrice(price);
    String content = (new ObjectMapper()).writeValueAsString(vmsDataDTO);
    MockHttpServletRequestBuilder requestBuilder =
        MockMvcRequestBuilders.get("/dms/pricing/webhook/api/v1/ajio")
            .contentType(MediaType.APPLICATION_JSON)
            .content(content);
    ResultActions actualPerformResult =
        MockMvcBuilders.standaloneSetup(ajioPriceDataConsumer).build().perform(requestBuilder);
    actualPerformResult.andExpect(MockMvcResultMatchers.status().is(405));
  }
}
