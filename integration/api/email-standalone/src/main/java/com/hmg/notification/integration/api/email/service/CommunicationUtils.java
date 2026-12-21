package com.hmg.notification.integration.api.email.service;

import com.hmg.notification.integration.api.email.model.communication.attachment.AttachmentWithIdResponse;
import com.hmg.notification.integration.api.email.model.communication.record.RecordEntryResponse;
import com.hmg.notification.integration.api.email.model.communication.record.RecordResponse;
import com.hmg.notification.integration.api.email.model.communication.record.RecordSingleResponse;
import com.hmg.notification.integration.api.email.model.communication.send.SyncSendMultipleRequest;
import com.hmg.notification.integration.api.email.model.communication.send.SyncSendMultipleResponse;
import com.hmg.notification.integration.api.email.model.communication.send.SyncSendSingleRequest;
import com.hmg.notification.integration.api.email.model.communication.send.SyncSendSingleResponse;
import com.hmg.notification.integration.api.email.model.communication.sender.SenderResponse;
import com.hmg.notification.integration.api.email.model.communication.template.TemplateResponse;
import com.hmg.notification.integration.api.email.model.communication.webhook.WebhookEndpointResponse;
import com.hmg.notification.integration.api.email.model.dto.SendSingleTargetDto;
import com.hmg.notification.base.common.dto.admin.model.applications.email.EmailApplicationResult;
import com.hmg.notification.base.common.dto.email.model.record.EmailRecordAttachment;
import com.hmg.notification.base.common.dto.email.model.record.EmailRecordEntryResult;
import com.hmg.notification.base.common.dto.email.model.record.EmailRecordResult;
import com.hmg.notification.base.common.dto.email.model.send.EmailSendSingleTarget;
import com.hmg.notification.base.common.dto.email.model.template.EmailPayloadAttachment;
import com.hmg.notification.base.common.dto.email.model.template.EmailPayloadAttachmentResult;
import com.hmg.notification.base.common.dto.email.model.template.EmailTemplateEntryResult;
import com.hmg.notification.base.common.dto.email.model.template.EmailTemplatePayloadResult;
import com.hmg.notification.base.common.dto.email.model.template.EmailTemplatePayloadsResult;
import com.hmg.notification.base.common.dto.email.model.template.EmailTemplateResult;
import com.hmg.notification.base.common.dto.email.model.webhook.EmailWebhookEndpointResult;
import com.hmg.notification.base.domain.email.template.EmailTemplateService;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

public class CommunicationUtils {

  static SenderResponse toResponse(
      final EmailApplicationResult result) {
    return SenderResponse.builder()
        .applicationId(result.applicationId().toString())
        .email(result.fromEmail())
        .name(result.fromName())
        .sectors(result.sectors())
        .createdAt(result.createdAt())
        .createdBy(result.createdBy())
        .updatedAt(result.updatedAt())
        .updatedBy(result.updatedBy())
        .build();
  }

  static TemplateResponse toResponse(
      final EmailTemplateEntryResult templateEntry,
      final EmailTemplatePayloadResult templatePayload,
      final List<? extends EmailPayloadAttachmentResult> attachments) {
    return TemplateResponse.builder()
        .templateId(templateEntry.entryId().toString())
        .name(templateEntry.name())
        .description(templateEntry.description())
        .subject(templatePayload.subject())
        .text(templatePayload.text())
        .html(templatePayload.html())
        .attachments(Stream.ofNullable(attachments)
            .flatMap(List::stream)
            .map(CommunicationUtils::toResponse)
            .toList())
        .deliveryType(templatePayload.deliveryType().name())
        .sectors(templateEntry.sectors())
        .createdAt(templateEntry.createdAt())
        .createdBy(templateEntry.createdBy())
        .updatedAt(templateEntry.updatedAt())
        .updatedBy(templateEntry.updatedBy())
        .build();
  }

  static TemplateResponse toResponse(
      final EmailTemplateEntryResult templateEntry,
      final EmailTemplatePayloadResult templatePayload) {
    return TemplateResponse.builder()
        .templateId(templateEntry.entryId().toString())
        .name(templateEntry.name())
        .description(templateEntry.description())
        .subject(templatePayload.subject())
        .text(templatePayload.text())
        .html(templatePayload.html())
        .attachments(Stream.ofNullable(templatePayload.attachments())
            .flatMap(List::stream)
            .map(CommunicationUtils::toResponse)
            .toList())
        .deliveryType(templatePayload.deliveryType().name())
        .sectors(templateEntry.sectors())
        .createdAt(templateEntry.createdAt())
        .createdBy(templateEntry.createdBy())
        .updatedAt(templateEntry.updatedAt())
        .updatedBy(templateEntry.updatedBy())
        .build();
  }

