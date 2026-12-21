package com.hmg.notification.backends.push.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class MessageJacksonConfig {

  @Primary
  @Bean("payloadObjectMapper")
  public JsonMapper payloadObjectMapper() {
    return JsonMapper.builder()
        .changeDefaultPropertyInclusion(
            v -> JsonInclude.Value.construct(Include.NON_NULL, Include.NON_NULL)
        )
        .build();
  }
}
