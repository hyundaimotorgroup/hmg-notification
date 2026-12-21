package com.hmg.notification.base.domain.rcs.setting.webhook;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsWebhookEventType;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.factory.RestTemplateFactory;
import com.hmg.notification.base.domain.rcs.record.model.dto.RcsRecordDetailDto;
import com.hmg.notification.base.domain.rcs.webhook.model.communication.RcsDeliveryReportWebhookRequest;
import com.hmg.notification.base.domain.rcs.webhook.model.communication.RcsInboundWebhookRequest;
import com.hmg.notification.base.domain.rcs.webhook.model.communication.RcsSeenWebhookRequest;
import java.util.Map;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
public class RcsWebhookClient {

  private final RestTemplate restTemplate;

  public RcsWebhookClient(
      final RestTemplateFactory restTemplateFactory
  ) {
    this.restTemplate = restTemplateFactory.create();
  }

  public void validate(
      final String url,
      final UUID productId,
      final RcsWebhookEventType eventType) {
    if (!StringUtils.startsWithIgnoreCase(url, "https://")) {
      throw AdminException.of(
          ErrorType.WEBHOOK_ENDPOINT_MUST_INCLUDE_HTTPS.getMessage(),
          ErrorType.WEBHOOK_ENDPOINT_MUST_INCLUDE_HTTPS);
    }

    var sampleRecordForWebhook = RcsRecordDetailDto.sampleForWebhookValidation(productId);
    Object requestBody = null;

    try {
      requestBody = switch (eventType) {
        case RcsWebhookEventType.MESSAGE_DELIVERY_FEEDBACK -> RcsDeliveryReportWebhookRequest.toRcsDeliveryReportWebhookRequest(sampleRecordForWebhook);
        case RcsWebhookEventType.MESSAGE_SEEN_FEEDBACK -> RcsSeenWebhookRequest.toRcsSeenWebhookRequest(sampleRecordForWebhook);
        case RcsWebhookEventType.MESSAGE_INBOUND_FEEDBACK -> RcsInboundWebhookRequest.builder()
             .productId(sampleRecordForWebhook.productId().toString())
             .recordEntryId(sampleRecordForWebhook.entryId().toString())
             .templateId(sampleRecordForWebhook.templateId().toString())
             .senderNumber("SENDER_TEST")
             .recipientNumber("+821012345678")
             .message(Map.of(
             "type", "TEXT",
             "text", "hello"
             ))
             .idempotencyKey(sampleRecordForWebhook.idempotencyKey())
             .trackingKey(sampleRecordForWebhook.trackingKey())
             .build();
        default -> requestBody;
      };

      var responseEntity = restTemplate.postForEntity(url, requestBody, Void.class);

      if (!responseEntity.getStatusCode().is2xxSuccessful()) {
        log.error("Failed on requesting webhook for record to endpoint; {}, status: {}", url, responseEntity.getStatusCode());
        throw AdminException.of(ErrorType.WEBHOOK_INVALID_ENDPOINT_ERROR.getMessage(), ErrorType.WEBHOOK_INVALID_ENDPOINT_ERROR);
      }
    } catch (Exception e) {
      log.error("Failed on requesting webhook for record to endpoint; {}", url, e);
      throw AdminException.of(ErrorType.WEBHOOK_INVALID_ENDPOINT_ERROR.getMessage(), ErrorType.WEBHOOK_INVALID_ENDPOINT_ERROR);
    }
  }

  public void sendWithoutResponse(
      final String url, final Object requestBody) {
    try {
      restTemplate.postForEntity(url, requestBody, Void.class);
    } catch (RestClientException e) {
      log.error("Failed on requesting RCS webhook for record to endpoint; {} {}", requestBody, url, e);
    }
  }

}
