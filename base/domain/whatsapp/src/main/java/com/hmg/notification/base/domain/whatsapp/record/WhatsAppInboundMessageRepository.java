package com.hmg.notification.base.domain.whatsapp.record;

import org.springframework.data.jpa.repository.JpaRepository;

public interface WhatsAppInboundMessageRepository extends JpaRepository<WhatsAppInboundMessageEntity, Long> {

}
