package com.jio.dms.pricing.platform.controller;

import com.jio.dms.pricing.ajio.dispatcher.AjioFyndSearchDispatcher;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.exception.OperationFailedException;
import com.jio.dms.pricing.platform.model.ClientRequestDTO;
import com.jio.dms.pricing.platform.model.ClientResponseDTO;
import com.jio.dms.pricing.platform.model.ResponseDTO;
import com.jio.dms.pricing.platform.service.ClientService;
import java.util.logging.Level;

import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pricing/api/v1/client")
@AllArgsConstructor
public class ClientController {

  private ClientService<ClientRequestDTO, ClientResponseDTO> clientService;

  private static final Logger logger = LoggerFactory.getLogger(ClientController.class.getName());

  @PostMapping
  public ResponseEntity<ResponseDTO> onboard(@RequestParam String name) {
    try {
      ClientResponseDTO response =
          clientService.onboard(ClientRequestDTO.builder().name(name).build());
      return ResponseEntity.accepted()
          .body(
              ResponseDTO.builder()
                  .statusCode(CommonConstant.SUCCESS)
                  .message("Client Onboarded")
                  .data(response)
                  .build());
    } catch (OperationFailedException e) {
      logger.atError()
          .log(e.getMessage(), e);
      return ResponseEntity.badRequest()
          .body(
              ResponseDTO.builder()
                  .statusCode(CommonConstant.FAILURE)
                  .message(e.getMessage())
                  .build());
    } catch (Exception e) {
      logger.atError()
          .log(e.getMessage(), e);
      return ResponseEntity.internalServerError()
          .body(
              ResponseDTO.builder()
                  .statusCode(CommonConstant.FAILURE)
                  .message(e.getMessage())
                  .build());
    }
  }
}
