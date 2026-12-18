package com.hmg.notification.modules.csp.aws.clients;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.model.applications.ApplicationResult;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayer;
import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.ErrorType;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.sts.StsClient;
import software.amazon.awssdk.services.sts.auth.StsAssumeRoleCredentialsProvider;
import software.amazon.awssdk.services.sts.model.AssumeRoleRequest;
import software.amazon.awssdk.services.sts.model.StsException;

@ConditionalOnProperty(value = "hmg-notification.aws.s3.enabled", havingValue = "true")
@Component
@Slf4j
public class AwsS3ClientFactory implements AwsClientFactory<S3Client> {

  private final StsClient stsClient;
  private final AwsPayerIdentity defaultPayerIdentity;
  private final ConcurrentMap<AwsPayerIdentity, S3Client> s3Clients = new ConcurrentHashMap<>();

  AwsS3ClientFactory(
      final StsClient stsClient,
      final Region awsRegion,
      final String awsAccountId) {
    this.stsClient = stsClient;
    this.defaultPayerIdentity = new AwsPayerIdentity(awsAccountId, awsRegion.toString());
    for (final var region : ApplicationRegion.values()) {
      final var s3Client = S3Client.builder()
          .region(Region.of(region.getAwsForm()))
          .build();
      s3Clients.put(new AwsPayerIdentity(awsAccountId, region.getAwsForm()), s3Client);
    }
  }

  public S3Client getClient(final ApplicationResult application) {
    final var identity = AwsPayerIdentity.of(application.vendorPayer(), application.applicationRegion().getAwsForm());

    return getClient(identity);
  }

  public S3Client getClient(final VendorPayer vendorPayer, final ApplicationRegion region) {
    final var identity = AwsPayerIdentity.of(vendorPayer, region.getAwsForm());

    return getClient(identity);
  }

  public S3Client getClient(final String arn) {
    final var identity = AwsPayerIdentity.of(arn);

    return getClient(identity);
  }

  private S3Client getClient(final AwsPayerIdentity identity) {
    if (s3Clients.containsKey(identity)) {
      return s3Clients.get(identity);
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

    final var s3Client = S3Client.builder()
        .region(Region.of(identity.region()))
        .credentialsProvider(StsAssumeRoleCredentialsProvider.builder()
            .stsClient(stsClient)
            .refreshRequest(assumeRoleRequest)
            .build())
        .build();
    s3Clients.put(identity, s3Client);

    return s3Client;
  }

  public S3Client getDefaultClient() {
    return s3Clients.get(defaultPayerIdentity);
  }

}
