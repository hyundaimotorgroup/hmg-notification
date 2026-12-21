package com.hmg.notification.base.domain.sms.setting.webhook;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface SmsWebhookEndpointRepository extends JpaRepository<SmsWebhookEndpointEntity, String> {

  SmsWebhookEndpointEntity findByIdAndProductId(Integer id, UUID productId);

  List<SmsWebhookEndpointEntity> findByProductId(UUID productId);
  
  List<SmsWebhookEndpointEntity> findByProductIdAndEventTypeAndEnabled(UUID productId, String eventType, Boolean enabled);

}
