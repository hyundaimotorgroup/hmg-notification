package com.hmg.notification.integration.api.config;

import com.hmg.notification.base.web.auth.config.HeaderConstants;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

  @Bean
  public GroupedOpenApi pipelineApi() {
    return GroupedOpenApi.builder()
        .group("Pipeline API v1")
        .pathsToMatch("/api/v1/pipeline/**")
        //        .packagesToScan("com.hmg.notification.integration.api.v1.pipeline")
        .build();
  }

  @Bean
  public GroupedOpenApi whatsAppApi() {
    return GroupedOpenApi.builder()
        .group("Send API v2")
        .pathsToMatch("/api/v2/send/**")
        //        .packagesToScan("com.hmg.notification.integration.api.v2.whatsapp")
        .build();
  }

  @Bean
  public OpenAPI openAPI() {
    final var apiKeySecurityScheme = new SecurityScheme()
        .name(HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER)
        .type(SecurityScheme.Type.APIKEY)
        .in(SecurityScheme.In.HEADER)
        .description("API key");
    final var productIdSecurityScheme = new SecurityScheme()
        .name(HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER)
        .type(SecurityScheme.Type.APIKEY)
        .in(SecurityScheme.In.HEADER)
        .description("Product ID");
    final var components = new Components()
        .addSecuritySchemes(HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER,
            apiKeySecurityScheme)
        .addSecuritySchemes(HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER,
            productIdSecurityScheme);
    return new OpenAPI()
        .components(components)
        .info(new Info().title("Send API").version("v1"));
  }

}
