package com.hmg.notification.integration.batch.config;

import com.hmg.notification.modules.csp.aws.AwsProperties;
import org.mockito.Mockito;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;

@TestConfiguration
@EnableConfigurationProperties(AwsProperties.class)
@Profile("test")
public class AwsTestConfig {

  @Bean
  public SecretsManagerClient secretsManagerClient() {
    return Mockito.mock(SecretsManagerClient.class);
  }
}
