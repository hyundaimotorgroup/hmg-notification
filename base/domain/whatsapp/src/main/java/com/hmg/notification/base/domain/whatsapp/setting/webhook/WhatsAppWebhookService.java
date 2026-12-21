package com.hmg.notification.base.domain.whatsapp.setting.webhook;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppWebhookEventType;
import com.hmg.notification.base.common.dto.whatsapp.model.setting.webhook.WhatsAppWebhookEndpointResult;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.domain.whatsapp.setting.webhook.model.dto.WhatsAppWebhookEndpointDetailDto;
import jakarta.persistence.PersistenceException;
import java.util.List;
import java.util.UUID;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class WhatsAppWebhookService {

  private final WhatsAppWebhookEndpointRepository repository;

  WhatsAppWebhookService(@NonNull final WhatsAppWebhookEndpointRepository whatsAppWebhookEndpointRepository) {
    this.repository = whatsAppWebhookEndpointRepository;
  }

  private static WhatsAppWebhookEndpointDetailDto toDetailDto(final WhatsAppWebhookEndpointEntity entity) {
    return WhatsAppWebhookEndpointDetailDto.builder()
        .endpointId(entity.getId())
        .productId(entity.getProductId())
        .eventType(entity.getEventType())
        .url(entity.getUrl())
        .enabled(entity.getEnabled())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .build();
  }

  @Transactional
  public WhatsAppWebhookEndpointDetailDto register(final UUID productId, final WhatsAppWebhookEventType eventType, final String url) {
    try {
      var entity = WhatsAppWebhookEndpointEntity.builder()
          .productId(productId)
          .eventType(eventType)
          .enabled(true)
          .url(url)
          .build();

      entity = repository.save(entity);

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      throw AdminException.of("Failed to register WhatsApp webhook endpoint",
          ErrorType.WEBHOOK_REGISTERING_ENDPOINT_ERROR, e);
    }
  }

  @Transactional(readOnly = true)
  public List<WhatsAppWebhookEndpointDetailDto> getAll(final UUID productId) {
    final var entities = repository.findByProductId(productId);

    if (CollectionUtils.isEmpty(entities)) {
      return List.of();
    }

    return entities.stream().map(WhatsAppWebhookService::toDetailDto).toList();
  }

  @Transactional
  public void delete(final UUID productId, final Integer endpointId) {
    try {
      final var entity = repository.findByIdAndProductId(endpointId, productId);

      repository.delete(entity);
    } catch (PersistenceException e) {
      throw AdminException.of("Failed to delete WhatsApp webhook endpoint",
          ErrorType.WEBHOOK_DELETING_ENDPOINT_ERROR, e);
    }
  }

  @Transactional
  public void enable(final UUID productId, final Integer endpointId) {
    try {
      final var entity = repository.findByIdAndProductId(endpointId, productId);
      entity.setEnabled(true);
      repository.save(entity);
    } catch (PersistenceException e) {
      throw AdminException.of("Failed to enable WhatsApp webhook endpoint",
          ErrorType.WEBHOOK_ENABLE_ENDPOINT_ERROR, e);
    }
  }

  @Transactional
  public void disable(final UUID productId, final Integer endpointId) {
    try {
      final var entity = repository.findByIdAndProductId(endpointId, productId);
      entity.setEnabled(false);
      repository.save(entity);
    } catch (PersistenceException e) {
      throw AdminException.of("Failed to disable WhatsApp webhook endpoint",
          ErrorType.WEBHOOK_DISABLE_ENDPOINT_ERROR, e);
    }
  }

  @Transactional(readOnly = true)
  public List<? extends WhatsAppWebhookEndpointResult> getEnabledEndpoints(
      final UUID productId,
      final WhatsAppWebhookEventType eventType
  ) {
    final var endpoints = repository.findByProductIdAndEventTypeAndEnabled(productId, eventType, true);

    if (CollectionUtils.isEmpty(endpoints))
      return List.of();

    return endpoints.stream()
        .map(WhatsAppWebhookService::toDetailDto)
        .toList();
  }
}
