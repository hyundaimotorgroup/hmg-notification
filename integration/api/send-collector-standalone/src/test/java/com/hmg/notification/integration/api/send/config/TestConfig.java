package com.hmg.notification.integration.api.send.config;

import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import software.amazon.awssdk.regions.Region;

@TestConfiguration
public class TestConfig {

  @Bean
  public KafkaConsumer<String, String> kafkaConsumer(KafkaProperties kafkaProperties) {
    return new KafkaConsumer<>(kafkaProperties.buildConsumerProperties());
  }

  @Bean("awsAccountId")
  public String awsAccountId() {
    return "test-aws-account-id";
  }

  @Bean("awsRegion")
  public Region awsRegion() {
    return Region.AP_NORTHEAST_2;
  }
}
