package com.hmg.notification.integration.api.webhook.model.communication.infobip.whatsapp;

import java.time.ZonedDateTime;
import java.util.List;

public record InfobipWhatsAppDeliveryReportEvent(
    List<InfobipWhatsAppDeliveryReport> results
) {

  public record InfobipWhatsAppDeliveryReport(
      String bulkId,
      InfobipWhatsAppPrice price,
      InfobipWhatsAppDeliveryStatus status,
      InfobipWhatsAppDeliveryStatusError error,
      String messageId,
      ZonedDateTime doneAt,
      Integer messageCount,
      ZonedDateTime sentAt,
      String callbackData,
      String to,
      String channel
  ) {

  }

  public record InfobipWhatsAppPrice(
      Double pricePerMessage,
      String currency
  ) {

  }

  public record InfobipWhatsAppDeliveryStatus(
      Integer id,
      Integer groupId,
      String groupName,
      String name,
      String description
  ) {

  }

  public record InfobipWhatsAppDeliveryStatusError(
      Integer id,
      String name,
      String description,
      Integer groupId,
      String groupName,
      Boolean permanent
  ) {

  }

}
