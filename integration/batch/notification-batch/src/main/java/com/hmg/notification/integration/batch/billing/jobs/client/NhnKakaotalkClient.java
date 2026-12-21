package com.hmg.notification.integration.batch.billing.jobs.client;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.integration.batch.billing.model.communicate.GetHistoryResponse;
import com.hmg.notification.integration.batch.billing.model.communicate.NhnCloudGetKakaotalkHistoryResponse;
import com.hmg.notification.modules.csp.nhn.NhnCloudProperties;
import com.hmg.notification.modules.csp.nhn.model.NhnCloudAbstractResponse;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
public class NhnKakaotalkClient {

  private static final ParameterizedTypeReference<NhnCloudGetKakaotalkHistoryResponse> GET_SINGLE_HISTORY_RESPONSE_TYPE = new ParameterizedTypeReference<>() {
  };

  private final RestTemplate kakaotalkClient;
  private final NhnCloudProperties.Endpoint endpoint;
  private final String appKey;

  public NhnKakaotalkClient(
      @Qualifier("nhnCloudKtbTemplate") @NonNull final RestTemplate nhnCloudKakaotalkTemplate,
      @NonNull final NhnCloudProperties nhnCloudProperties) {
    this.kakaotalkClient = nhnCloudKakaotalkTemplate;
    this.endpoint = nhnCloudProperties.ktb();
    this.appKey = nhnCloudProperties.ktb()
        .appKey();
  }

  public GetHistoryResponse getHistory(
      final String messageId,
      final Long recipientSeq) {
    final var response = kakaotalkClient.exchange(
        endpoint.getUrl(NhnCloudProperties.KTB_GET_SINGLE_HISTORY),
        HttpMethod.GET,
        null,
        GET_SINGLE_HISTORY_RESPONSE_TYPE,
        appKey,
        messageId,
        recipientSeq);

    log.info("NHN Cloud Response: {}", response.getBody());

    return NhnCloudAbstractResponse.checkAndReturn(response, ApplicationType.KAKAOTALK);
  }

}
