package com.jio.dms.pricing.platform.controller;

import com.jio.dms.pricing.ajio.dispatcher.AjioFyndSearchDispatcher;
import com.jio.dms.pricing.platform.constant.CommonConstant;
import com.jio.dms.pricing.platform.model.ResponseDTO;
import com.jio.dms.pricing.platform.repository.model.StateMaster;
import com.jio.dms.pricing.platform.service.MasterDataService;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/pricing/api/v1/master-data")
@AllArgsConstructor
public class MasterDataController {

    private MasterDataService masterDataService;

    private static final Logger logger = LoggerFactory.getLogger(MasterDataController.class.getName());

    @GetMapping(value = "/states", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ResponseDTO> getStates() {
        try {

            List<StateMaster> states = masterDataService.getStates();
            return ResponseEntity.ok()
                    .body(
                            ResponseDTO.builder()
                                    .statusCode(CommonConstant.SUCCESS)
                                    .data(states)
                                    .message("Successfully fetched the states")
                                    .build());
        } catch (Exception e) {
            return ResponseEntity.ok()
                    .body(
                            ResponseDTO.builder()
                                    .statusCode(CommonConstant.FAILURE)
                                    .message("Failed to fetch the states")
                                    .build());
        }
    }
}
