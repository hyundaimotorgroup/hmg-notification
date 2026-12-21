package com.hmg.notification.integration.api.sms.service;

import static com.hmg.notification.base.common.utils.SafeNullUtils.safeToString;

import com.hmg.notification.base.common.dto.admin.model.applications.sms.SmsApplicationResult;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.common.dto.sms.model.optout.SmsOptOutedNumberResult;
import com.hmg.notification.base.common.dto.sms.model.record.SmsRecordEntryResult;
import com.hmg.notification.base.common.dto.sms.model.record.SmsRecordResult;
import com.hmg.notification.base.common.dto.sms.model.setting.advertisement.SmsAdvertisementOptOutSettingResult;
import com.hmg.notification.base.common.dto.sms.model.setting.advertisement.SmsAdvertisementSettingResult;
import com.hmg.notification.base.common.dto.sms.model.setting.webhook.SmsWebhookEndpointResult;
import com.hmg.notification.base.common.dto.sms.model.template.SmsPayloadAttachment;
import com.hmg.notification.base.common.dto.sms.model.template.SmsPayloadAttachmentResult;
import com.hmg.notification.base.common.dto.sms.model.template.SmsTemplateEntryResult;
import com.hmg.notification.base.common.dto.sms.model.template.SmsTemplatePayloadResult;
import com.hmg.notification.base.common.dto.sms.model.template.SmsTemplateWithPayloadResult;
import com.hmg.notification.base.common.dto.sms.model.template.SmsTemplateWithPayloadsResult;
import com.hmg.notification.integration.api.sms.model.communication.attachment.AttachmentWithIdResponse;
import com.hmg.notification.integration.api.sms.model.communication.optout.OptOutedNumberResponse;
import com.hmg.notification.integration.api.sms.model.communication.record.RecordEntryPageResponse;
import com.hmg.notification.integration.api.sms.model.communication.record.RecordEntryResponse;
import com.hmg.notification.integration.api.sms.model.communication.record.RecordPageResponse;
import com.hmg.notification.integration.api.sms.model.communication.record.RecordResponse;
import com.hmg.notification.integration.api.sms.model.communication.record.RecordSingleResponse;
import com.hmg.notification.integration.api.sms.model.communication.send.SendSingleResponse;
import com.hmg.notification.integration.api.sms.model.communication.sender.SenderResponse;
import com.hmg.notification.integration.api.sms.model.communication.setting.advertisement.AdvertisementOptOutSettingResponse;
import com.hmg.notification.integration.api.sms.model.communication.setting.advertisement.AdvertisementSettingResponse;
import com.hmg.notification.integration.api.sms.model.communication.setting.webhook.WebhookEndpointResponse;
import com.hmg.notification.integration.api.sms.model.communication.template.TemplateResponse;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.data.domain.Slice;

public class CommunicationUtils {

  static SenderResponse toResponse(final SmsApplicationResult result) {
    return SenderResponse.builder()
        .applicationId(result.applicationId().toString())
        .senderNumber(result.senderNumber())
        .createdAt(result.createdAt())
        .createdBy(result.createdBy())
        .updatedAt(result.updatedAt())
        .updatedBy(result.updatedBy())
        .build();
  }

  static AttachmentWithIdResponse toResponse(final SmsPayloadAttachment result) {
    return AttachmentWithIdResponse.builder()
        .attachmentId(result.attachmentId())
        .filename(result.filename())
        .size(result.size())
        .build();
  }

  static TemplateResponse toResponse(
      final SmsTemplateEntryResult entry,
      final SmsTemplatePayloadResult payload,
      final List<? extends SmsPayloadAttachmentResult> attachments) {
    return TemplateResponse.builder()
        .templateId(entry.entryId().toString())
        .name(entry.name())
        .description(entry.description())
        .type(payload.type().toString())
        .title(payload.title())
        .body(payload.body())
        .attachments(Stream.ofNullable(attachments)
            .flatMap(List::stream)
            .map(CommunicationUtils::toResponse)
            .toList())
        .deliveryType(Optional.ofNullable(payload.deliveryType())
            .map(SmsDeliveryType::name)
            .orElse(SmsDeliveryType.GENERAL.name()))
        .optOutSetting(Optional.ofNullable(payload.optOutSetting())
            .map(CommunicationUtils::toResponse)
            .orElse(null))
        .createdAt(entry.createdAt())
        .createdBy(entry.createdBy())
        .updatedAt(payload.createdAt())
        .updatedBy(payload.createdBy())
        .build();
  }

