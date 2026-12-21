package com.hmg.notification.integration.batch.billing.jobs.client;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.integration.batch.billing.model.communicate.GetHistoryResponse;
import com.hmg.notification.integration.batch.billing.model.communicate.NhnCloudGetSmsHistoryResponse;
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
public class NhnSmsClient {

  private static final ParameterizedTypeReference<NhnCloudGetSmsHistoryResponse> GET_SINGLE_HISTORY_RESPONSE_TYPE = new ParameterizedTypeReference<>() {
  };

  private final RestTemplate smsClient;
  private final NhnCloudProperties.Endpoint endpoint;
  private final String appKey;

  public NhnSmsClient(
      @Qualifier("nhnCloudSmsTemplate") @NonNull final RestTemplate nhnCloudSmsTemplate,
      @NonNull final NhnCloudProperties nhnCloudProperties) {
    this.smsClient = nhnCloudSmsTemplate;
    this.endpoint = nhnCloudProperties.sms();
    this.appKey = nhnCloudProperties.sms()
        .appKey();
  }

  public GetHistoryResponse getHistory(
      final SmsType type,
      final String messageId,
      final Long recipientSeq) {
    final var response = smsClient.exchange(
        endpoint.getUrl(type == SmsType.SMS
            ? NhnCloudProperties.SMS_GET_SINGLE_HISTORY
            : NhnCloudProperties.MMS_GET_SINGLE_HISTORY),
        HttpMethod.GET,
        null,
        GET_SINGLE_HISTORY_RESPONSE_TYPE,
        appKey,
        messageId,
        recipientSeq);

    log.info("NHN Cloud Response: {}", response.getBody());

    return NhnCloudAbstractResponse.checkAndReturn(response, ApplicationType.SMS);
  }

}
