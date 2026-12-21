package com.hmg.notification.integration.api.push.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PushStandaloneConfig {

  @Bean("collectorId")
  public Long collectorId() {
    return System.currentTimeMillis();
  }

}
