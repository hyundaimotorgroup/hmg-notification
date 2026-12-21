package com.hmg.notification.base.common.factory;

import tools.jackson.databind.json.JsonMapper;
import java.time.Duration;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class RestTemplateFactory {

  private final JsonMapper objectMapper;
  private static final Integer CONNECT_TIMEOUT_SECOND = 3;
  private static final Integer READ_TIMEOUT_SECOND = 3;

  public RestTemplateFactory(JsonMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  public RestTemplate create() {
    return create(CONNECT_TIMEOUT_SECOND, READ_TIMEOUT_SECOND);
  }

  public RestTemplate create(Integer connectTimeoutSecond, Integer readTimeoutSecond) {
    return new RestTemplateBuilder()
        .connectTimeout(Duration.ofSeconds(connectTimeoutSecond))
        .readTimeout(Duration.ofSeconds(readTimeoutSecond))
        .additionalMessageConverters(new JacksonJsonHttpMessageConverter(objectMapper))
        .build();
  }

}
