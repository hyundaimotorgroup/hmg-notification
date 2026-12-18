package com.hmg.notification.backends.admin;

import static com.hmg.notification.modules.csp.nhn.NhnCloudProperties.SMS_GET_SENDER_NUMBER;

import com.hmg.notification.backends.admin.model.nhn.sms.NhnCloudSenderNumberResponse;
import com.hmg.notification.backends.admin.model.nhn.sms.SenderNumberDetailResponse;
import com.hmg.notification.modules.csp.nhn.NhnCloudProperties;
import com.hmg.notification.modules.csp.nhn.model.NhnCloudAbstractResponse;
import lombok.NonNull;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Component
class NhnSmsAdminClient {

  private static final ParameterizedTypeReference<NhnCloudSenderNumberResponse>
      GET_SENDER_NUMBER_RESPONSE_TYPE = new ParameterizedTypeReference<>() {
  };

  private final RestTemplate smsClient;
  private final NhnCloudProperties.Endpoint endpoint;
  private final String appKey;

  NhnSmsAdminClient(
      @Qualifier("nhnCloudSmsTemplate") @NonNull RestTemplate smsClient,
      @NonNull NhnCloudProperties properties) {
    this.smsClient = smsClient;
    this.endpoint = properties.sms();
    this.appKey = properties.sms().appKey();
  }

  SenderNumberDetailResponse getSenderNumberDetail(final String senderNumber) {
    final var response = smsClient.exchange(
        endpoint.getUrl(SMS_GET_SENDER_NUMBER),
        HttpMethod.GET,
        null,
        GET_SENDER_NUMBER_RESPONSE_TYPE,
        appKey,
        senderNumber
    );

    final var senderNumberPage = NhnCloudAbstractResponse.checkAndReturn(response);
    if (CollectionUtils.isEmpty(senderNumberPage.data())) {
      return null;
    }

    return senderNumberPage.data().get(0);
  }
}
