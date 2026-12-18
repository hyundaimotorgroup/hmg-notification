package com.hmg.notification.modules.csp.aws;

import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.modules.csp.aws.clients.AwsSecretsManagerClientFactory;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.apache.commons.collections4.MapUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Component
public class SecretProperties {

  private static final TypeReference<ConcurrentMap<String, String>> SECRETS_MANAGER_TYPE_REFERENCE = new TypeReference<>() {};

  private final SecretsManagerClient secretsManagerClient;
  private final AwsProperties awsProperties;
  private final ObjectMapper objectMapper;

  private ConcurrentMap<String, String> secretsMap;

  public SecretProperties(
      final AwsSecretsManagerClientFactory secretsManagerClientFactory,
      final AwsProperties awsProperties,
      final ObjectMapper objectMapper
  ) {
    this.secretsManagerClient = secretsManagerClientFactory.getDefaultClient();
    this.awsProperties = awsProperties;
    this.objectMapper = objectMapper;
    this.secretsMap = new ConcurrentHashMap<>();
    refresh();
  }

  @Scheduled(fixedDelayString = "${aws.refresh-time:600000}")
  void refresh() {
    try {
      var configSecretResponse = secretsManagerClient.getSecretValue(
          GetSecretValueRequest.builder()
              .secretId(awsProperties.configSecretName())
              .build()
      );

      var newSecretsMap = objectMapper.readValue(
          configSecretResponse.secretString(),
          SECRETS_MANAGER_TYPE_REFERENCE
      );

      if (MapUtils.isNotEmpty(newSecretsMap))
        secretsMap = newSecretsMap;

    } catch (Exception e) {
      throw AdminException.of(ErrorType.AWS_EXTERNAL_CREDENTIAL_ERROR.getMessage(), ErrorType.AWS_EXTERNAL_CREDENTIAL_ERROR, e);
    }
  }

  public <T> T getSecret(String key, TypeReference<T> type) {
    try {
      var value = secretsMap.get(key);

      if (value == null) {
        throw AdminException.of(ErrorType.AWS_EXTERNAL_CREDENTIAL_ERROR.getMessage(), ErrorType.AWS_EXTERNAL_CREDENTIAL_ERROR);
      }

      return objectMapper.readValue(value, type);
    } catch (Exception e) {
      throw AdminException.of(ErrorType.AWS_EXTERNAL_CREDENTIAL_ERROR.getMessage(), ErrorType.AWS_EXTERNAL_CREDENTIAL_ERROR);
    }
  }
}
