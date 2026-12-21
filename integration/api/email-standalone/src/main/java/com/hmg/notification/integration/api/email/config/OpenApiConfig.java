package com.hmg.notification.integration.api.email.config;

import com.hmg.notification.base.web.auth.config.HeaderConstants;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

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
    final var sectorSecurityScheme = new SecurityScheme()
        .name(HeaderConstants.X_HMG_NOTIFICATION_SECTORS_HEADER)
        .type(SecurityScheme.Type.APIKEY)
        .in(SecurityScheme.In.HEADER)
        .description("Product ID");
    final var components = new Components()
        .addSecuritySchemes(
            HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER,
            apiKeySecurityScheme)
        .addSecuritySchemes(
            HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER,
            productIdSecurityScheme)
        .addSecuritySchemes(
            HeaderConstants.X_HMG_NOTIFICATION_SECTORS_HEADER,
            sectorSecurityScheme
        );
    return new OpenAPI()
        .components(components)
        .info(new Info().title("Admin API").version("v1"));
  }

}
