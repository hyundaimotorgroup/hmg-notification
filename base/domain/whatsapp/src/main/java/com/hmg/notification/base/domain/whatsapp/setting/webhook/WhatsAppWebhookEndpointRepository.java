package com.hmg.notification.base.domain.whatsapp.setting.webhook;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppWebhookEventType;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface WhatsAppWebhookEndpointRepository extends JpaRepository<WhatsAppWebhookEndpointEntity, Integer> {

  WhatsAppWebhookEndpointEntity findByIdAndProductId(Integer id, UUID productId);

  List<WhatsAppWebhookEndpointEntity> findByProductId(UUID productId);

  List<WhatsAppWebhookEndpointEntity> findByProductIdAndEventTypeAndEnabled(UUID productId, WhatsAppWebhookEventType eventType, Boolean enabled);

}
