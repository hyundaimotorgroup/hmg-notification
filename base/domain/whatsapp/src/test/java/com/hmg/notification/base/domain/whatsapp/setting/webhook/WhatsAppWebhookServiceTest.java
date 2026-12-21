package com.hmg.notification.base.domain.whatsapp.setting.webhook;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppWebhookEventType;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class WhatsAppWebhookServiceTest {

  private final WhatsAppWebhookEndpointRepository repository;
  private final WhatsAppWebhookService webhookService;

  WhatsAppWebhookServiceTest() {
    this.repository = mock(WhatsAppWebhookEndpointRepository.class);
    this.webhookService = new WhatsAppWebhookService(repository);
  }

  @Test
  void test_register() {
    final UUID productId = UUID.randomUUID();
    final WhatsAppWebhookEventType eventType = WhatsAppWebhookEventType.MESSAGE_DELIVERY_FEEDBACK;
    final String url = "https://example.com/webhook";

    final var savedEntity = WhatsAppWebhookEndpointEntity.builder()
        .productId(productId)
        .eventType(eventType)
        .url(url)
        .enabled(true)
        .build();

    when(repository.save(any(WhatsAppWebhookEndpointEntity.class))).thenReturn(savedEntity);

    final var result = webhookService.register(productId, eventType, url);

    verify(repository).save(any(WhatsAppWebhookEndpointEntity.class));
    assertEquals(productId, result.productId());
    assertEquals(eventType, result.eventType());
    assertEquals(url, result.url());
    assertTrue(result.enabled());
  }

  @Test
  void test_getAll() {
    final UUID productId = UUID.randomUUID();
    final var entity1 = WhatsAppWebhookEndpointEntity.builder()
        .productId(productId)
        .eventType(WhatsAppWebhookEventType.MESSAGE_DELIVERY_FEEDBACK)
        .url("https://example.com/delivery")
        .enabled(true)
        .build();
    final var entity2 = WhatsAppWebhookEndpointEntity.builder()
        .productId(productId)
        .eventType(WhatsAppWebhookEventType.MESSAGE_SEEN_FEEDBACK)
        .url("https://example.com/seen")
        .enabled(false)
        .build();

    when(repository.findByProductId(productId)).thenReturn(List.of(entity1, entity2));

    final var result = webhookService.getAll(productId);

    assertEquals(2, result.size());
    assertEquals(WhatsAppWebhookEventType.MESSAGE_DELIVERY_FEEDBACK, result.get(0).eventType());
    assertEquals(WhatsAppWebhookEventType.MESSAGE_SEEN_FEEDBACK, result.get(1).eventType());
  }

  @Test
  void test_getAll_empty() {
    final UUID productId = UUID.randomUUID();

    when(repository.findByProductId(productId)).thenReturn(List.of());

    final var result = webhookService.getAll(productId);

    assertTrue(result.isEmpty());
  }

  @Test
  void test_delete() {
    final UUID productId = UUID.randomUUID();
    final Integer endpointId = 1;
    final WhatsAppWebhookEndpointEntity entity = WhatsAppWebhookEndpointEntity.builder()
        .productId(productId)
        .build();

    when(repository.findByIdAndProductId(endpointId, productId)).thenReturn(entity);

    webhookService.delete(productId, endpointId);

    verify(repository).delete(entity);
  }

  @Test
  void test_enable() {
    final UUID productId = UUID.randomUUID();
    final Integer endpointId = 1;
    final var entity = WhatsAppWebhookEndpointEntity.builder()
        .enabled(false)
        .build();

    when(repository.findByIdAndProductId(endpointId, productId)).thenReturn(entity);

    webhookService.enable(productId, endpointId);

    ArgumentCaptor<WhatsAppWebhookEndpointEntity> entityArgumentCaptor = ArgumentCaptor.forClass(WhatsAppWebhookEndpointEntity.class);

    verify(repository).save(entityArgumentCaptor.capture());
    Assertions.assertTrue(entityArgumentCaptor.getValue().getEnabled());
  }

  @Test
  void test_disable() {
    final UUID productId = UUID.randomUUID();
    final Integer endpointId = 1;
    final var entity = WhatsAppWebhookEndpointEntity.builder()
        .enabled(true)
        .build();

    when(repository.findByIdAndProductId(endpointId, productId)).thenReturn(entity);

    webhookService.disable(productId, endpointId);

    ArgumentCaptor<WhatsAppWebhookEndpointEntity> entityArgumentCaptor = ArgumentCaptor.forClass(WhatsAppWebhookEndpointEntity.class);

    verify(repository).save(entityArgumentCaptor.capture());
    Assertions.assertFalse(entityArgumentCaptor.getValue().getEnabled());
  }
}
