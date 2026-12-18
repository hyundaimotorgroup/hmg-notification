package com.hmg.notification.integration.api.send.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SendCollectorConfig {


  @Bean("collectorId")
  public Long collectorId() {
    return System.currentTimeMillis();
  }
}