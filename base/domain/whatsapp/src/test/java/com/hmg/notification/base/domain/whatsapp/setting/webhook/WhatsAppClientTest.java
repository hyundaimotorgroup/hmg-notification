package com.hmg.notification.base.domain.whatsapp.setting.webhook;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppWebhookEventType;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.factory.RestTemplateFactory;
import com.hmg.notification.base.domain.whatsapp.webhook.model.communication.WhatsAppDeliveryReportWebhookRequest;
import com.hmg.notification.base.domain.whatsapp.webhook.model.communication.WhatsAppInboundWebhookRequest;
import com.hmg.notification.base.domain.whatsapp.webhook.model.communication.WhatsAppSeenWebhookRequest;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

class WhatsAppClientTest {

  private final RestTemplateFactory restTemplateFactory;
  private final RestTemplate restTemplate;
  private final WhatsAppClient whatsAppClient;

  WhatsAppClientTest() {
    this.restTemplateFactory = mock(RestTemplateFactory.class);
    this.restTemplate = mock(RestTemplate.class);
    when(restTemplateFactory.create()).thenReturn(restTemplate);
    this.whatsAppClient = new WhatsAppClient(restTemplateFactory);
  }

  // ─── validate ────────────────────────────────────────────────────────────────

  @Test
  void test_validate() {
    final UUID productId = UUID.randomUUID();
    final String url = "https://example.com/webhook";

    when(restTemplate.postForEntity(eq(url), any(), eq(Void.class)))
        .thenReturn(ResponseEntity.ok(null));

    whatsAppClient.validate(productId, WhatsAppWebhookEventType.MESSAGE_DELIVERY_FEEDBACK, url);

    ArgumentCaptor<Object> bodyCaptor = ArgumentCaptor.forClass(Object.class);
    verify(restTemplate).postForEntity(eq(url), bodyCaptor.capture(), eq(Void.class));
    assertInstanceOf(WhatsAppDeliveryReportWebhookRequest.class, bodyCaptor.getValue());
  }

  @Test
  void test_validate_seenFeedback() {
    final UUID productId = UUID.randomUUID();
    final String url = "https://example.com/seen";

    when(restTemplate.postForEntity(eq(url), any(), eq(Void.class)))
        .thenReturn(ResponseEntity.ok(null));

    whatsAppClient.validate(productId, WhatsAppWebhookEventType.MESSAGE_SEEN_FEEDBACK, url);

    ArgumentCaptor<Object> bodyCaptor = ArgumentCaptor.forClass(Object.class);
    verify(restTemplate).postForEntity(eq(url), bodyCaptor.capture(), eq(Void.class));
    assertInstanceOf(WhatsAppSeenWebhookRequest.class, bodyCaptor.getValue());
  }

  @Test
  void test_validate_inboundFeedback() {
    final UUID productId = UUID.randomUUID();
    final String url = "https://example.com/inbound";

    when(restTemplate.postForEntity(eq(url), any(), eq(Void.class)))
        .thenReturn(ResponseEntity.ok(null));

    whatsAppClient.validate(productId, WhatsAppWebhookEventType.MESSAGE_INBOUND_FEEDBACK, url);

    ArgumentCaptor<Object> bodyCaptor = ArgumentCaptor.forClass(Object.class);
    verify(restTemplate).postForEntity(eq(url), bodyCaptor.capture(), eq(Void.class));
    assertInstanceOf(WhatsAppInboundWebhookRequest.class, bodyCaptor.getValue());
  }

  @Test
  void test_validate_http() {
    final UUID productId = UUID.randomUUID();
    final String url = "http://example.com/webhook";

    final var exception = assertThrows(AdminException.class,
        () -> whatsAppClient.validate(productId, WhatsAppWebhookEventType.MESSAGE_DELIVERY_FEEDBACK, url));

    assertEquals(ErrorType.WEBHOOK_ENDPOINT_MUST_INCLUDE_HTTPS, exception.getErrorType());
    verify(restTemplate, never()).postForEntity(any(), any(), any());
  }

  @Test
  void test_validate_non2xxResponse_throwsException() {
    final UUID productId = UUID.randomUUID();
    final String url = "https://example.com/webhook";

    when(restTemplate.postForEntity(eq(url), any(), eq(Void.class)))
        .thenReturn(ResponseEntity.badRequest().build());

    final var exception = assertThrows(AdminException.class,
        () -> whatsAppClient.validate(productId, WhatsAppWebhookEventType.MESSAGE_DELIVERY_FEEDBACK, url));

    assertEquals(ErrorType.WEBHOOK_INVALID_ENDPOINT_ERROR, exception.getErrorType());
  }

  @Test
  void test_validate_IllegalArgumentException() {
    final UUID productId = UUID.randomUUID();
    final String url = "https://";

    when(restTemplate.postForEntity(eq(url), any(), eq(Void.class)))
        .thenThrow(new IllegalArgumentException());

    final var exception = assertThrows(AdminException.class,
        () -> whatsAppClient.validate(productId, WhatsAppWebhookEventType.MESSAGE_DELIVERY_FEEDBACK, url));

    assertEquals(ErrorType.WEBHOOK_INVALID_ENDPOINT_ERROR, exception.getErrorType());
  }

  // ─── sendWithResponse ────────────────────────────────────────────────────────

  @Test
  void test_sendWithResponse_success() {
    final String url = "https://example.com/webhook";
    final Object requestBody = new Object();

    whatsAppClient.sendWithResponse(url, requestBody);

    verify(restTemplate).postForEntity(eq(url), eq(requestBody), eq(Void.class));
  }

  @Test
  void test_sendWithResponse_restClientException() {
    final String url = "https://example.com/webhook";
    final Object requestBody = new Object();

    when(restTemplate.postForEntity(eq(url), eq(requestBody), eq(Void.class)))
        .thenThrow(new RestClientException("connection refused"));

    // RestClientException이 발생해도 예외가 전파되지 않아야 함 (로그만 기록)
    whatsAppClient.sendWithResponse(url, requestBody);
  }
}
