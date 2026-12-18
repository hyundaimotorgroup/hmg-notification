package com.hmg.notification.infra.datasource.kafka;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.kafka.sender.KafkaSender;
import reactor.kafka.sender.SenderOptions;

@Configuration
@EnableConfigurationProperties({KafkaProperties.class})
public class KafkaConfig {

  @Bean
  public KafkaSender<String, Object> reactiveKafkaSender(KafkaProperties properties) {
    return KafkaSender.create(SenderOptions.create(properties.buildProducerProperties()));
  }
}