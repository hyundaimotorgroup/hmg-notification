package com.hmg.notification.base.send.whatsapp.model.communication;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.admin.model.applications.whatsapp.WhatsAppApplication;
import com.hmg.notification.base.common.dto.admin.model.applications.whatsapp.WhatsAppApplicationResult;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppMessageMode;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTargetType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import com.hmg.notification.base.common.dto.whatsapp.model.record.crud.CreateWhatsAppRecordEntry;
import com.hmg.notification.base.common.dto.whatsapp.model.template.WhatsAppTemplatePayload;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record CreateWhatsAppRecordEntryDto(
    UUID productId,

    UUID applicationId,

    UUID templateId,

    WhatsAppTemplateLanguage language,

    String templateName,

    String trackingKey,

    SendType sendType,

    WhatsAppMessageMode messageMode,

    WhatsAppTargetType vendorTarget,

    ZonedDateTime requestClosedAt,

    ZonedDateTime submitClosedAt,

    ZonedDateTime scheduledAt
) implements CreateWhatsAppRecordEntry {

  public static CreateWhatsAppRecordEntryDto ofSingle(
      final WhatsAppApplicationResult whatsAppApplication,
      final WhatsAppTemplatePayload whatsAppTemplate,
      final String trackingKey) {
    return CreateWhatsAppRecordEntryDto.builder()
        .productId(whatsAppApplication.productId())
        .applicationId(whatsAppApplication.applicationId())
        .templateId(whatsAppTemplate.entryId())
        .templateName(whatsAppTemplate.name())
        .language(whatsAppTemplate.language())
        .trackingKey(trackingKey)
        .sendType(SendType.SINGLE)
        .messageMode(WhatsAppMessageMode.TEMPLATE)
        .vendorTarget(WhatsAppTargetType.INFOBIP)
        .build();
  }

  public static CreateWhatsAppRecordEntryDto ofBulk(
      final WhatsAppApplicationResult whatsAppApplication,
      final WhatsAppTemplatePayload whatsAppTemplate,
      final String trackingKey,
      final ZonedDateTime requestClosedAt,
      final ZonedDateTime submitClosedAt,
      final ZonedDateTime scheduledAt) {
    return CreateWhatsAppRecordEntryDto.builder()
        .productId(whatsAppApplication.productId())
        .applicationId(whatsAppApplication.applicationId())
        .templateId(whatsAppTemplate.entryId())
        .templateName(whatsAppTemplate.name())
        .language(whatsAppTemplate.language())
        .trackingKey(trackingKey)
        .sendType(SendType.BULK)
        .messageMode(WhatsAppMessageMode.TEMPLATE)
        .vendorTarget(WhatsAppTargetType.INFOBIP)
        .requestClosedAt(requestClosedAt)
        .submitClosedAt(submitClosedAt)
        .scheduledAt(scheduledAt)
        .build();
  }
}
