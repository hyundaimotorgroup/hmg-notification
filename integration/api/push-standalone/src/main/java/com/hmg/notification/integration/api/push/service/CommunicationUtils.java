package com.hmg.notification.integration.api.push.service;

import static com.hmg.notification.base.common.utils.LambdaUtils.function;
import static com.hmg.notification.base.common.utils.LambdaUtils.tuples;
import static com.hmg.notification.base.common.utils.SafeNullUtils.safeToString;

import com.hmg.notification.base.common.dto.admin.model.applications.push.PushApplicationResult;
import com.hmg.notification.base.common.dto.push.model.device.PushDeviceResult;
import com.hmg.notification.base.common.dto.push.model.device.PushDeviceWithAliasesResult;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordEntry;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordHistory;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordHistoryUpdateResult;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordResult;
import com.hmg.notification.base.common.dto.push.model.template.PushTemplateEntryResult;
import com.hmg.notification.base.common.dto.push.model.template.PushTemplatePayload;
import com.hmg.notification.base.common.dto.push.model.template.PushTemplatePayloadResult;
import com.hmg.notification.base.common.dto.push.model.template.PushTemplateWithPayloadsResult;
import com.hmg.notification.base.common.utils.LambdaUtils;
import com.hmg.notification.integration.api.push.model.communication.device.DeviceResponse;
import com.hmg.notification.integration.api.push.model.communication.publish.RecordsResponse;
import com.hmg.notification.integration.api.push.model.communication.record.HistoryResponse;
import com.hmg.notification.integration.api.push.model.communication.record.RecordEntryResponse;
import com.hmg.notification.integration.api.push.model.communication.record.RecordHistoryUpdateResponse;
import com.hmg.notification.integration.api.push.model.communication.record.RecordResponse;
import com.hmg.notification.integration.api.push.model.communication.record.RecordSingleResponse;
import com.hmg.notification.integration.api.push.model.communication.record.RecordSingleSliceResponse;
import com.hmg.notification.integration.api.push.model.communication.sender.SenderResponse;
import com.hmg.notification.integration.api.push.model.communication.template.TemplateEntryResponse;
import com.hmg.notification.integration.api.push.model.communication.template.TemplatePayloadCommunicate;
import com.hmg.notification.integration.api.push.model.communication.template.TemplatePayloadResponse;
import com.hmg.notification.integration.api.push.model.communication.template.TemplateWithPayloadResponse;
import com.hmg.notification.integration.api.push.model.dto.TemplatePushTemplatePayloadDto;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.data.domain.Slice;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;

@Validated
class CommunicationUtils {

  static TemplateWithPayloadResponse toResponse(
      final PushTemplateEntryResult entry,
      final Map<String, PushTemplatePayloadResult> localizedPayloads) {
    return TemplateWithPayloadResponse.builder()
        .name(entry.name())
        .description(entry.description())
        .defaultLocale(entry.defaultLocale())
        .localizedPayloads(
            localizedPayloads.entrySet().stream()
                .map(LambdaUtils::tuples)
                .map(function((locale, payload) -> tuples(locale, toResponse(payload))))
                .collect(LambdaUtils.toMap()))
        .tags(entry.tags())
        .createdAt(entry.createdAt())
        .createdBy(entry.createdBy())
        .updatedAt(entry.updatedAt())
        .updatedBy(entry.updatedBy())
        .build();
  }

  static TemplatePayloadResponse toResponse(final PushTemplatePayloadResult result) {
    return TemplatePayloadResponse.builder()
        .apnsPayload(result.apnsPayload())
        .gcmPayload(result.gcmPayload())
        .defaultPayload(result.defaultPayload())
        .createdAt(result.createdAt())
        .createdBy(result.createdBy())
        .build();
  }

  static TemplateEntryResponse toResponse(final PushTemplateEntryResult result) {
    return TemplateEntryResponse.builder()
        .applicationId(result.applicationId().toString())
        .templateId(result.entryId().toString())
        .name(result.name())
        .description(result.description())
        .defaultLocale(result.defaultLocale())
        .isBasicMode(result.isBasicMode())
        .tags(result.tags())
        .createdAt(result.createdAt())
        .createdBy(result.createdBy())
        .updatedAt(result.updatedAt())
        .updatedBy(result.updatedBy())
        .build();
  }

