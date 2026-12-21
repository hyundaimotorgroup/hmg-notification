package com.hmg.notification.base.domain.email.webhook;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface EmailWebhookEndpointRepository extends
    JpaRepository<EmailWebhookEndpointEntity, Integer> {

  EmailWebhookEndpointEntity findByIdAndProductId(Integer id, UUID productId);

  List<EmailWebhookEndpointEntity> findByProductId(UUID productId);

  List<EmailWebhookEndpointEntity> findByProductIdAndEventTypeAndEnabled(UUID productId, String eventType, Boolean enabled);

}
