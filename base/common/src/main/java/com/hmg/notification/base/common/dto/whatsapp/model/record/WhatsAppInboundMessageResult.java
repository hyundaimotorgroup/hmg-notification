package com.hmg.notification.base.common.dto.whatsapp.model.record;

import com.hmg.notification.base.common.support.Creatable;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

public interface WhatsAppInboundMessageResult extends Creatable {

  Long id();

  UUID productId();

  UUID applicationId();

  UUID recordEntryId();

  Long recordId();

  String sender();

  String recipientNumber();

  String vendorMessageId();

  String messageJson();

  ZonedDateTime receivedAt();

  BigDecimal totalMessagePrice();

  String currency();

  ZonedDateTime createdAt();

  String createdBy();
}
