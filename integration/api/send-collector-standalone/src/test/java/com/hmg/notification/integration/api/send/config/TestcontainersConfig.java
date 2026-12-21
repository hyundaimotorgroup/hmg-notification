package com.hmg.notification.integration.api.send.config;

import com.redis.testcontainers.RedisContainer;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfig {

  private static final RedisContainer redisContainer =
      new RedisContainer(DockerImageName.parse("redis:7.4.0-alpine"));

  private static final KafkaContainer kafkaContainer =
      new KafkaContainer(DockerImageName.parse("apache/kafka-native:3.8.0"));

  private static final MySQLContainer<?> mySQLContainer = new MySQLContainer<>(DockerImageName.parse("mysql:8.0.40"))
      .withUsername("myUsername")
      .withPassword("myPassword")
      .withDatabaseName("notification");

  static {
    if (DockerClientFactory.instance().isDockerAvailable()) {
      redisContainer.start();
      kafkaContainer.start();
      mySQLContainer.start();
    }
  }

  @Bean
  GenericContainer<?> redisContainer() {
    return redisContainer;
  }

  @Bean
  KafkaContainer kafkaContainer() {
    return kafkaContainer;
  }

  @Bean
  MySQLContainer<?> mySQLContainer() {
    return mySQLContainer;
  }

  @Bean
  public DynamicPropertyRegistrar testcontainersDynamicPropertyRegistrar() {
    return registry -> {
      if (!DockerClientFactory.instance().isDockerAvailable()) {
        return;
      }
      registry.add("spring.kafka.bootstrap-servers", kafkaContainer::getBootstrapServers);
      registry.add("spring.data.redis.host", redisContainer::getHost);
      registry.add("spring.data.redis.port", redisContainer::getFirstMappedPort);

      registry.add("spring.datasource.primary.name", () -> "primary");
      registry.add("spring.datasource.primary.driver-class-name", () -> "com.mysql.cj.jdbc.Driver");
      registry.add("spring.datasource.primary.url", mySQLContainer::getJdbcUrl);
      registry.add("spring.datasource.primary.username", mySQLContainer::getUsername);
      registry.add("spring.datasource.primary.password", mySQLContainer::getPassword);

      registry.add("spring.datasource.replica.name", () -> "replica");
      registry.add("spring.datasource.replica.driver-class-name", () -> "com.mysql.cj.jdbc.Driver");
      registry.add("spring.datasource.replica.url", mySQLContainer::getJdbcUrl);
      registry.add("spring.datasource.replica.username", mySQLContainer::getUsername);
      registry.add("spring.datasource.replica.password", mySQLContainer::getPassword);

      registry.add("spring.datasource.admin.name", () -> "admin");
      registry.add("spring.datasource.admin.driver-class-name", () -> "com.mysql.cj.jdbc.Driver");
      registry.add("spring.datasource.admin.url", mySQLContainer::getJdbcUrl);
      registry.add("spring.datasource.admin.username", mySQLContainer::getUsername);
      registry.add("spring.datasource.admin.password", mySQLContainer::getPassword);
    };
  }
}
