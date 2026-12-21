package com.hmg.notification.base.domain.rcs.setting.webhook;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsWebhookEventType;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RcsWebhookEndpointRepository extends JpaRepository<RcsWebhookEndpointEntity, Integer> {

  List<RcsWebhookEndpointEntity> findByProductId(UUID productId);

  RcsWebhookEndpointEntity findByIdAndProductId(Integer id, UUID productId);

  List<RcsWebhookEndpointEntity> findByProductIdAndEventTypeAndEnabled(UUID productId, RcsWebhookEventType eventType, Boolean enabled);

}
