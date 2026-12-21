package com.hmg.notification.modules.csp.aws;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.env.OriginTrackedMapPropertySource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;

@Slf4j
@ActiveProfiles("test")
@SpringBootTest
@SpringBootConfiguration
class SecretPropertySourceConfigurerTest {

  @Autowired
  private Environment environment;

  private static final String SECRET_VALUE_JSON = """
      {
          "spring.datasource.url": "jdbc:mysql://localhost:3306/notification",
          "spring.datasource.username": "root",
          "spring.datasource.password": "rootpwd",
          "nhncloud.app-key": "testAppkey",
          "nhncloud.secret-key": "testSecretKey"
      }""";

  @TestConfiguration
  public static class TestConfig {

    @Bean
    @Primary
    public SecretsManagerClient secretsManagerClient() {
      SecretsManagerClient client = mock(SecretsManagerClient.class);
      when(client.getSecretValue(any(GetSecretValueRequest.class)))
          .thenReturn(GetSecretValueResponse.builder()
              .secretString(SECRET_VALUE_JSON)
              .build());
      return client;
    }

    @Bean
    public AwsProperties awsProperties() {
      AwsProperties properties = mock(AwsProperties.class);
      when(properties.configSecretName())
          .thenReturn("test/notification/application-test.yml");
      return properties;
    }

    @Bean
    public SecretPropertySourceConfigurer secretPropertySourceConfigurer() {
      return new SecretPropertySourceConfigurer();
    }
  }


  @Test
  public void propertyLoadTest_Success() {
    // (context already loaded)
    // then
    var propertySources = ((ConfigurableEnvironment) environment).getPropertySources();
    var yamlPropertySources = propertySources.stream()
        .filter(propertySource -> propertySource instanceof OriginTrackedMapPropertySource)
        .toList();

    assertThat(yamlPropertySources).size().isEqualTo(2);  // application.yaml, application-test.properties
    assertThat(yamlPropertySources)
        .flatMap(propertySource ->
            (((OriginTrackedMapPropertySource) propertySource).getSource().entrySet()))
        .allSatisfy(sourceEntry -> assertThat(sourceEntry.getValue()).isNotEqualTo("<secret>"))
        .size().isEqualTo(7); // application.yaml, application-test.properties contain 7 properties
  }
}