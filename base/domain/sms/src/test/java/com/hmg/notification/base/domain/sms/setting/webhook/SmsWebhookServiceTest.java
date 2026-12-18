package com.hmg.notification.base.domain.sms.setting.webhook;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.SmsException;
import com.hmg.notification.base.common.factory.RestTemplateFactory;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsWebhookEventType;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

class SmsWebhookServiceTest {

  private final SmsWebhookEndpointRepository repository;
  private final RestTemplateFactory restTemplateFactory;
  private final RestTemplate restTemplate;
  private final SmsWebhookService webhookService;

  SmsWebhookServiceTest() {
    this.repository = mock(SmsWebhookEndpointRepository.class);
    this.restTemplateFactory = mock(RestTemplateFactory.class);
    this.restTemplate = mock(RestTemplate.class);
    when(restTemplateFactory.create()).thenReturn(restTemplate);

    this.webhookService = new SmsWebhookService(repository, restTemplateFactory);
  }

  @Test
  void test_enable() {
    final UUID productId = UUID.randomUUID();
    final Integer endpointId = 1;
    final SmsWebhookEndpointEntity entity = SmsWebhookEndpointEntity.builder()
        .enabled(false)
        .build();

    when(repository.findByIdAndProductId(endpointId, productId)).thenReturn(entity);

    webhookService.enable(productId, endpointId);

    ArgumentCaptor<SmsWebhookEndpointEntity> entityArgumentCaptor = ArgumentCaptor.forClass(SmsWebhookEndpointEntity.class);

    verify(repository).save(entityArgumentCaptor.capture());
    Assertions.assertThat(entityArgumentCaptor.getValue().getEnabled())
        .isTrue();
  }

  @Test
  void test_disable() {
    final UUID productId = UUID.randomUUID();
    final Integer endpointId = 1;
    final SmsWebhookEndpointEntity entity = SmsWebhookEndpointEntity.builder()
        .enabled(true)
        .build();

    when(repository.findByIdAndProductId(endpointId, productId)).thenReturn(entity);

    webhookService.disable(productId, endpointId);

    ArgumentCaptor<SmsWebhookEndpointEntity> entityArgumentCaptor = ArgumentCaptor.forClass(SmsWebhookEndpointEntity.class);

    verify(repository).save(entityArgumentCaptor.capture());
    Assertions.assertThat(entityArgumentCaptor.getValue().getEnabled())
        .isFalse();
  }

  @Test
  void test_validate() {
    final UUID productId = UUID.randomUUID();
    final String url = "https://www.example.com";

    when(restTemplate.postForEntity(eq(url), any(), any())).thenReturn(ResponseEntity.ok().build());

    webhookService.validate(productId, SmsWebhookEventType.MESSAGE_DELIVERY_FEEDBACK, url);

    verify(restTemplate).postForEntity(eq(url), any(), any());
  }

  @Test
  void test_validate_http() {
    final UUID productId = UUID.randomUUID();
    final String url = "http://www.example.com";

    var exception = org.junit.jupiter.api.Assertions.assertThrows(SmsException.class, () -> webhookService.validate(productId, SmsWebhookEventType.MESSAGE_DELIVERY_FEEDBACK, url));

    Assertions.assertThat(exception.getErrorType())
        .isEqualTo(ErrorType.SMS_SETTINGS_WEBHOOK_ENDPOINT_MUST_INCLUDE_HTTPS);
  }

  @Test
  void test_validate_IllegalArgumentException() {
    final UUID productId = UUID.randomUUID();
    final String url = "https://";

    when(restTemplate.postForEntity(eq(url), any(), any())).thenThrow(new IllegalArgumentException());

    var exception = org.junit.jupiter.api.Assertions.assertThrows(SmsException.class, () -> webhookService.validate(productId, SmsWebhookEventType.MESSAGE_DELIVERY_FEEDBACK, url));

    Assertions.assertThat(exception.getErrorType())
        .isEqualTo(ErrorType.SMS_SETTINGS_WEBHOOK_INVALID_ENDPOINT_ERROR);
  }
}