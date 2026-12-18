package com.hmg.notification.backends.admin;

import com.hmg.notification.backends.admin.model.nhn.kakaotalk.NhnCloudSenderProfileListResponse;
import com.hmg.notification.modules.csp.nhn.model.NhnCloudHeaderOnlyResponse;
import com.hmg.notification.backends.admin.model.nhn.kakaotalk.AuthenticateSenderProfileRequest;
import com.hmg.notification.backends.admin.model.nhn.kakaotalk.SenderProfileResponse;
import com.hmg.notification.backends.admin.model.nhn.kakaotalk.NhnCloudSenderProfileResponse;
import com.hmg.notification.backends.admin.model.nhn.kakaotalk.RegisterSenderProfileRequest;
import com.hmg.notification.modules.csp.nhn.NhnCloudProperties;
import com.hmg.notification.modules.csp.nhn.model.NhnCloudAbstractResponse;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
class NhnKtbAdminClient {

  private static final ParameterizedTypeReference<NhnCloudHeaderOnlyResponse>
      REGISTER_SENDER_PROFILE_RESPONSE_TYPE = new ParameterizedTypeReference<>() {
  };
  private static final ParameterizedTypeReference<NhnCloudSenderProfileResponse>
      SENDER_PROFILE_RESPONSE_TYPE = new ParameterizedTypeReference<>() {
  };
  private static final ParameterizedTypeReference<NhnCloudSenderProfileListResponse>
      SENDER_PROFILE_LIST_RESPONSE_TYPE = new ParameterizedTypeReference<>() {
  };
  private final RestTemplate ktbClient;
  private final NhnCloudProperties.Endpoint endpoint;
  private final String appKey;

  NhnKtbAdminClient(
      @Qualifier("nhnCloudKtbTemplate") @NonNull RestTemplate ktbClient,
      @NonNull NhnCloudProperties properties) {
    this.ktbClient = ktbClient;
    this.endpoint = properties.ktb();
    this.appKey = properties.ktb().appKey();
  }

  SenderProfileResponse getSenderProfile(@NonNull final String channelId) {
    final var response = ktbClient.exchange(
        endpoint.getUrl(NhnCloudProperties.KTB_GET_SENDER_PROFILE),
        HttpMethod.GET,
        null,
        SENDER_PROFILE_LIST_RESPONSE_TYPE,
        appKey,
        channelId);

    final var senders = NhnCloudAbstractResponse.checkAndReturn(response);
    if (CollectionUtils.isEmpty(senders)) {
      return null;
    }

    return senders.get(0);
  }

  void registerSenderProfile(@NonNull final RegisterSenderProfileRequest registerSenderProfileRequest) {
    final var request = new HttpEntity<>(registerSenderProfileRequest);
    final var response = ktbClient.exchange(
        endpoint.getUrl(NhnCloudProperties.KTB_REGISTER_SENDER_PROFILE),
        HttpMethod.POST,
        request,
        REGISTER_SENDER_PROFILE_RESPONSE_TYPE,
        appKey
    );
    NhnCloudAbstractResponse.checkAndReturn(response);
  }

  SenderProfileResponse authenticateChannel(@NonNull AuthenticateSenderProfileRequest authenticateSenderProfileRequest) {
    final var request = new HttpEntity<>(authenticateSenderProfileRequest);
    final var response = ktbClient.exchange(
        endpoint.getUrl(NhnCloudProperties.KTB_AUTHENTICATE_SENDER_PROFILE),
        HttpMethod.POST,
        request,
        SENDER_PROFILE_RESPONSE_TYPE,
        appKey
    );
    return NhnCloudAbstractResponse.checkAndReturn(response);
  }
}