  // TODO:: 현재는 Payload가 하나일 경우만 생각함,
  //  이후 payload가 여러개가 된다면 TemplateResponse 형상 변경해야함
  static TemplateResponse toResponse(final EmailTemplatePayloadsResult entry) {
    var payload = entry.payloads().get(EmailTemplateService.DEFAULT_LOCALE);
    return TemplateResponse.builder()
        .templateId(entry.entryId().toString())
        .name(entry.name())
        .description(entry.description())
        .subject(payload == null ? null : payload.subject())
        .text(payload == null ? null : payload.text())
        .html(payload == null ? null : payload.html())
        .attachments(Stream.ofNullable(payload == null ? null : payload.attachments())
            .flatMap(List::stream)
            .map(CommunicationUtils::toResponse)
            .toList())
        .deliveryType(payload == null ? null : payload.deliveryType().name())
        .sectors(entry.sectors())
        .createdAt(entry.createdAt())
        .createdBy(entry.createdBy())
        .updatedAt(entry.updatedAt())
        .updatedBy(entry.updatedBy())
        .build();
  }

  static TemplateResponse toResponse(final EmailTemplateResult result) {
    return TemplateResponse.builder()
        .templateId(result.entryId().toString())
        .name(result.name())
        .description(result.description())
        .subject(result.subject())
        .html(result.html())
        .text(result.text())
        .deliveryType(result.deliveryType().name())
        .attachments(Stream.ofNullable(result.attachments())
            .flatMap(List::stream)
            .map(CommunicationUtils::toResponse)
            .toList())
        .sectors(result.sectors())
        .createdAt(result.createdAt())
        .createdBy(result.createdBy())
        .updatedAt(result.updatedAt())
        .updatedBy(result.updatedBy())
        .build();
  }

  private static SyncSendSingleResponse toResponse(
      final SyncSendSingleResponse.SyncSendSingleResponseBuilder builder,
      EmailRecordResult record) {
    return builder.senderEmail(record.fromEmail())
        .senderName(record.fromName())
        .receiverEmail(record.toEmail())
        .receiverName(record.toName())
        .subject(record.subject())
        .status(record.status().name())
        .reason(record.failedReason())
        .text(record.text())
        .html(record.html())
        .attachments(Stream.ofNullable(record.attachments())
            .flatMap(List::stream)
            .map(CommunicationUtils::toResponse)
            .toList())
        .deliveryType(record.deliveryType().name())
        .requestedAt(record.requestedAt())
        .build();
  }

  static SyncSendSingleResponse toResponse(
      final EmailRecordEntryResult entry,
      final EmailRecordResult record) {
    var singleBuilder = SyncSendSingleResponse.builder().recordId(entry.entryId().toString());

    return toResponse(singleBuilder, record);
  }

  static SyncSendMultipleResponse toResponse(
      final EmailRecordEntryResult entry,
      final List<EmailRecordResult> records) {
    var singleBuilder = SyncSendSingleResponse.builder().recordId(entry.entryId().toString());
    return SyncSendMultipleResponse.builder()
        .results(records.stream().map(record -> toResponse(singleBuilder, record)).toList())
        .build();
  }

  static SyncSendMultipleResponse toResponse(
      final UUID recordId,
      final List<? extends EmailRecordResult> records) {
    var singleBuilder = SyncSendSingleResponse.builder().recordId(recordId.toString());
    return SyncSendMultipleResponse.builder()
        .results(records.stream().map(record -> toResponse(singleBuilder, record)).toList())
        .build();
  }

  static AttachmentWithIdResponse toResponse(final EmailPayloadAttachment result) {
    return AttachmentWithIdResponse.builder()
        .attachmentId(result.attachmentId())
        .filename(result.filename())
        .size(result.size())
        .build();
  }

  static AttachmentWithIdResponse toResponse(final EmailRecordAttachment result) {
    return AttachmentWithIdResponse.builder()
        .attachmentId(result.attachmentId())
        .filename(result.filename())
        .size(result.size())
        .build();
  }

