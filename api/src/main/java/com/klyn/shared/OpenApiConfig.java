package com.klyn.shared;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
  @Bean
  OpenAPI klynOpenApi() {
    return new OpenAPI()
        .info(new Info().title("Klyn API").version("v1")
            .description("Klyn first manual-finance slice API. Money values are decimal strings in BRL."))
        .servers(List.of(new Server().url("http://localhost:8080").description("Local development server")));
  }
}