  static TemplateResponse toResponse(
      final SmsTemplateEntryResult entry,
      final SmsTemplatePayloadResult payload) {
    return TemplateResponse.builder()
        .templateId(entry.entryId().toString())
        .name(entry.name())
        .description(entry.description())
        .type(payload.type().toString())
        .title(payload.title())
        .body(payload.body())
        .deliveryType(Optional.ofNullable(payload.deliveryType())
            .map(SmsDeliveryType::name)
            .orElse(SmsDeliveryType.GENERAL.name()))
        .optOutSetting(Optional.ofNullable(payload.optOutSetting())
            .map(CommunicationUtils::toResponse)
            .orElse(null))
        .createdAt(entry.createdAt())
        .createdBy(entry.createdBy())
        .updatedAt(payload.createdAt())
        .updatedBy(payload.createdBy())
        .build();
  }

  /* TODO: Payload를 여러개 받을 수 있도록 추후 변경 */
  static TemplateResponse toResponse(final SmsTemplateWithPayloadsResult entry) {
    var payload = entry.payloads().values().iterator().hasNext() ?
        entry.payloads().values().iterator().next() :
        null;
    return TemplateResponse.builder()
        .templateId(entry.entryId().toString())
        .name(entry.name())
        .title(payload == null ? null : payload.title())
        .body(payload == null ? null : payload.body())
        .type(payload == null ? null : payload.type().toString())
        .description(entry.description())
        .attachments(Stream.ofNullable(payload != null ? payload.attachments() : null)
            .flatMap(List::stream)
            .map(CommunicationUtils::toResponse)
            .toList())
        .deliveryType(Optional.ofNullable(payload)
            .map(SmsTemplatePayloadResult::deliveryType)
            .map(SmsDeliveryType::name)
            .orElse(SmsDeliveryType.GENERAL.name()))
        .optOutSetting(Optional.ofNullable(payload)
            .map(SmsTemplatePayloadResult::optOutSetting)
            .map(CommunicationUtils::toResponse)
            .orElse(null))
        .createdAt(entry.createdAt())
        .updatedBy(entry.updatedBy())
        .createdBy(entry.createdBy())
        .updatedAt(entry.updatedAt())
        .build();
  }

  static TemplateResponse toResponse(final SmsTemplateWithPayloadResult template) {
    return TemplateResponse.builder()
        .templateId(template.entryId().toString())
        .name(template.name())
        .description(template.description())
        .title(template.title())
        .body(template.body())
        .type(template.type().toString())
        .deliveryType(Optional.ofNullable(template.deliveryType())
            .map(SmsDeliveryType::name)
            .orElse(SmsDeliveryType.GENERAL.name()))
        .optOutSetting(Optional.ofNullable(template.optOutSetting())
            .map(CommunicationUtils::toResponse)
            .orElse(null))
        .createdAt(template.createdAt())
        .createdBy(template.createdBy())
        .updatedAt(template.updatedAt())
        .updatedBy(template.updatedBy())
        .build();
  }

  static SendSingleResponse toResponse(
      final SmsRecordEntryResult recordEntry,
      final SmsRecordResult record) {
    return SendSingleResponse.builder()
        .recordId(recordEntry.entryId().toString())
        .type(record.type().toString())
        .title(record.title())
        .body(record.body())
        .status(record.status().toString())
        .publishedAt(recordEntry.publishedAt())
        .requestedAt(record.requestedAt())
        .submittedAt(record.submittedAt())
        .deliveredAt(record.deliveredAt())
        .failedAt(record.failedAt())
        .failedReason(record.failedReason())
        .build();
  }

  static RecordEntryResponse toResponse(final SmsRecordEntryResult recordEntry) {
    return RecordEntryResponse.builder()
        .recordId(recordEntry.entryId().toString())
        .productId(recordEntry.productId().toString())
        .applicationId(recordEntry.applicationId().toString())
        .sendType(recordEntry.sendType() == null ? null : recordEntry.sendType().name())
        .templateId(safeToString(recordEntry.templateId()))
        .templateName(recordEntry.templateName())
        .type(recordEntry.type())
        .senderNumber(recordEntry.senderNumber())
        .optOutNumber(recordEntry.optOutNumber())
        .optOutType(safeToString(recordEntry.optOutType()))
        .messageSizeLimitPolicy(safeToString(recordEntry.messageSizeLimitPolicy()))
        .resendStatus(recordEntry.resendStatus())
        .resentByRecordId(safeToString(recordEntry.resentByRecordId()))
        .scheduledAt(recordEntry.scheduledAt())
        .publishedAt(recordEntry.publishedAt())
        .requestClosedAt(recordEntry.requestClosedAt())
        .submitClosedAt(recordEntry.submitClosedAt())
        .canceledAt(recordEntry.canceledAt())
        .build();
  }