  static RecordEntryResponse toResponse(final EmailRecordEntryResult result) {
    return RecordEntryResponse.builder()
        .recordId(result.entryId().toString())
        .productId(Objects.toString(result.productId(), null))
        .applicationId(Objects.toString(result.applicationId(), null))
        .fromEmail(Objects.toString(result.senderEmail(), null))
        .templateId(Objects.toString(result.templateId(), null))
        .templateName(result.templateName())
        .sendType(result.sendType().name())
        .resendStatus(result.resendStatus())
        .resentByRecordId(Objects.toString(result.resentByRecordId(), null))
        .publishedAt(result.publishedAt())
        .requestClosedAt(result.requestClosedAt())
        .submitClosedAt(result.submitClosedAt())
        .canceledAt(result.canceledAt())
        .scheduledAt(result.scheduledAt())
        .createdAt(result.createdAt())
        .createdBy(result.createdBy())
        .updatedAt(result.updatedAt())
        .updatedBy(result.updatedBy())
        .build();
  }

  static RecordResponse toResponse(final EmailRecordResult result) {
    return RecordResponse.builder()
        .recordId(result.entryId().toString())
        .recordNumber(result.recordId())
        .senderEmail(result.fromEmail())
        .senderName(result.fromName())
        .receiverEmail(result.toEmail())
        .receiverName(result.toName())
        .subject(result.subject())
        .text(result.text())
        .html(result.html())
        .status(result.status().name())
        .eventType(result.eventType() == null ? null : result.eventType().name())
        .bulkRecordNumber(result.bulkRecordNumber())
        .attachments(Stream.ofNullable(result.attachments())
            .flatMap(List::stream)
            .map(CommunicationUtils::toResponse)
            .toList())
        .requestedAt(result.requestedAt())
        .submittedAt(result.submittedAt())
        .deliveredAt(result.deliveredAt())
        .openedAt(result.openedAt())
        .primaryFailureType(result.primaryDeliveryFailedType())
        .secondaryFailureType(result.secondaryDeliveryFailedType())
        .failedAt(result.failedAt())
        .resultCode(result.resultCode())
        .failedReason(result.failedReason())
        .build();
  }

  static RecordSingleResponse toSingleResponse(final EmailRecordResult result) {
    return RecordSingleResponse.builder()
        .recordId(result.entryId().toString())
        .recordNumber(result.recordId())
        .recipientEmail(result.toEmail())
        .recipientName(result.toName())
        .senderEmail(result.fromEmail())
        .senderName(result.fromName())
        .templateId(result.templateId().toString())
        .templateName(result.templateName())
        .submittedAt(result.submittedAt())
        .requestedAt(result.requestedAt())
        .deliveredAt(result.deliveredAt())
        .openedAt(result.openedAt())
        .createdAt(result.createdAt())
        .createdBy(result.createdBy())
        .status(result.status().name())
        .eventType(result.eventType() == null ? null : result.eventType().name())
        .resultCode(result.resultCode())
        .failedReason(result.failedReason())
        .build();
  }

  static WebhookEndpointResponse toResponse(final EmailWebhookEndpointResult endpoint) {
    return WebhookEndpointResponse.builder()
        .endpointId(endpoint.endpointId())
        .eventType(endpoint.eventType())
        .url(endpoint.url())
        .enabled(endpoint.enabled())
        .createdAt(endpoint.createdAt())
        .createdBy(endpoint.createdBy())
        .updateAt(endpoint.updatedAt())
        .updatedBy(endpoint.updatedBy())
        .build();
  }

  public static EmailSendSingleTarget toDto(final SyncSendSingleRequest request) {
    return SendSingleTargetDto.builder()
        .email(request.email())
        .name(request.name())
        .localPart(request.from() == null ? null : request.from().localPart())
        .parameters(request.parameters())
        .build();
  }

  public static List<EmailSendSingleTarget> toDto(final List<SyncSendMultipleRequest> requests) {
    return requests.stream().map(CommunicationUtils::toDto).toList();
  }

  private static EmailSendSingleTarget toDto(SyncSendMultipleRequest request) {
    return SendSingleTargetDto.builder()
        .email(request.email())
        .name(request.name())
        .parameters(request.parameters())
        .build();
  }
}
