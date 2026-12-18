package com.hmg.notification.integration.api.webhook.model.communication.infobip.rcs;

import java.time.ZonedDateTime;
import java.util.List;

/*
  Reference by : https://www.infobip.com/docs/api/channels/rcs/rcs-logs-and-status-reports/receive-outbound-rcs-message-delivery-reports
*/
public record InfobipRcsDeliveryReportEvent(
  List<InfobipRcsDeliveryReport> results
) {

  public record InfobipRcsDeliveryReport(
      String bulkId,
      String channel,
      InfobipRcsDeliveryPrice price,
      InfobipRcsDeliveryStatus status,
      InfobipRcsDeliveryError error,
      InfobipRcsDeliveryConversation conversation,
      String messageId,
      ZonedDateTime doneAt,
      String interactionType,
      Integer messageCount,
      ZonedDateTime sentAt,
      String mccMnc,
      String callbackData,
      String to,
      String sender,
      InfobipRcsDeliveryPlatform platform,
      String campaignReferenceId
  ) {}

  public record InfobipRcsDeliveryPrice(
      String trafficType,
      Double pricePerMessage,
      String currency
  ) {}

  public record InfobipRcsDeliveryStatus(
      Integer groupId,
      String groupName,
      Integer id,
      String name,
      String description,
      String action
  ) {}

  public record InfobipRcsDeliveryError(
      Integer groupId,
      String groupName,
      Integer id,
      String name,
      String description,
      Boolean permanent
  ) {}

  public record InfobipRcsDeliveryConversation(
      Boolean canInitiate,
      String id
  ) {}

  public record InfobipRcsDeliveryPlatform(
      String entityId,
      String applicationId
  ) {}
}
