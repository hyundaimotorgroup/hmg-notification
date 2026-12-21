package com.hmg.notification.modules.csp.aws;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;

@Slf4j
@Component
public class ExternalAwsCredentialProvider {

  private final AwsProperties awsProperties;
  private final SecretsManagerClient secretsManagerClient;

  private static final ObjectMapper objectMapper = new ObjectMapper();
  private static final TypeReference<Map<String, String>> SECRETS_MANAGER_MAP_TYPE_REFERENCE = new TypeReference<>() {
  };
  private static final TypeReference<ExternalAwsPayerCredential> AWS_CREDENTIAL_TYPE_REFERENCE = new TypeReference<>() {
  };

  private static final String AWS_CREDENTIAL_KEY = "aws.payer.credential.%s";

  public ExternalAwsCredentialProvider(final AwsProperties awsProperties, final SecretsManagerClient secretsManagerClient) {
    this.awsProperties = awsProperties;
    this.secretsManagerClient = secretsManagerClient;
  }

  public ExternalAwsPayerCredential getAwsCredential(String cspPayer) {
    final String key = String.format(AWS_CREDENTIAL_KEY, cspPayer);

    try {
      final var configSecretResponse = this.secretsManagerClient.getSecretValue(GetSecretValueRequest.builder().secretId(this.awsProperties.configSecretName()).build());
      final var secretPropertyMap = objectMapper.readValue(configSecretResponse.secretString(), SECRETS_MANAGER_MAP_TYPE_REFERENCE);

      return objectMapper.readValue(secretPropertyMap.get(key), AWS_CREDENTIAL_TYPE_REFERENCE);

    } catch (Exception e) {
      throw AdminException.of(ErrorType.AWS_EXTERNAL_CREDENTIAL_ERROR.getMessage(), ErrorType.AWS_EXTERNAL_CREDENTIAL_ERROR);
    }

  }
}
