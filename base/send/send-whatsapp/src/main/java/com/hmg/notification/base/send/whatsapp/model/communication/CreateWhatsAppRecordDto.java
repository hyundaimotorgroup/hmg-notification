package com.hmg.notification.base.send.whatsapp.model.communication;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.admin.model.applications.whatsapp.WhatsAppApplication;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppMessageMode;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTargetType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import com.hmg.notification.base.common.dto.whatsapp.model.communicate.WhatsAppSendParameter;
import com.hmg.notification.base.common.dto.whatsapp.model.record.WhatsAppRecordEntryResult;
import com.hmg.notification.base.common.dto.whatsapp.model.record.crud.CreateWhatsAppRecord;
import com.hmg.notification.base.common.dto.whatsapp.model.template.WhatsAppTemplatePayload;
import java.util.UUID;
import lombok.Builder;
import lombok.With;

@Builder(toBuilder = true)
public record CreateWhatsAppRecordDto(
    UUID productId,

    UUID applicationId,

    UUID entryId,

    String idempotencyKey,

    String trackingKey,

    @With
    Long globalUniqueId,

    UUID templateId,

    String templateName,

    WhatsAppSendParameter parameter,

    WhatsAppTemplateLanguage language,

    WhatsAppMessageMode messageMode,

    SendType sendType,

    String sender,

    String recipientNumber,

    @With
    Integer countryCode,

    WhatsAppTargetType vendorTarget
) implements CreateWhatsAppRecord {

  /*
    globalUniqueId, countryCode are allocated when creating record
   */
  public static CreateWhatsAppRecordDto of(
      final SendType sendType,
      final WhatsAppApplication whatsAppApplication,
      final WhatsAppTemplatePayload whatsAppTemplate,
      final WhatsAppRecordEntryResult recordEntry,
      final String recipientNumber,
      final String idempotencyKey,
      final WhatsAppSendParameter parameter
  ) {
    return CreateWhatsAppRecordDto.builder()
        .productId(recordEntry.productId())
        .applicationId(recordEntry.applicationId())
        .entryId(recordEntry.entryId())
        .templateId(whatsAppTemplate.entryId())
        .templateName(whatsAppTemplate.name())
        .language(whatsAppTemplate.language())
        .parameter(parameter)
        .sendType(sendType)
        .messageMode(WhatsAppMessageMode.TEMPLATE)
        .sender(whatsAppApplication.sender())
        .trackingKey(recordEntry.trackingKey())
        .idempotencyKey(idempotencyKey)
        .recipientNumber(recipientNumber)
        .vendorTarget(WhatsAppTargetType.INFOBIP)
        .build();
  }
}
