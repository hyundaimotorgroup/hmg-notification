package com.hmg.notification.base.domain.event.message;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.event.enumerate.EventSubscriptionType;
import com.hmg.notification.base.common.dto.event.model.EventSubscriptionResult;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.domain.event.message.model.dto.EventSubscriptionDetailDto;
import jakarta.persistence.PersistenceException;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

@Service
public class EventSubscriptionService {

  private final EventSubscriptionRepository eventSubscriptionRepository;

  public EventSubscriptionService(
      final EventSubscriptionRepository eventSubscriptionRepository
  ) {
    this.eventSubscriptionRepository = eventSubscriptionRepository;
  }

  private static EventSubscriptionDetailDto toDetailDto(final EventSubscriptionEntity entity) {
    return EventSubscriptionDetailDto.builder()
        .id(entity.getId())
        .productId(entity.getProductId())
        .notificationType(entity.getNotificationType())
        .eventType(entity.getEventType())
        .groupId(entity.getGroupId())
        .enabled(entity.getEnabled())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .build();
  }

  @Transactional
  public EventSubscriptionResult registerSubscription(
      final UUID productId,
      final NotificationType notificationType,
      final EventSubscriptionType eventType,
      final String groupId
  ) {
    try {
      var entity = EventSubscriptionEntity.builder()
          .productId(productId)
          .notificationType(notificationType)
          .eventType(eventType)
          .groupId(groupId)
          .enabled(true)
          .build();

      var savedEntity = eventSubscriptionRepository.save(entity);

      return toDetailDto(savedEntity);
    } catch (PersistenceException e) {
      throw AdminException.of("Failed to register event subscription",
          ErrorType.EVENT_SUBSCRIPTION_REGISTERING_ERROR);
    }
  }

  @Transactional(readOnly = true)
  public Boolean isAlreadySaved(
      final UUID productId
  ) {
    try {
      return eventSubscriptionRepository.existsByProductId(productId);
    } catch (PersistenceException e) {
      throw AdminException.of("Failed to load event subscription",
          ErrorType.EVENT_SUBSCRIPTION_LOAD_ERROR);
    }
  }

  @Transactional(readOnly = true)
  public List<? extends EventSubscriptionResult> getAll(
      final UUID productId) {
    try {
      final var entities = eventSubscriptionRepository.findByProductId(productId);

      if (CollectionUtils.isEmpty(entities)) {
        return Collections.emptyList();
      }

      return entities.stream()
          .map(EventSubscriptionService::toDetailDto)
          .toList();
    } catch (PersistenceException e) {
      throw AdminException.of("Failed to load event subscription",
          ErrorType.EVENT_SUBSCRIPTION_LOAD_ERROR);
    }
  }

  @Transactional
  public void delete(
      final UUID productId,
      final Integer subscriptionId) {
    try {
      final var entity = eventSubscriptionRepository.findByIdAndProductId(subscriptionId, productId);

      eventSubscriptionRepository.delete(entity);
    } catch (PersistenceException e) {
      throw AdminException.of("Failed to delete event subscription",
          ErrorType.EVENT_SUBSCRIPTION_DELETING_ERROR);
    }
  }

  @Transactional
  public void unsubscribe(
      final UUID productId,
      final Integer subscriptionId) {
    try {
      final var entity = eventSubscriptionRepository.findByIdAndProductId(subscriptionId, productId);
      entity.setEnabled(false);

      eventSubscriptionRepository.save(entity);
    } catch (PersistenceException e) {
      throw AdminException.of("Failed to unsubscribe event subscription",
          ErrorType.EVENT_SUBSCRIPTION_UNSUBSCRIBE_ERROR);
    }
  }

  @Transactional
  public void subscribe(
      final UUID productId,
      final Integer subscriptionId
  ) {
    try {
      final var entity = eventSubscriptionRepository.findByIdAndProductId(subscriptionId, productId);
      entity.setEnabled(true);

      eventSubscriptionRepository.save(entity);
    } catch (PersistenceException e) {
      throw AdminException.of("Failed to subscribe event subscription",
          ErrorType.EVENT_SUBSCRIPTION_SUBSCRIBE_ERROR);
    }
  }

  @Transactional(readOnly = true)
  @Cacheable(value = "eventSubscription", cacheManager = "cacheManager")
  public EventSubscriptionResult getEnabledSubscribe(
      final UUID productId,
      final NotificationType notificationType,
      final EventSubscriptionType eventSubscriptionType
  ) {
    try {
      final var entity = eventSubscriptionRepository
          .findByProductIdAndNotificationTypeAndEventTypeAndEnabledTrue(productId, notificationType, eventSubscriptionType);

      if (entity == null)
        return null;

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      throw AdminException.of("Failed to get event subscription",
          ErrorType.EVENT_SUBSCRIPTION_LOAD_ERROR
      );
    }
  }
}