  static TemplateWithPayloadResponse toResponse(final PushTemplateWithPayloadsResult result) {
    final var localizedPayloads = Objects.isNull(result.localizedPayloads()) ?
        null :
        result.localizedPayloads().entrySet().stream()
            .map(LambdaUtils::tuples)
            .collect(LambdaUtils.toMap(CommunicationUtils::toResponse));
    return TemplateWithPayloadResponse.builder()
        .templateId(result.entryId().toString())
        .name(result.name())
        .description(result.description())
        .defaultLocale(result.defaultLocale())
        .isBasicMode(result.isBasicMode())
        .localizedPayloads(localizedPayloads)
        .tags(result.tags())
        .createdAt(result.createdAt())
        .createdBy(result.createdBy())
        .updatedAt(result.updatedAt())
        .updatedBy(result.updatedBy())
        .build();
  }

  static TemplateEntryResponse toTemplateResponse(final PushTemplateWithPayloadsResult result) {
    return TemplateEntryResponse.builder()
        .applicationId(result.applicationId().toString())
        .templateId(result.entryId().toString())
        .name(result.name())
        .description(result.description())
        .defaultLocale(result.defaultLocale())
        .isBasicMode(result.isBasicMode())
        .tags(result.tags())
        .locales(result.localizedPayloads().keySet())
        .createdAt(result.createdAt())
        .createdBy(result.createdBy())
        .updatedAt(result.updatedAt())
        .updatedBy(result.updatedBy())
        .build();
  }

  static DeviceResponse toResponse(final PushDeviceResult device, final Set<String> aliases) {
    return DeviceResponse.builder()
        .deviceId(device.deviceId().toString())
        .token(device.token())
        .platform(device.platform().toString())
        .deviceUuid(device.deviceUuid())
        .platform(device.platform().name())
        .pushCredential(device.pushCredential() == null ? null : device.pushCredential().name())
        .aliases(aliases)
        .os(device.os())
        .osVersion(device.osVersion())
        .appVersion(device.appVersion())
        .createdAt(device.createdAt())
        .createdBy(device.createdBy())
        .updatedAt(device.updatedAt())
        .updatedBy(device.updatedBy())
        .build();
  }

  static DeviceResponse toResponse(final PushDeviceWithAliasesResult device) {
    return DeviceResponse.builder()
        .deviceId(device.deviceId().toString())
        .deviceId(device.deviceId().toString())
        .token(device.token())
        .platform(device.platform().toString())
        .locale(device.locale())
        .deviceUuid(device.deviceUuid())
        .platform(device.platform().name())
        .aliases(
            CollectionUtils.isEmpty(device.aliases()) ?
                Set.of() :
                new HashSet<>(device.aliases())
        )
        .os(device.os())
        .osVersion(device.osVersion())
        .appVersion(device.appVersion())
        .createdAt(device.createdAt())
        .createdBy(device.createdBy())
        .updatedAt(device.updatedAt())
        .updatedBy(device.updatedBy())
        .build();
  }


  static RecordEntryResponse toResponse(final PushRecordEntry result) {
    return RecordEntryResponse.builder()
        .entryId(result.entryId())
        .productId(result.productId())
        .applicationId(result.applicationId())
        .sendType(result.sendType().name())
        .templateId(result.templateId())
        .templateName(result.templateName())
        .resendStatus(result.resendStatus())
        .resentByRecordId(result.resentByRecordId())
        .publishedAt(result.publishedAt())
        .submitClosedAt(result.submitClosedAt())
        .requestClosedAt(result.requestClosedAt())
        .scheduledAt(result.scheduledAt())
        .canceledAt(result.canceledAt())
        .build();
  }

  static RecordResponse toResponse(final PushRecordResult result) {
    Long bulkRecordNumber = null;
    if (result.collectorId() != null && result.recordSequence() != null) {
      bulkRecordNumber = Long.parseLong(result.collectorId().toString() + result.recordSequence().toString());
    }
    return RecordResponse.builder()
        .recordNumber(Long.valueOf(result.recordId()))
        .recordId(result.entryId())
        .applicationId(result.applicationId())
        .bulkRecordNumber(bulkRecordNumber)
        .templateId(result.templateId())
        .templateName(result.templateName())
        .deviceId(result.deviceId())
        .alias(result.alias())
        .status(result.status())
        .requestedAt(result.requestedAt())
        .submittedAt(result.submittedAt())
        .failedAt(result.failedAt())
        .failedReason(result.failedReason())
        .build();
  }

