package com.hmg.notification.integration.api.webhook.model.communication.infobip.whatsapp;

import java.time.ZonedDateTime;
import java.util.List;

public record InfobipWhatsAppSeenEvent(
    List<InfobipWhatsAppSeen> results
) {

  public record InfobipWhatsAppSeen(
      String messageId,
      String from,
      String to,
      ZonedDateTime sentAt,
      ZonedDateTime seenAt,
      String applicationId,
      String entityId
  ) {

  }
}
