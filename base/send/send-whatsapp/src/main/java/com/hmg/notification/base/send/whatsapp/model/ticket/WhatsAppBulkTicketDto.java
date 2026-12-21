package com.hmg.notification.base.send.whatsapp.model.ticket;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.admin.model.applications.whatsapp.WhatsAppApplication;
import com.hmg.notification.base.common.dto.admin.model.applications.whatsapp.WhatsAppApplicationResult;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppMessageMode;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTargetType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import com.hmg.notification.base.common.dto.whatsapp.model.record.WhatsAppRecordEntryResult;
import com.hmg.notification.base.common.dto.whatsapp.model.template.WhatsAppTemplatePayload;
import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;
import com.hmg.notification.base.common.ticket.topic.WhatsAppSendTicketTopic;
import com.hmg.notification.base.common.ticket.v2.BulkSendV2Ticket;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Builder(toBuilder = true)
public record WhatsAppBulkTicketDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    UUID templateId,
    WhatsAppTemplateLanguage language,
    String templateName,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime scheduledAt,
    SendType sendType,
    String credentialKey,
    String senderNumber,
    WhatsAppTargetType vendorTarget,
    String trackingKey,
    WhatsAppMessageMode messageMode,
    List<WhatsAppTicketDto> tickets,
    Long retryCount,
    String bulkId,
    DlqStepType dlqStepType
) implements BulkSendV2Ticket {

  @Override
  public String getTopic() {
    return WhatsAppSendTicketTopic.WHATSAPP_SEND_REQUEST.getTopic(dlqStepType);
  }

  /*
    requestClosedAt, submitClosedAt, scheduledAt are only used in bulk sending
   */
  public static WhatsAppBulkTicketDto initializeSingleSendTicket(
      final WhatsAppApplicationResult application,
      final WhatsAppTemplatePayload templatePayload,
      final String trackingKey,
      final UUID entryId,
      final List<WhatsAppTicketDto> tickets) {
    return WhatsAppBulkTicketDto.builder()
        .productId(application.productId())
        .applicationId(application.applicationId())
        .entryId(entryId)
        .templateId(templatePayload.entryId())
        .language(templatePayload.language())
        .templateName(templatePayload.name())
        .sendType(SendType.SINGLE)
        .credentialKey(application.vendorPayer().vendorId())
        .senderNumber(application.sender())
        .vendorTarget(WhatsAppTargetType.INFOBIP)
        .trackingKey(trackingKey)
        .messageMode(WhatsAppMessageMode.TEMPLATE)
        .retryCount(0L)
        .bulkId(null)
        .tickets(tickets)
        .dlqStepType(DlqStepType.INITIAL)
        .build();
  }

  public static WhatsAppBulkTicketDto initializeBulkSendTicket(
      final WhatsAppApplicationResult application,
      final WhatsAppTemplatePayload templatePayload,
      final WhatsAppRecordEntryResult recordEntry,
      final List<WhatsAppTicketDto> tickets) {
    final var requestAcceptedTickets = tickets.stream()
        .filter(t -> t.status() == WhatsAppRecordStatusType.REQUEST_ACCEPTED)
        .toList();

    return WhatsAppBulkTicketDto.builder()
        .productId(application.productId())
        .applicationId(application.applicationId())
        .entryId(recordEntry.entryId())
        .templateId(templatePayload.entryId())
        .language(templatePayload.language())
        .templateName(templatePayload.name())
        .sendType(SendType.BULK)
        .requestClosedAt(recordEntry.requestClosedAt())
        .submitClosedAt(recordEntry.submitClosedAt())
        .scheduledAt(recordEntry.scheduledAt())
        .credentialKey(application.vendorPayer().vendorId())
        .senderNumber(application.sender())
        .vendorTarget(WhatsAppTargetType.INFOBIP)
        .trackingKey(recordEntry.trackingKey())
        .messageMode(WhatsAppMessageMode.TEMPLATE)
        .retryCount(0L)
        .bulkId(null)
        .tickets(requestAcceptedTickets)
        .dlqStepType(DlqStepType.INITIAL)
        .build();
  }
}