  static TemplatePayloadCommunicate toResponse(final PushTemplatePayload payload) {
    return TemplatePayloadCommunicate.builder()
        .apnsPayload(payload.apnsPayload())
        .gcmPayload(payload.gcmPayload())
        .defaultPayload(payload.defaultPayload())
        .build();
  }

  static RecordsResponse toResponse(final List<PushRecordResult> results) {
    return RecordsResponse.builder()
        .records(results.stream().map(CommunicationUtils::toResponse).toList())
        .build();
  }

  static List<HistoryResponse> toHistoryResponse(
      final List<? extends PushRecordHistory> results) {
    return Stream.ofNullable(results)
        .flatMap(List::stream)
        .map(CommunicationUtils::toResponse)
        .toList();
  }

  static HistoryResponse toResponse(final PushRecordHistory result) {
    return HistoryResponse.builder()
        .recordId(result.entryId())
        .locale(result.locale())
        .deviceId(result.deviceId())
        .platform(result.platform())
        .payload(result.payload())
        .status(result.status())
        .deliveredAt(result.deliveredAt())
        .build();
  }

  static RecordHistoryUpdateResponse toResponse(final PushRecordHistoryUpdateResult result) {
    return RecordHistoryUpdateResponse.builder()
        .recordId(result.recordEntryId())
        .updated(result.updated())
        .build();
  }

  static PushTemplatePayload toDto(final String locale, final TemplatePayloadCommunicate payload) {
    return toDto(null, null, null, locale, payload);
  }

  static PushTemplatePayload toDto(
      final UUID productId,
      final UUID applicationId,
      final UUID entryId,
      final String locale,
      final TemplatePayloadCommunicate payload) {
    return TemplatePushTemplatePayloadDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .entryId(entryId)
        .apnsPayload(payload.apnsPayload())
        .gcmPayload(payload.gcmPayload())
        .defaultPayload(payload.defaultPayload())
        .locale(locale)
        .build();
  }

  public static SenderResponse toResponse(
      final PushApplicationResult application) {
    return SenderResponse.builder()
        .applicationId(application.applicationId().toString())
        .name(application.name())
        .apnsArn(application.apnsAwsPlatformApplicationArn())
        .gcmArn(application.gcmAwsPlatformApplicationArn())
        .sectors(application.sectors())
        .createdAt(application.createdAt())
        .createdBy(application.createdBy())
        .updatedAt(application.updatedAt())
        .updateBy(application.updatedBy())
        .build();
  }

  static RecordSingleSliceResponse toResponse(
      final Slice<? extends PushRecordResult> records,
      final List<? extends PushApplicationResult> applications) {
    final var applicationMap = applications.stream()
        .collect(Collectors.toMap(PushApplicationResult::applicationId, Function.identity()));

    final var result = records
        .map(item -> toResponse(item, applicationMap.get(item.applicationId())))
        .toList();

    return new RecordSingleSliceResponse(result, records.hasNext(), records.hasPrevious());
  }

  static RecordSingleResponse toResponse(
      final PushRecordResult record,
      final PushApplicationResult application
  ) {
    return RecordSingleResponse.builder()
        .recordNumber(record.recordId())
        .recordId(safeToString(record.entryId()))
        .applicationId(record.applicationId().toString())
        .applicationName(application == null ? null : application.name())
        .templateId(safeToString(record.templateId()))
        .templateName(record.templateName())
        .deviceId(safeToString(record.deviceId()))
        .alias(record.alias())
        .status(safeToString(record.status()))
        .submittedAt(record.submittedAt())
        .requestedAt(record.requestedAt())
        .deliveredAt(record.deliveredAt())
        .createdAt(record.createdAt())
        .failedAt(record.failedAt())
        .createdBy(record.createdBy())
        .failedReason(record.failedReason())
        .build();
  }
}
