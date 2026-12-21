package com.hmg.notification.base.send.whatsapp.model.communication;

import java.time.ZonedDateTime;

public record WhatsAppBulkSendSchedule(
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime scheduledAt) {

  public static WhatsAppBulkSendSchedule of(
      final ZonedDateTime requestClosedAt,
      final ZonedDateTime submitClosedAt,
      final ZonedDateTime scheduledAt) {
    return new WhatsAppBulkSendSchedule(requestClosedAt, submitClosedAt, scheduledAt);
  }
}