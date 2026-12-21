package com.hmg.notification.modules.csp.aws;

import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.ErrorType;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.client.config.ClientOverrideConfiguration.Builder;
import software.amazon.awssdk.core.retry.RetryPolicy;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.regions.providers.DefaultAwsRegionProviderChain;
import software.amazon.awssdk.services.pinpointsmsvoicev2.PinpointSmsVoiceV2Client;
import software.amazon.awssdk.services.s3.model.Bucket;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.sesv2.SesV2Client;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sts.StsClient;

@Configuration
@EnableConfigurationProperties({AwsProperties.class})
@Profile("!test")
public class AwsConfig {

  @Bean
  public Region awsRegion(final AwsProperties properties) {
    if (properties.useSystemDefault()) {
      return DefaultAwsRegionProviderChain.builder().build().getRegion();
    } else {
      return Region.of(properties.region());
    }
  }

  @Bean
  public String awsAccountId(final StsClient stsClient) {
    final var response = stsClient.getCallerIdentity();

    final var sdkHttpResponse = response.sdkHttpResponse();
    if (!sdkHttpResponse.isSuccessful()) {
      throw AwsException.of("Failed to get sts caller identity; " + sdkHttpResponse.statusText(),
          ErrorType.AWS_STS_CLIENT_ERROR);
    }

    return response.account();
  }

  @Bean
  public Bucket awsS3Bucket(final AwsProperties properties) {
    return Bucket.builder().name(properties.s3Bucket()).build();
  }

  @Bean
  public StsClient stsClient(final AwsProperties properties) {
    return StsClient.builder().build();
  }

  @Bean
  public SnsClient snsClient(final AwsProperties properties) {
    if (properties.useSystemDefault()) {
      return SnsClient.builder().build();
    } else {
      return SnsClient.builder()
          .region(Region.of(properties.region()))
          .credentialsProvider(
              StaticCredentialsProvider.create(
                  AwsBasicCredentials.create(
                      properties.accessKeyId(), properties.secretAccessKey())))
          .build();
    }
  }

  @Bean
  public SesV2Client sesClient(final AwsProperties properties) {
    if (properties.useSystemDefault()) {
      return SesV2Client.builder()
          .overrideConfiguration(builder -> overrideSesClientConfiguration(builder, properties))
          .build();
    } else {
      return SesV2Client.builder()
          .region(Region.of(properties.region()))
          .overrideConfiguration(builder -> overrideSesClientConfiguration(builder, properties))
          .credentialsProvider(
              StaticCredentialsProvider.create(
                  AwsBasicCredentials.create(
                      properties.accessKeyId(), properties.secretAccessKey())))
          .build();
    }
  }

  private static void overrideSesClientConfiguration(Builder builder, AwsProperties properties) {
    if (properties.ses() != null) {
      if (!properties.ses().retryEnabled()) {
        builder.retryPolicy(RetryPolicy.none());
      }
    }
  }

  @Bean
  public SecretsManagerClient secretsManagerClient(final AwsProperties properties) {
    if (properties.useSystemDefault()) {
      return SecretsManagerClient.builder().build();
    } else {
      return SecretsManagerClient.builder()
          .region(Region.of(properties.region()))
          .credentialsProvider(
              StaticCredentialsProvider.create(
                  AwsBasicCredentials.create(
                      properties.accessKeyId(), properties.secretAccessKey())))
          .build();
    }
  }

  @Bean
  public PinpointSmsVoiceV2Client pinpointSmsVoiceV2Client(final AwsProperties awsProperties) {
    if (awsProperties.useSystemDefault()) {
      return PinpointSmsVoiceV2Client.builder().build();
    } else {
      return PinpointSmsVoiceV2Client.builder()
          .region(Region.of(awsProperties.region()))
          .credentialsProvider(StaticCredentialsProvider.create(
              AwsBasicCredentials.create(awsProperties.accessKeyId(), awsProperties.secretAccessKey()))
          )
          .build();
    }
  }
}
