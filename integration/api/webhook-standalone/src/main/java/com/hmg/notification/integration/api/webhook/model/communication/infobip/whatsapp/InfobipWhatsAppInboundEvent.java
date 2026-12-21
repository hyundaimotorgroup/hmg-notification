package com.hmg.notification.integration.api.webhook.model.communication.infobip.whatsapp;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import lombok.Builder;

public record InfobipWhatsAppInboundEvent(
    List<InfobipWhatsAppInbound> results,
    Integer messageCount,
    Integer pendingMessageCount
) {

  public record InfobipWhatsAppInbound(
      String entityId,
      String applicationId,
      String from,
      String to,
      String integrationType,
      ZonedDateTime receivedAt,
      String keyword,
      String messageId,
      String pairedMessageId,
      String callbackData,
      InfobipWhatsAppInboundMessage message,
      InfobipWhatsAppInboundPrice price,
      InfobipWhatsAppInboundContact contact,
      InfobipWhatsAppInboundIdentity identity
  ) {

  }

  @Builder
  public record InfobipWhatsAppInboundMessage(
      String type,
      String text,
      String payload,
      Integer latitude,
      Integer longitude,
      String address,
      String name,
      String url,
      String caption,
      String id,
      String title,
      String description,
      String emoji,
      String action,
      InfobipWhatsAppInboundMessageContext context,
      InfobipWhatsAppInboundMessageContext referral
  ) {

  }

  public record InfobipWhatsAppInboundMessageContext(
      String from,
      String id,
      String groupId,
      InfobipWhatsAppInboundMessageReferredProduct referredProduct
  ) {

  }

  public record InfobipWhatsAppInboundMessageReferredProduct(
      String catalogId,
      String productRetailerId
  ) {

  }

  public record InfobipWhatsAppInboundPrice(
      BigDecimal pricePerMessage,
      String currency
  ) {

  }

  public record InfobipWhatsAppInboundContact(
      String name
  ) {

  }

  public record InfobipWhatsAppInboundIdentity(
      Boolean acknowledged,
      String hash,
      String createdAt
  ) {

  }
}
