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
import software.amazon.awssdk.core.retry.RetryPolicy;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sesv2.SesV2Client;
import software.amazon.awssdk.services.sts.StsClient;
import software.amazon.awssdk.services.sts.auth.StsAssumeRoleCredentialsProvider;
import software.amazon.awssdk.services.sts.model.AssumeRoleRequest;
import software.amazon.awssdk.services.sts.model.StsException;

@ConditionalOnProperty(value = "hmg-notification.aws.ses.enabled", havingValue = "true")
@Component
@Slf4j
public class AwsSesClientFactory implements AwsClientFactory<SesV2Client> {

  private final StsClient stsClient;
  private final AwsPayerIdentity defaultPayerIdentity;
  private final ConcurrentMap<AwsPayerIdentity, SesV2Client> sesV2Clients = new ConcurrentHashMap<>();

  AwsSesClientFactory(
      final StsClient stsClient,
      final Region awsRegion,
      final String awsAccountId) {
    this.stsClient = stsClient;
    this.defaultPayerIdentity = new AwsPayerIdentity(awsAccountId, awsRegion.toString());
    for (final var region : ApplicationRegion.values()) {
      final var sesV2Client = SesV2Client.builder()
          .region(Region.of(region.getAwsForm()))
          .overrideConfiguration(builder -> builder.retryPolicy(RetryPolicy.none()))
          .build();
      sesV2Clients.put(new AwsPayerIdentity(awsAccountId, region.getAwsForm()), sesV2Client);
    }
  }

  public SesV2Client getClient(final ApplicationResult application) {
    final var identity = AwsPayerIdentity.of(application.vendorPayer(), application.applicationRegion().getAwsForm());

    return getClient(identity);
  }

  public SesV2Client getClient(final VendorPayer vendorPayer, final ApplicationRegion region) {
    final var identity = AwsPayerIdentity.of(vendorPayer, region.getAwsForm());

    return getClient(identity);
  }

  public SesV2Client getClient(final String arn) {
    final var identity = AwsPayerIdentity.of(arn);

    return getClient(identity);
  }

  private SesV2Client getClient(final AwsPayerIdentity identity) {
    if (sesV2Clients.containsKey(identity)) {
      return sesV2Clients.get(identity);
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

    final var sesV2Client = SesV2Client.builder()
        .region(Region.of(identity.region()))
        .credentialsProvider(StsAssumeRoleCredentialsProvider.builder()
            .stsClient(stsClient)
            .refreshRequest(assumeRoleRequest)
            .build())
        .overrideConfiguration(builder -> builder.retryPolicy(RetryPolicy.none()))
        .build();
    sesV2Clients.put(identity, sesV2Client);

    return sesV2Client;
  }

  public SesV2Client getDefaultClient() {
    return sesV2Clients.get(defaultPayerIdentity);
  }

}
