package com.hmg.notification.integration.api.admin.config;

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
  public GroupedOpenApi adminApi() {
    return GroupedOpenApi.builder()
        .group("Admin")
        .pathsToMatch("/api/v1/admin/billing/**")
        .addOpenApiCustomizer(openApi -> {
          addSecuritySchemesToComponents(openApi);
          openApi.info(new Info().title("Admin API").version("v1"));
        })
        .build();
  }

  @Bean
  public GroupedOpenApi whatsappTemplateApi() {
    return GroupedOpenApi.builder()
        .group("WhatsApp")
        .pathsToMatch("/api/v2/management/whatsapp/**")
        .addOpenApiCustomizer(openApi -> {
          addSecuritySchemesToComponents(openApi);
          openApi.info(new Info().title("WhatsApp API").version("v2"));
        })
        .build();
  }

  @Bean
  public GroupedOpenApi rcsTemplateApi() {
    return GroupedOpenApi.builder()
        .group("RCS")
        .pathsToMatch("/api/v2/management/rcs/**")
        .addOpenApiCustomizer(openApi -> {
          addSecuritySchemesToComponents(openApi);
          openApi.info(new Info().title("RCS API").version("v2"));
        })
        .build();
  }

  private void addSecuritySchemesToComponents(OpenAPI openApi) {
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

    if (openApi.getComponents() == null) {
      openApi.setComponents(new Components());
    }

    openApi.getComponents()
        .addSecuritySchemes(
            HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER,
            apiKeySecurityScheme)
        .addSecuritySchemes(
            HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER,
            productIdSecurityScheme);
  }

}
