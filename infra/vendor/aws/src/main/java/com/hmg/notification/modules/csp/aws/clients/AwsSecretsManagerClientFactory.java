package com.hmg.notification.modules.csp.aws.clients;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.model.applications.ApplicationResult;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayer;
import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.ErrorType;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.sts.StsClient;
import software.amazon.awssdk.services.sts.auth.StsAssumeRoleCredentialsProvider;
import software.amazon.awssdk.services.sts.model.AssumeRoleRequest;
import software.amazon.awssdk.services.sts.model.StsException;

@Component
@Slf4j
public class AwsSecretsManagerClientFactory implements AwsClientFactory<SecretsManagerClient> {

  private final StsClient stsClient;
  private final AwsPayerIdentity defaultPayerIdentity;
  private final ConcurrentMap<AwsPayerIdentity, SecretsManagerClient> secretsManagerClients = new ConcurrentHashMap<>();

  AwsSecretsManagerClientFactory(
      final StsClient stsClient,
      final Region awsRegion,
      final String awsAccountId) {
    this.stsClient = stsClient;
    this.defaultPayerIdentity = new AwsPayerIdentity(awsAccountId, awsRegion.toString());
    for (final var region : ApplicationRegion.values()) {
      final var secretsManagerClient = SecretsManagerClient.builder()
          .region(Region.of(region.getAwsForm()))
          .build();
      secretsManagerClients.put(new AwsPayerIdentity(awsAccountId, region.getAwsForm()), secretsManagerClient);
    }
  }

  public SecretsManagerClient getClient(final ApplicationResult application) {
    final var identity = AwsPayerIdentity.of(application.vendorPayer(), application.applicationRegion().getAwsForm());

    return getClient(identity);
  }

  public SecretsManagerClient getClient(final VendorPayer vendorPayer, final ApplicationRegion region) {
    final var identity = AwsPayerIdentity.of(vendorPayer, region.getAwsForm());

    return getClient(identity);
  }

  public SecretsManagerClient getClient(final String arn) {
    final var identity = AwsPayerIdentity.of(arn);

    return getClient(identity);
  }

  private SecretsManagerClient getClient(final AwsPayerIdentity identity) {
    if (secretsManagerClients.containsKey(identity)) {
      return secretsManagerClients.get(identity);
    }

    final var assumeRoleRequest = AssumeRoleRequest.builder()
        .roleArn(AwsArnUtils.assumeRoleArn(identity).toString())
        .roleSessionName(AwsArnUtils.ASSUME_ROLE_SESSION_NAME)
        .build();

    try {
      final var response = stsClient.assumeRole(assumeRoleRequest);
      log.info("assumeRole response: {}", response);
    } catch (final StsException e) {
      throw AwsException.of(ErrorType.AWS_IAM_ASSUME_ROLE_NOT_CONFIGURED_ERROR, e);
    }

    final var secretsManagerClient = SecretsManagerClient.builder()
        .region(Region.of(identity.region()))
        .credentialsProvider(StsAssumeRoleCredentialsProvider.builder()
            .stsClient(stsClient)
            .refreshRequest(assumeRoleRequest)
            .build())
        .build();
    secretsManagerClients.put(identity, secretsManagerClient);

    return secretsManagerClient;
  }

  public SecretsManagerClient getDefaultClient() {
    return secretsManagerClients.get(defaultPayerIdentity);
  }

}
