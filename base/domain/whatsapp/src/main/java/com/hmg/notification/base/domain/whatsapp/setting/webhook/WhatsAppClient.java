package com.hmg.notification.base.domain.whatsapp.setting.webhook;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppWebhookEventType;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.factory.RestTemplateFactory;
import com.hmg.notification.base.domain.whatsapp.record.model.dto.WhatsAppRecordDetailDto;
import com.hmg.notification.base.domain.whatsapp.webhook.model.communication.WhatsAppDeliveryReportWebhookRequest;
import com.hmg.notification.base.domain.whatsapp.webhook.model.communication.WhatsAppInboundWebhookRequest;
import com.hmg.notification.base.domain.whatsapp.webhook.model.communication.WhatsAppSeenWebhookRequest;
import java.util.Map;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
public class WhatsAppClient {

  private final RestTemplate restTemplate;

  WhatsAppClient(
      final RestTemplateFactory restTemplateFactory
  ) {
    this.restTemplate = restTemplateFactory.create();
  }

  public void sendWithResponse(
      final String url,
      final Object requestBody
  ) {
    try {
      restTemplate.postForEntity(url, requestBody, Void.class);
    } catch (RestClientException e) {
      log.error("Failed on requesting WhatsApp webhook for record to endpoint; {} {}", requestBody, url, e);
    }
  }

  public void validate(final UUID productId, final WhatsAppWebhookEventType eventType, final String url) {
    if (!StringUtils.startsWith(url, "https://")) {
      throw AdminException.of(ErrorType.WEBHOOK_ENDPOINT_MUST_INCLUDE_HTTPS.getMessage(), ErrorType.WEBHOOK_ENDPOINT_MUST_INCLUDE_HTTPS);
    }

    Object requestBody = null;
    try {
      var sampleRecordForWebhook = WhatsAppRecordDetailDto.sampleForWebhookValidation(productId);

      requestBody = switch (eventType) {
        case MESSAGE_DELIVERY_FEEDBACK -> WhatsAppDeliveryReportWebhookRequest.toDeliveryReportWebhookRequest(sampleRecordForWebhook);
        case MESSAGE_SEEN_FEEDBACK -> WhatsAppSeenWebhookRequest.toWhatsAppSeenWebhookRequest(sampleRecordForWebhook);
        case MESSAGE_INBOUND_FEEDBACK -> WhatsAppInboundWebhookRequest.builder()
            .productId(sampleRecordForWebhook.productId().toString())
            .recordEntryId(sampleRecordForWebhook.entryId().toString())
            .templateId(sampleRecordForWebhook.templateId())
            .senderNumber(sampleRecordForWebhook.sender())
            .recipientNumber(sampleRecordForWebhook.recipientNumber())
            .message(Map.of(
                "type", "TEXT",
                "text", "hello"
            ))
            .idempotencyKey(sampleRecordForWebhook.idempotencyKey())
            .trackingKey(sampleRecordForWebhook.trackingKey())
            .build();
        default -> requestBody;
      };

      ResponseEntity<Void> responseEntity = restTemplate.postForEntity(url, requestBody, Void.class);

      if (!responseEntity.getStatusCode().is2xxSuccessful()) {
        log.error("Failed on requesting webhook for record to endpoint; {}, status: {}", url, responseEntity.getStatusCode());
        throw AdminException.of(ErrorType.WEBHOOK_INVALID_ENDPOINT_ERROR.getMessage(), ErrorType.WEBHOOK_INVALID_ENDPOINT_ERROR);
      }
    } catch (Exception e) {
      log.error("Failed on requesting webhook for record to endpoint; {}", url, e);
      throw AdminException.of(ErrorType.WEBHOOK_INVALID_ENDPOINT_ERROR.getMessage(), ErrorType.WEBHOOK_INVALID_ENDPOINT_ERROR);
    }
  }

}
