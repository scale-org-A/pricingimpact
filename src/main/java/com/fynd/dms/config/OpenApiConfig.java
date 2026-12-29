package com.fynd.dms.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@OpenAPIDefinition(
    info =
        @Info(
            title = "DMS Service",
            version = "v1",
            description = "This documentation app provides REST APIs"),
    servers = {
      @Server(url = "http://localhost:5051/", description = "DMS Service (Local)"),
      @Server(
          url = "https://jio-dms-service.extensions.jmpx3.de/",
          description = "DMS Service (Dev)")
    })
@Configuration
public class OpenApiConfig {

  // Type in the url in browser
  // http://localhost:5051/swagger-ui/index.html
  // https://jio-dms-service.extensions.jmpx3.de/swagger-ui/index.html
}
