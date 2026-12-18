package com.hmg.notification.integration.api.webhook.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

@Configuration
public class ObjectMapperConfig {

  @Primary
  @Bean
  public JsonMapper specificObjectMapper() {
    var module = new SimpleModule();

    return JsonMapper.builder()
        .addModule(module)
        .build();
  }
}
