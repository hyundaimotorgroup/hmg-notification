package com.hmg.notification.backends.sms;

import static com.hmg.notification.base.common.utils.MockMethodUtils.extractMockReturnValueHeader;
import static com.hmg.notification.base.common.utils.MockMethodUtils.extractMockServerCallHeader;

import com.hmg.notification.backends.sms.model.nhn.SendLmsRequest;
import com.hmg.notification.backends.sms.model.nhn.SendResponse;
import com.hmg.notification.backends.sms.model.nhn.SendSmsRequest;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.error.NhnCloudException;
import com.hmg.notification.modules.csp.nhn.NhnCloudProperties;
import com.hmg.notification.modules.csp.nhn.interceptor.NhnCloudKeyModifierInterceptor;
import com.hmg.notification.modules.csp.nhn.model.NhnCloudAbstractResponse;
import java.util.List;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Primary
@Profile("mock")
@Component
public class MockNhnSmsClient extends NhnSmsClient {

  private final String domain;
  private final String scheme;
  private final String appKey;
  private final SendResponse mockSendResponse;
  private final RestTemplate mockServerClient;

  public MockNhnSmsClient(
      @NonNull RestTemplate nhnCloudSmsTemplate,
      @NonNull NhnCloudProperties nhnCloudProperties,
      @Value("${mock.nhncloud.sms.domain}") String domain,
      @Value("${mock.nhncloud.sms.scheme}") String scheme,
      @Value("${mock.nhncloud.sms.app-key}") String appKey,
      @Value("${mock.nhncloud.sms.secret-key}") String secretKey) {
    super(nhnCloudSmsTemplate, nhnCloudProperties);
    this.domain = domain;
    this.scheme = scheme;
    this.appKey = appKey;
    this.mockServerClient = new RestTemplateBuilder()
        .interceptors(new NhnCloudKeyModifierInterceptor(secretKey))
        .build();
    this.mockSendResponse = new SendResponse(
        new SendResponse.SendData(
            "mock-request-id",
            "2",
            "mock-sender-grouping-key",
            List.of(new SendResponse.SendData.SendResult(
                "01012345678",
                0,
                "success",
                0L,
                ""))
        )
    );
  }

  @Override
  public SendResponse sendSms(SendSmsRequest sendSmsRequest, final Boolean advertisement) throws NhnCloudException {
    int mockReturnValueDelayMs = extractMockReturnValueHeader();
    if (mockReturnValueDelayMs != -1) {
      try {
        Thread.sleep(mockReturnValueDelayMs);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new RuntimeException(e);
      }
      return mockSendResponse;
    }
    String mockServerCallHeader = extractMockServerCallHeader();
    if (mockServerCallHeader != null) {
      var request = new HttpEntity<>(sendSmsRequest);
      final var endpoint = this.endpoint.getUrl(
          scheme,
          domain,
          advertisement ? NhnCloudProperties.SMS_SEND_ADVERTISEMENT_MESSAGE : NhnCloudProperties.SMS_SEND_MESSAGE);
      var response =
          mockServerClient.exchange(
              endpoint,
              HttpMethod.POST,
              request,
              SEND_SMS_RESPONSE_TYPE,
              appKey);

      return NhnCloudAbstractResponse.checkAndReturn(response);
    }
    return super.sendSms(sendSmsRequest, advertisement);
  }

  @Override
  public SendResponse sendSms(final SendSmsRequest sendSmsRequest, final Boolean advertisement, boolean dryRun) {
    if (dryRun) {
      var request = new HttpEntity<>(sendSmsRequest);
      final var endpoint = this.endpoint.getUrl(
          scheme,
          domain,
          advertisement ? NhnCloudProperties.SMS_SEND_ADVERTISEMENT_MESSAGE : NhnCloudProperties.SMS_SEND_MESSAGE);
      var response =
          mockServerClient.exchange(
              endpoint,
              HttpMethod.POST,
              request,
              SEND_SMS_RESPONSE_TYPE,
              appKey);
      return NhnCloudAbstractResponse.checkAndReturn(response);
    } else {
      return super.sendSms(sendSmsRequest, advertisement);
    }
  }

  @Override
  public SendResponse sendLms(final SendLmsRequest sendLmsRequest, final Boolean advertisement, boolean dryRun) throws NhnCloudException {
    if (dryRun) {
      var request = new HttpEntity<>(sendLmsRequest);
      final var endpoint = this.endpoint.getUrl(
          scheme,
          domain,
          advertisement ? NhnCloudProperties.MMS_SEND_ADVERTISEMENT_MESSAGE : NhnCloudProperties.MMS_SEND_MESSAGE);
      var response =
          mockServerClient.exchange(
              endpoint,
              HttpMethod.POST,
              request,
              SEND_SMS_RESPONSE_TYPE,
              appKey
          );
      return NhnCloudAbstractResponse.checkAndReturn(response, ApplicationType.SMS);
    } else {
      return super.sendLms(sendLmsRequest, advertisement);
    }
  }
}
