package com.hmg.notification.base.common.ticket.ticket.rcs;

import java.util.UUID;

public interface RcsInboundTicket {

  UUID productId();

  UUID entryId();

  UUID templateId();

  String sender();

  String receiverNumber();

  Object message();

  String idempotencyKey();

  String trackingKey();
}
