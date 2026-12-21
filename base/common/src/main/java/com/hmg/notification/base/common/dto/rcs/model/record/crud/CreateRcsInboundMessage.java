package com.hmg.notification.base.common.dto.rcs.model.record.crud;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

public interface CreateRcsInboundMessage {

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

  String trafficType();

}
