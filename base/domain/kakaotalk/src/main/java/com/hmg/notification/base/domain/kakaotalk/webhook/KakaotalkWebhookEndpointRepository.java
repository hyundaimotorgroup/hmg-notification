package com.hmg.notification.base.domain.kakaotalk.webhook;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface KakaotalkWebhookEndpointRepository extends JpaRepository<KakaotalkWebhookEndpointEntity, String> {

  KakaotalkWebhookEndpointEntity findByIdAndProductId(Integer id, UUID productId);

  List<KakaotalkWebhookEndpointEntity> findByProductId(UUID productId);

  List<KakaotalkWebhookEndpointEntity> findByProductIdAndEventTypeAndEnabled(UUID productId, String eventType, Boolean enabled);

}
