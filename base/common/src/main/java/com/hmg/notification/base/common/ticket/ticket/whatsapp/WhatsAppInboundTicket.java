package com.hmg.notification.base.common.ticket.ticket.whatsapp;

import java.util.UUID;

public interface WhatsAppInboundTicket {

  UUID productId();

  UUID entryId();

  UUID templateId();

  String sender();

  String receiverNumber();

  Object message();

  String idempotencyKey();

  String trackingKey();
}