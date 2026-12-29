package com.fynd.dms.controller;

import com.fynd.extension.model.Extension;
import java.util.Collections;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

  @Autowired Extension extension;

  @GetMapping(value = "/_healthz", produces = "application/json")
  @ResponseBody
  public ResponseEntity<Map<String, String>> health() {
    return new ResponseEntity<>(Collections.singletonMap("status", "up"), HttpStatus.OK);
  }

  @GetMapping(value = "/_readyz", produces = "application/json")
  @ResponseBody
  public ResponseEntity<Map<String, String>> ready() {
    return new ResponseEntity<>(Collections.singletonMap("status", "ready"), HttpStatus.OK);
  }
}
