package com.hmg.notification.integration.api.webhook.model.communication.infobip.rcs;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;

/*
  Reference by : https://www.infobip.com/docs/api/channels/rcs/rcs-inbound-messages/receive-incoming-rcs
 */
public record InfobipRcsInboundEvent(
    List<InfobipRcsInbound> results,
    Integer messageCount,
    Integer pendingMessageCount
) {
  public record InfobipRcsInbound(
      String campaignReferenceId,
      String sender,
      String to,
      String integrationType,
      ZonedDateTime receivedAt,
      String interactionType,
      Integer rcsCount,
      String keyword,
      String messageId,
      String pairedMessageId,
      String callbackData,
      InfobipRcsInboundMessage message,
      InfobipRcsInboundPrice price,
      InfobipRcsInboundConversation conversation,
      InfobipInboundPlatform platform
  ) {}

  public record InfobipRcsInboundMessage(
      String type,
      String text
  ) {}

  public record InfobipRcsInboundPrice(
      String trafficType,
      BigDecimal pricePerMessage,
      String currency
  ) {}

  public record InfobipRcsInboundConversation(
      Boolean canInitiate,
      String id
  ) {}

  public record InfobipInboundPlatform(
      String applicationId,
      String entityId
  ) {}
}
