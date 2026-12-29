package com.jio.dms.pricing.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doThrow;

import com.jio.dms.pricing.ajio.service.RulesService;
import com.jio.dms.pricing.platform.controller.RulesController;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.model.PricesRequestDTO;
import com.jio.dms.pricing.platform.model.PricesResponseDTO;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class RulesControllerTest {

  @Mock private RulesService service;

  @InjectMocks private RulesController controller;

  @Test
  void test_getAllWarranties_success() throws OperationFailedException {
    PricesResponseDTO dto = PricesResponseDTO.builder().build();
    Mockito.when(
            service.getPrices(
                PricesRequestDTO.builder().type("test").merchantId("1").jioCode("11").build()))
        .thenReturn(dto);
    ResponseEntity<PricesResponseDTO> result = controller.getPrices("test", "1", "11", null);
    assertEquals("200 OK", result.getStatusCode().toString());
  }

  @Test
  void test_getAllWarranties_success2() throws OperationFailedException {
    PricesResponseDTO dto = PricesResponseDTO.builder().priceInfo(Collections.emptyList()).build();
    Mockito.when(
            service.getPrices(
                PricesRequestDTO.builder().type("test").merchantId("1").jioCode("11").build()))
        .thenReturn(dto);
    ResponseEntity<PricesResponseDTO> result = controller.getPrices("test", "1", "11", null);
    assertEquals(dto.getPriceInfo(), Collections.emptyList());
  }

  @Test
  void test_getAllWarranties_throwsIllegalArgument() throws OperationFailedException {
    doThrow(new IllegalArgumentException())
        .when(service)
        .getPrices(PricesRequestDTO.builder().type("test").merchantId("1").jioCode("11").build());
    ResponseEntity<PricesResponseDTO> result = controller.getPrices("test", "1", "11",null);
    assertEquals(result.getBody().getPriceInfo(), null);
  }

  @Test
  void test_getAllWarranties_throwsRunTimeError() throws OperationFailedException {
    doThrow(new RuntimeException("some error"))
        .when(service)
        .getPrices(PricesRequestDTO.builder().type("test").merchantId("1").jioCode("11").build());
    ResponseEntity<PricesResponseDTO> result = controller.getPrices("test", "1", "11", null);
    assertEquals(result.getBody().getPriceInfo(), null);
  }
}
