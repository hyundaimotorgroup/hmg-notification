package com.hmg.notification.base.domain.event.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;

@Configuration(value = "eventSubscriptionKafkaConfig")
@EnableConfigurationProperties({KafkaProperties.class})
public class KafkaConfig {

  @Primary
  @Bean
  public KafkaTemplate<String, Object> kafkaTemplate(
      final ProducerFactory<String, Object> kafkaProducerFactory) {
    return new KafkaTemplate<>(kafkaProducerFactory);
  }

  @Bean("eventSubscriptionTemplate")
  public KafkaTemplate<String, Object> eventSubscriptionTemplate(
      final KafkaProperties properties) {
    final var producerFactory =
        new DefaultKafkaProducerFactory<String, Object>(properties.buildProducerProperties());
    producerFactory.setValueSerializer(new JacksonJsonSerializer<>().noTypeInfo());

    return new KafkaTemplate<>(producerFactory);
  }

}
