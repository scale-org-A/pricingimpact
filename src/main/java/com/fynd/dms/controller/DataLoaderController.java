package com.fynd.dms.controller;

import com.fynd.dms.service.DataLoaderService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@Slf4j
//@RestController
//@RequestMapping("/api")
public class DataLoaderController {

  @Autowired private DataLoaderService dataLoaderService;

  private static final Logger logger = LoggerFactory.getLogger(DataLoaderController.class.getName());


  @GetMapping()
  public ResponseEntity getDataLoaders(@RequestParam(name = "tenant_id") String tenantId) {

    logger.atInfo().addKeyValue("tenantId", tenantId)
        .log("REST request to get data loaders for tenant ID");
    return ResponseEntity.ok().body(dataLoaderService.getDataLoader(tenantId));
  }

  @PostMapping("/data-loaders")
  public ResponseEntity setDataLoader(@RequestParam(name = "tenant_id") String tenantId) {
    logger.atInfo().log("REST request to set data loader");
    return ResponseEntity.ok().body(dataLoaderService.setDataLoader(tenantId));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Object> setCategoryDataLoader(
      @PathVariable String id) {
    logger.atInfo().log("REST request to delete data loader");
    return ResponseEntity.ok().body(dataLoaderService.deleteDataLoader(null, id));
  }

  @PostMapping("/set-proxy")
  public ResponseEntity setProxy(@RequestParam(name = "tenant_id") String tenantId)
          throws IOException {
    logger.atInfo()
        .log("REST request to setProxy");
    return ResponseEntity.ok().body(dataLoaderService.setProxy(tenantId));
  }
}
