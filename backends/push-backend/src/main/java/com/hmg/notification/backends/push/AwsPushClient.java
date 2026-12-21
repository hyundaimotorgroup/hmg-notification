package com.hmg.notification.backends.push;

import com.hmg.notification.backends.push.model.dto.AwsPublishResultDto;
import com.hmg.notification.base.common.dto.push.enumerate.SendMode;
import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.AwsSnsQuotaExceededException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.modules.csp.aws.clients.AwsSnsClientFactory;
import java.util.Map;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sns.model.CreatePlatformEndpointRequest;
import software.amazon.awssdk.services.sns.model.DeleteEndpointRequest;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import software.amazon.awssdk.services.sns.model.SnsException;
import software.amazon.awssdk.services.sns.model.ThrottledException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
class AwsPushClient {

  private static final String GCM_ENDPOINT_SUBSTRING = ":endpoint/GCM";
  private static final String APNS_ENDPOINT_SUBSTRING = ":endpoint/APNS";
  private static final String APNS_SANDBOX_ENDPOINT_SUBSTRING = ":endpoint/APNS_SANDBOX";

  private final AwsSnsClientFactory snsClientFactory;
  private final ObjectMapper objectMapper;

  AwsPushClient(
      @NonNull final AwsSnsClientFactory snsClientFactory,
      @NonNull @Qualifier("payloadObjectMapper") final ObjectMapper objectMapper) {
    this.snsClientFactory = snsClientFactory;
    this.objectMapper = objectMapper;
  }

  public String registerPushToken(final String token, final String platformApplicationArn)
      throws AwsException {
    log.debug("Creating endpoint info; {} {}", token, platformApplicationArn);

    try {
      var request =
          CreatePlatformEndpointRequest.builder()
              .token(token)
              .platformApplicationArn(platformApplicationArn)
              .build();
      var response = snsClientFactory.getClient(platformApplicationArn)
          .createPlatformEndpoint(request);
      log.debug("The ARN of endpoint for token {} is {}", token, response.endpointArn());

      return response.endpointArn();
    } catch (SnsException e) {
      log.error("Failed to register token {} for platform {}", token, platformApplicationArn, e);
      throw AwsException.of("Failed to register token", ErrorType.AWS_SNS_CLIENT_ERROR, e);
    }
  }

  public void deletePushToken(final String endpointArn) throws AwsException {
    log.debug("Deleting endpoint info; {}", endpointArn);

    try {
      var request = DeleteEndpointRequest.builder().endpointArn(endpointArn).build();
      snsClientFactory.getClient(endpointArn).deleteEndpoint(request);
      log.debug("EndpointArn is deleted successfully; {}", endpointArn);
    } catch (SnsException e) {
      log.error("Failed to deleting endpointArn; {}", endpointArn, e);
      throw AwsException.of("Failed to delete token", ErrorType.AWS_SNS_CLIENT_ERROR, e);
    }
  }

  public String buildAwsPayload(
      final String apnsPayload,
      final String gcmPayload,
      final String defaultPayload
  ) {
    var message =
        Map.of(
            "apns", apnsPayload,
            "apns_sandbox", apnsPayload,
            "gcm", gcmPayload,
            "default", defaultPayload);

    try {
      return objectMapper.writeValueAsString(message);
    } catch (JacksonException e) {
      log.error(
          "Failed to build aws single payload; apns: {} gcm: {} default: {}", apnsPayload,
          gcmPayload, defaultPayload, e);
      throw AwsException.of(
          "Failed to build aws single payload", ErrorType.AWS_SNS_REQUEST_BUILD_ERROR, e);
    }
  }

  public AwsPublishResultDto publish(
      final String apnsPayload,
      final String gcmPayload,
      final String defaultPayload,
      final String endpointArn,
      final SendMode mode) throws AwsException {
    final var message = buildAwsPayload(apnsPayload, gcmPayload, defaultPayload);
    return publish(message, endpointArn, mode);
  }

  public AwsPublishResultDto publish(
      final String payload,
      final String endpointArn,
      final SendMode mode) throws AwsException {
    log.debug("Try to publish single payload to {}; payload: {}", endpointArn, payload);

    final String msgId;
    try {
      var request =
          PublishRequest.builder()
              .messageStructure("json")
              .message(payload)
              .targetArn(endpointArn)
              .build();

      if (mode != SendMode.HISTORY_ONLY) {
        var response = snsClientFactory.getClient(endpointArn).publish(request);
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
          .payload(payload)
          .build();
    } catch (ThrottledException e) {
      log.error("AWS SNS quota exceeded; payload: {}", payload, e);
      throw AwsSnsQuotaExceededException.tpsQuotaExceed("Push publish exceed TPS;", e);
    } catch (SnsException e) {
      log.error("Failed to publish single payload; payload: {}", payload, e);
      throw AwsException.of("Failed to publish single payload", ErrorType.AWS_SNS_CLIENT_ERROR, e);
    }
  }
}
