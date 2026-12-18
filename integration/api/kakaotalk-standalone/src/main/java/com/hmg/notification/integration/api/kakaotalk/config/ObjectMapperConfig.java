package com.hmg.notification.integration.api.kakaotalk.config;

import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;
import com.hmg.notification.base.common.api.privacy.MaskingSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class ObjectMapperConfig {

  @Primary
  @Bean
  public JsonMapper specificObjectMapper() {
    var module = new SimpleModule();
    module.addSerializer(String.class, new MaskingSerializer());

    return JsonMapper.builder()
        .addModule(module)
        .build();
  }
}
