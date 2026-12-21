package com.hmg.notification.base.common.dto.rcs.model.record;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

public interface RcsInboundMessage {

  Long id();

  UUID productId();

  UUID applicationId();

  UUID recordEntryId();

  Long recordId();

  String vendorMessageId();

  String sender();

  String recipientNumber();

  String messageJson();

  ZonedDateTime receivedAt();

  BigDecimal totalMessagePrice();

  String currency();

  String trafficType();

}
