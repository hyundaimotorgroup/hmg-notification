package com.hmg.notification.backends.kakaotalk;

import static com.hmg.notification.base.common.utils.MockMethodUtils.extractMockReturnValueHeader;
import static com.hmg.notification.base.common.utils.MockMethodUtils.extractMockServerCallHeader;

import com.hmg.notification.backends.kakaotalk.model.nhn.send.SendRawMessageRequest;
import com.hmg.notification.backends.kakaotalk.model.nhn.send.SendRawMessageResponse;
import com.hmg.notification.modules.csp.nhn.NhnCloudProperties;
import com.hmg.notification.modules.csp.nhn.interceptor.NhnCloudKeyModifierInterceptor;
import com.hmg.notification.modules.csp.nhn.model.NhnCloudAbstractResponse;
import java.util.List;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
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
public class MockNhnKtbClient extends NhnKtbClient {

  private final String domain;
  private final String scheme;
  private final String appKey;
  private final SendRawMessageResponse mockSendRawMessageResponse;
  private final RestTemplate mockServerClient;

  public MockNhnKtbClient(
      @Qualifier("nhnCloudKtbTemplate") @NonNull RestTemplate ktbClient,
      @Qualifier("nhnCloudKtbMultipartTemplate") @NonNull RestTemplate ktbMultipartClient,
      NhnCloudProperties nhnCloudProperties,
      @Value("${mock.nhncloud.ktb.domain}") String domain,
      @Value("${mock.nhncloud.ktb.scheme}") String scheme,
      @Value("${mock.nhncloud.ktb.app-key}") String appKey,
      @Value("${mock.nhncloud.ktb.secret-key}") String secretKey) {
    super(ktbClient, ktbMultipartClient, nhnCloudProperties);
    this.domain = domain;
    this.scheme = scheme;
    this.appKey = appKey;
    this.mockServerClient = new RestTemplateBuilder()
        .interceptors(new NhnCloudKeyModifierInterceptor(secretKey))
        .build();
    this.mockSendRawMessageResponse = new SendRawMessageResponse(
        "mock-request-id",
        "mock-sender-grouping-key",
        List.of(new SendRawMessageResponse.SendResult(
            0L,
            "01012345678",
            0,
            "success",
            ""))
    );
  }

  @Override
  public SendRawMessageResponse send(SendRawMessageRequest sendRawMessageRequest) {
    int mockReturnValueDelayMs = extractMockReturnValueHeader();
    if (mockReturnValueDelayMs != -1) {
      try {
        Thread.sleep(mockReturnValueDelayMs);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new RuntimeException(e);
      }
      return mockSendRawMessageResponse;
    }
    String mockServerCallHeader = extractMockServerCallHeader();
    if (mockServerCallHeader != null) {
      var request = new HttpEntity<>(sendRawMessageRequest);
      var response = mockServerClient.exchange(
          endpoint.getUrl(scheme, domain, NhnCloudProperties.KTB_SEND_ALIMTALK_RAW_MESSAGE),
          HttpMethod.POST,
          request,
          SEND_RAW_MESSAGE_RESPONSE_PARAMETERIZED_TYPE,
          appKey
      );
      return NhnCloudAbstractResponse.checkAndReturn(response);
    }
    return super.send(sendRawMessageRequest);
  }
}