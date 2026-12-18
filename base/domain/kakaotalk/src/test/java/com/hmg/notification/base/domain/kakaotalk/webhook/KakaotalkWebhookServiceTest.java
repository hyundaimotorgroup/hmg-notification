package com.hmg.notification.base.domain.kakaotalk.webhook;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkWebhookEventType;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.KakaotalkException;
import com.hmg.notification.base.common.factory.RestTemplateFactory;
import com.hmg.notification.base.domain.kakaotalk.webhook.model.dto.KakaotalkWebhookEndpointDetailDto;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

class KakaotalkWebhookServiceTest {

  private final KakaotalkWebhookEndpointRepository repository;
  private final RestTemplateFactory restTemplateFactory;
  private final RestTemplate restTemplate;
  private final KakaotalkWebhookService webhookService;

  KakaotalkWebhookServiceTest() {
    this.repository = mock(KakaotalkWebhookEndpointRepository.class);
    this.restTemplateFactory = mock(RestTemplateFactory.class);
    this.restTemplate = mock(RestTemplate.class);
    when(restTemplateFactory.create()).thenReturn(restTemplate);

    this.webhookService = new KakaotalkWebhookService(repository, restTemplateFactory);
  }

  @Test
  void test_register() {
    final UUID productId = UUID.randomUUID();
    final KakaotalkWebhookEventType eventType = KakaotalkWebhookEventType.MESSAGE_DELIVERY_FEEDBACK;
    final String url = "https://api-gw-example.com/message-delivery-feedback";

    final KakaotalkWebhookEndpointEntity entity = KakaotalkWebhookEndpointEntity.builder()
        .productId(productId)
        .eventType(eventType.name())
        .url(url)
        .build();

    when(repository.save(any())).thenReturn(entity);
    when(restTemplate.postForEntity(eq(url), any(), any())).thenReturn(ResponseEntity.ok().build());

    KakaotalkWebhookEndpointDetailDto kakaotalkWebhookEndpointDetailDto = webhookService.register(productId, eventType, url);

    verify(repository).save(any());
    Assertions.assertThat(kakaotalkWebhookEndpointDetailDto)
        .usingRecursiveComparison()
        .ignoringFields("endpointId", "eventType")
        .isEqualTo(entity);

    Assertions.assertThat(eventType.name()).isEqualTo(kakaotalkWebhookEndpointDetailDto.eventType().name());
  }

  @Test
  void test_register_validate_failed() {
    final UUID productId = UUID.randomUUID();
    final KakaotalkWebhookEventType eventType = KakaotalkWebhookEventType.MESSAGE_DELIVERY_FEEDBACK;
    final String url = "https://api-gw-example.com/message-delivery-feedback";

    final KakaotalkWebhookEndpointEntity entity = KakaotalkWebhookEndpointEntity.builder()
        .productId(productId)
        .eventType(eventType.name())
        .url(url)
        .build();

    when(repository.save(any())).thenReturn(entity);
    when(restTemplate.postForEntity(eq(url), any(), any())).thenReturn(ResponseEntity.internalServerError().build());

    KakaotalkException exception = assertThrows(KakaotalkException.class, () -> webhookService.register(productId, eventType, url));

    verify(repository, times(0)).save(any());
    Assertions.assertThat(exception.getErrorType()).isEqualTo(ErrorType.KAKAOTALK_WEBHOOK_INVALID_ENDPOINT_ERROR);
  }

  @Test
  void test_enable() {
    final UUID productId = UUID.randomUUID();
    final Integer endpointId = 1;
    final KakaotalkWebhookEndpointEntity entity = KakaotalkWebhookEndpointEntity.builder()
        .enabled(false)
        .build();

    when(repository.findByIdAndProductId(endpointId, productId)).thenReturn(entity);

    webhookService.enable(productId, endpointId);

    ArgumentCaptor<KakaotalkWebhookEndpointEntity> entityArgumentCaptor = ArgumentCaptor.forClass(KakaotalkWebhookEndpointEntity.class);

    verify(repository).save(entityArgumentCaptor.capture());
    Assertions.assertThat(entityArgumentCaptor.getValue().getEnabled())
        .isTrue();
  }

  @Test
  void test_disable() {
    final UUID productId = UUID.randomUUID();
    final Integer endpointId = 1;
    final KakaotalkWebhookEndpointEntity entity = KakaotalkWebhookEndpointEntity.builder()
        .enabled(true)
        .build();

    when(repository.findByIdAndProductId(endpointId, productId)).thenReturn(entity);

    webhookService.disable(productId, endpointId);

    ArgumentCaptor<KakaotalkWebhookEndpointEntity> entityArgumentCaptor = ArgumentCaptor.forClass(KakaotalkWebhookEndpointEntity.class);

    verify(repository).save(entityArgumentCaptor.capture());
    Assertions.assertThat(entityArgumentCaptor.getValue().getEnabled())
        .isFalse();
  }

  @Test
  void test_validate() {
    final UUID productId = UUID.randomUUID();
    final String url = "https://www.example.com";

    when(restTemplate.postForEntity(eq(url), any(), any())).thenReturn(ResponseEntity.ok().build());

    webhookService.validate(productId, KakaotalkWebhookEventType.MESSAGE_DELIVERY_FEEDBACK, url);

    verify(restTemplate).postForEntity(eq(url), any(), any());
  }

  @Test
  void test_validate_http() {
    final UUID productId = UUID.randomUUID();
    final String url = "http://www.example.com";

    var exception = org.junit.jupiter.api.Assertions.assertThrows(KakaotalkException.class, () -> webhookService.validate(productId, KakaotalkWebhookEventType.MESSAGE_DELIVERY_FEEDBACK, url));

    Assertions.assertThat(exception.getErrorType())
        .isEqualTo(ErrorType.KAKAOTALK_WEBHOOK_ENDPOINT_MUST_INCLUDE_HTTPS);
  }

}