  static RecordResponse toResponse(final SmsRecordResult record) {
    return RecordResponse.builder()
        .recordId(record.entryId().toString())
        .recordNumber(record.recordId())
        .senderNumber(record.senderNumber())
        .recipientNumber(record.recipientNumber())
        .optOutNumber(record.optOutNumber())
        .deliveryType(record.deliveryType() != null ? record.deliveryType().name() : null)
        .type(record.type().toString())
        .title(record.title())
        .body(record.body())
        .status(record.status().toString())
        .requestedAt(record.requestedAt())
        .submittedAt(record.submittedAt())
        .deliveredAt(record.deliveredAt())
        .failedAt(record.failedAt())
        .failedReason(record.failedReason())
        .resultCode(record.resultCode())
        .build();
  }

  static RecordEntryPageResponse toRecordEntriesResponse(
      final Slice<? extends SmsRecordEntryResult> recordEntries) {
    return RecordEntryPageResponse.builder()
        .entries(recordEntries.map(CommunicationUtils::toResponse).toList())
        .page(recordEntries.getNumber())
        .size(recordEntries.getSize())
        .hasNext(recordEntries.hasNext())
        .hasPrevious(recordEntries.hasPrevious())
        .build();
  }

  static RecordPageResponse toRecordsResponse(final Slice<? extends SmsRecordResult> records) {
    return RecordPageResponse.builder()
        .records(records.map(CommunicationUtils::toResponse).toList())
        .page(records.getNumber())
        .size(records.getSize())
        .hasNext(records.hasNext())
        .hasPrevious(records.hasPrevious())
        .build();
  }

  static WebhookEndpointResponse toResponse(final SmsWebhookEndpointResult endpoint) {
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

  public static RecordSingleResponse toSingleResponse(SmsRecordResult record) {
    return RecordSingleResponse.builder()
        .recordId(record.entryId().toString())
        .recordNumber(record.recordId())
        .type(record.type().toString())
        .deliveryType(record.deliveryType() == null ? null : record.deliveryType().name())
        .recipientNumber(record.recipientNumber())
        .senderNumber(record.senderNumber())
        .optOutNumber(record.optOutNumber())
        .billingKey(record.billingKey())
        .templateId(record.templateId() == null ? null : record.templateId().toString())
        .templateName(record.templateName())
        .submittedAt(record.submittedAt())
        .requestedAt(record.requestedAt())
        .deliveredAt(record.deliveredAt())
        .createdAt(record.createdAt())
        .createdBy(record.createdBy())
        .status(record.status().toString())
        .failedReason(record.failedReason())
        .resultCode(record.resultCode())
        .build();

  }

  static AdvertisementOptOutSettingResponse toResponse(final SmsAdvertisementOptOutSettingResult setting) {
    return AdvertisementOptOutSettingResponse.builder()
        .optOutSettingId(setting.advertisementOptOutSettingId())
        .number(setting.number())
        .type(setting.type())
        .createdAt(setting.createdAt())
        .createdBy(setting.createdBy())
        .updatedAt(setting.updatedAt())
        .updatedBy(setting.updatedBy())
        .build();
  }

  static AdvertisementSettingResponse toResponse(final SmsAdvertisementSettingResult setting) {
    return AdvertisementSettingResponse.builder()
        .settingId(setting.advertisementSettingId())
        .sendAdvertisement(setting.sendAdvertisement())
        .sendAfterNight(setting.sendAfterNight())
        .optOutSettings(Streams.of(setting.optOutSettings())
            .map(CommunicationUtils::toResponse)
            .toList())
        .createdAt(setting.createdAt())
        .createdBy(setting.createdBy())
        .updatedAt(setting.updatedAt())
        .updatedBy(setting.updatedBy())
        .build();
  }

  static OptOutedNumberResponse toResponse(
      final Long optOutSettingId,
      final SmsOptOutedNumberResult result) {
    return OptOutedNumberResponse.builder()
        .optOutSettingId(optOutSettingId)
        .number(result.number())
        .createdAt(result.createdAt())
        .build();
  }
}
