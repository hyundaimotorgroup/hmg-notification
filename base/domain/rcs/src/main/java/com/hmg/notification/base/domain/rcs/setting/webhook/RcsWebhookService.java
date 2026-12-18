package com.hmg.notification.base.domain.rcs.setting.webhook;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsWebhookEventType;
import com.hmg.notification.base.common.dto.rcs.model.setting.RcsWebhookEndpointResult;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.RcsException;
import com.hmg.notification.base.domain.rcs.setting.webhook.model.dto.RcsWebhookDetailDto;
import jakarta.persistence.PersistenceException;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

@Slf4j
@Service
public class RcsWebhookService {

  private final RcsWebhookEndpointRepository repository;

  public RcsWebhookService(
      final RcsWebhookEndpointRepository rcsWebhookEndpointRepository,
      final RcsWebhookClient rcsWebhookClient) {
    this.repository = rcsWebhookEndpointRepository;
  }

  private static RcsWebhookDetailDto toDetailDto(RcsWebhookEndpointEntity entity) {
    return RcsWebhookDetailDto.builder()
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
  public RcsWebhookEndpointResult register(
      final UUID productId,
      final RcsWebhookEventType eventType,
      final String url
  ) {
    try {
      var entity = RcsWebhookEndpointEntity.builder()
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
  public List<? extends RcsWebhookEndpointResult> getAll(final UUID productId) {
    final var entities = repository.findByProductId(productId);

    if (CollectionUtils.isEmpty(entities)) {
      return Collections.emptyList();
    }

    return entities.stream()
        .map(RcsWebhookService::toDetailDto)
        .toList();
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

  @Transactional(readOnly = true)
  public List<? extends RcsWebhookEndpointResult> getEnabledRcsWebhookEndpoints(
      final UUID productId,
      final RcsWebhookEventType eventType
  ) {
    try {
      final var endpoints = repository.findByProductIdAndEventTypeAndEnabled(
          productId, eventType, true);

      if (CollectionUtils.isEmpty(endpoints))
        return List.of();

      return endpoints.stream()
          .map(RcsWebhookService::toDetailDto)
          .toList();
    } catch (PersistenceException e) {
      throw RcsException.of(ErrorType.WEBHOOK_REQUESTING_ERROR);
    }

  }

}
