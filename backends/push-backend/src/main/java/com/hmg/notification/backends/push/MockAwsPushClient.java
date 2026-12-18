package com.hmg.notification.backends.push;

import static com.hmg.notification.base.common.utils.MockMethodUtils.extractMockReturnValueHeader;
import static com.hmg.notification.base.common.utils.MockMethodUtils.extractMockServerCallHeader;

import com.hmg.notification.backends.push.model.dto.AwsPublishResultDto;
import com.hmg.notification.base.common.dto.push.enumerate.SendMode;
import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.modules.csp.aws.clients.AwsSnsClientFactory;
import java.net.URI;
import java.util.Map;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.CreatePlatformEndpointRequest;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import software.amazon.awssdk.services.sns.model.SnsException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Primary
@Profile("mock")
@Component
public class MockAwsPushClient extends AwsPushClient {

  private final SnsClient mockSnsClient;
  private final ObjectMapper objectMapper;

  @Profile("mock")
  @Bean("mockSnsClient")
  public SnsClient mockSnsClient() {
    return SnsClient.builder()
        .endpointOverride(URI.create("http://localhost:8552"))
        .build();
  }

  MockAwsPushClient(
      @NonNull final AwsSnsClientFactory snsClientFactory,
      @Qualifier("payloadObjectMapper") @NonNull final ObjectMapper objectMapper,
      @Value("${mock.aws.sns.domain}") final String domain,
      @Value("${mock.aws.sns.scheme}") final String scheme,
      @Value("${mock.aws.sns.region}") final Region region,
      @Value("${mock.aws.sns.secret-access-key}") final String secretAccessKey,
      @Value("${mock.aws.sns.access-key-id}") final String accessKeyId) {
    super(snsClientFactory, objectMapper);
    this.objectMapper = objectMapper;
    this.mockSnsClient = SnsClient.builder()
        .region(region)
        .credentialsProvider(StaticCredentialsProvider.create(
            AwsBasicCredentials.create(accessKeyId, secretAccessKey))
        )
        .endpointOverride(URI.create(scheme + "://" + domain))
        .build();
  }

  @Override
  public String registerPushToken(final String token, final String platformApplicationArn) {
    var mockReturnValueDelayMs = extractMockReturnValueHeader();
    if (mockReturnValueDelayMs != -1) {
      try {
        Thread.sleep(mockReturnValueDelayMs);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new RuntimeException(e);
      }

      return "mock-endpoint-arn-" + token;
    }

    var mockServerCallHeader = extractMockServerCallHeader();
    if (mockServerCallHeader != null) {
      log.debug("Creating endpoint info; {} {}", token, platformApplicationArn);

      try {
        var request =
            CreatePlatformEndpointRequest.builder()
                .token(token)
                .platformApplicationArn(platformApplicationArn)
                .build();
        var response = mockSnsClient.createPlatformEndpoint(request);
        log.debug("The ARN of endpoint for token {} is {}", token, response.endpointArn());

        return response.endpointArn();
      } catch (SnsException e) {
        log.error("Failed to register token {} for platform {}", token, platformApplicationArn, e);
        throw AwsException.of("Failed to register token", ErrorType.AWS_SNS_CLIENT_ERROR, e);
      }
    }

    return super.registerPushToken(token, platformApplicationArn);
  }

  @Override
  public AwsPublishResultDto publish(
      final String apnsPayload,
      final String gcmPayload,
      final String defaultPayload,
      final String endpointArn,
      final SendMode mode) {
    var mockReturnValueDelayMs = extractMockReturnValueHeader();
    if (mockReturnValueDelayMs != -1) {
      try {
        Thread.sleep(mockReturnValueDelayMs);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new RuntimeException(e);
      }

      var message =
          Map.of(
              "apns", apnsPayload,
              "apns_sandbox", apnsPayload,
              "gcm", gcmPayload,
              "default", defaultPayload);
      String payloadString;
      try {
        payloadString = objectMapper.writeValueAsString(message);
      } catch (JacksonException e) {
        throw new RuntimeException(e);
      }

      return AwsPublishResultDto.builder()
          .msgId("mock-message-id")
          .payload(payloadString)
          .build();
    }

    String mockServerCallHeader = extractMockServerCallHeader();
    if (mockServerCallHeader != null) {
      log.debug("Try to publish single payload to {}; apns: {} gcm: {} default: {}", endpointArn, apnsPayload, gcmPayload, defaultPayload);

      var message =
          Map.of(
              "apns", apnsPayload,
              "apns_sandbox", apnsPayload,
              "gcm", gcmPayload,
              "default", defaultPayload);

      try {
        var payloadString = objectMapper.writeValueAsString(message);
        var request =
            PublishRequest.builder()
                .messageStructure("json")
                .message(payloadString)
                .targetArn(endpointArn)
                .build();

        final String msgId;
        if (mode != SendMode.HISTORY_ONLY) {
          var response = mockSnsClient.publish(request);
          log.debug(
              "{} payload is published successfully with status code {}",
              response.messageId(),
              response.sdkHttpResponse().statusCode());
          msgId = response.messageId();
        } else {
          msgId = "UNSENT";
        }

        return AwsPublishResultDto.builder()
            .msgId(msgId)
            .payload(payloadString)
            .build();
      } catch (SnsException e) {
        log.error("Failed to publish single payload; apns: {} gcm: {} default: {}", apnsPayload, gcmPayload, defaultPayload, e);
        throw AwsException.of("Failed to publish single payload", ErrorType.AWS_SNS_CLIENT_ERROR, e);
      } catch (JacksonException e) {
        log.error("Failed to publish single payload; apns: {} gcm: {} default: {}", apnsPayload, gcmPayload, defaultPayload, e);
        throw AwsException.of(
            "Failed to publish single payload", ErrorType.AWS_SNS_REQUEST_BUILD_ERROR, e);
      }
    }

    return super.publish(apnsPayload, gcmPayload, defaultPayload, endpointArn, mode);
  }
}
