//package com.jio.dms.pricing.platform.controller;
//
//import com.jio.dms.pricing.platform.constant.CommonConstant;
//import com.jio.dms.pricing.platform.exception.OperationFailedException;
//import com.jio.dms.pricing.platform.service.PlatformRulesService;
//import jakarta.servlet.http.HttpServletResponse;
//import lombok.AllArgsConstructor;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.security.core.Authentication;
//import org.springframework.web.bind.annotation.*;
//
//import java.io.File;
//import java.io.FileInputStream;
//import java.io.IOException;
//import java.util.Objects;
//
//@RestController
//@RequestMapping("/pricing/api/v1/file_downloads")
//@AllArgsConstructor
//public class FileDownloadsController {
//
//  private static final Logger logger = LoggerFactory.getLogger(FileDownloadsController.class.getName());
//  private PlatformRulesService platformRulesService;
//
//  @GetMapping(value = "/{tenant}/download/{status}")
//  public @ResponseBody byte[] downloadExcel(
//    Authentication authentication, HttpServletResponse response, @PathVariable String status, @PathVariable String tenant) throws OperationFailedException {
//    try {
//      response.setContentType(CommonConstant.XLSX_MIME_TYPE);
//
//      String headerKey = "Content-Disposition";
//      String headerValue = "attachment; filename=Rules.xls";
//
//      response.setHeader(headerKey, headerValue);
//
//      File file;
//
//      if (Objects.equals(status, "active")) {
//        file = platformRulesService.downloadActiveRules(tenant);
//      } else {
//        file = platformRulesService.downloadExpiredRules(tenant);
//      }
//
//      FileInputStream fl = new FileInputStream(file);
//      byte[] arr = new byte[(int) file.length()];
//      fl.read(arr);
//      fl.close();
//
//      return arr;
//    } catch (OperationFailedException | IOException e) {
//      logger.atError()
//        .log(e.getMessage(), e);
//      throw new OperationFailedException("error while downloading rules excel file");
//    }
//  }
//}
