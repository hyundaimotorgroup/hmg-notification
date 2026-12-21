package com.hmg.notification.base.domain.event.message;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.event.enumerate.EventSubscriptionType;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EventSubscriptionRepository extends JpaRepository<EventSubscriptionEntity, Integer> {

  Boolean existsByProductId(UUID productId);

  List<EventSubscriptionEntity> findByProductId(UUID productId);

  EventSubscriptionEntity findByIdAndProductId(Integer id, UUID productId);

  EventSubscriptionEntity findByProductIdAndNotificationTypeAndEventTypeAndEnabledTrue(UUID productId, NotificationType notificationType, EventSubscriptionType type);
}
