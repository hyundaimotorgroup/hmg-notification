package com.hmg.notification.backends.push;

import static org.springframework.data.util.StreamUtils.zip;

import com.hmg.notification.backends.push.model.dto.send.PushRecordTicketDto;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.admin.model.applications.push.PushApplication;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.PushException;
import com.hmg.notification.base.common.dto.push.enumerate.PushMessageMode;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import com.hmg.notification.base.common.dto.push.enumerate.PushTicketProgress;
import com.hmg.notification.base.common.dto.push.enumerate.SendMode;
import com.hmg.notification.base.common.dto.push.model.record.ticket.PushRecordTicket;
import com.hmg.notification.base.common.dto.push.model.template.PushPayloadTransformer;
import com.hmg.notification.base.common.dto.push.model.template.PushPayloadWithCommon;
import com.hmg.notification.base.domain.push.device.PushDeviceService;
import com.hmg.notification.base.domain.push.device.model.dto.SafeSearchByAliasDto;
import com.hmg.notification.base.domain.push.device.model.dto.SafeSearchByDeviceIdDto;
import com.hmg.notification.base.domain.push.record.PushRecordV2Service;
import com.hmg.notification.base.domain.push.template.PushTemplateService;
import com.hmg.notification.base.domain.push.template.model.dto.SafeSearchTemplatePayloadDto;
import jakarta.validation.constraints.NotNull;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.stream.Streams;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

// TODO: Payload must be copied into Redis cache at the first step.
//                       And also all templates must be loaded from Redis cache.
@Slf4j
@Service
public class PushV2Service {

  private final PushRecordV2Service recordService;
  private final PushTemplateService templateService;
  private final PushDeviceService deviceService;
  private final AwsPushClient awsPushClient;

  PushV2Service(
      @NonNull final PushRecordV2Service recordService,
      @NonNull final PushTemplateService templateService,
      @NonNull final PushDeviceService deviceService,
      @NonNull final AwsPushClient awsPushClient) {
    this.recordService = recordService;
    this.templateService = templateService;
    this.deviceService = deviceService;
    this.awsPushClient = awsPushClient;
  }

  public static String personalize(final String template, final Map<String, String> parameters) {
    var personalizedTemplate = template;
    if (MapUtils.isEmpty(parameters)) {
      return template;
    }
    for (var entry : parameters.entrySet()) {
      String value = Matcher.quoteReplacement(entry.getValue());
      personalizedTemplate = personalizedTemplate.replaceAll(
          "\\{\\{" + entry.getKey() + "}}",
          value);
    }

    return personalizedTemplate;
  }

  public static String makePayload(
      @NotNull final PushPayloadTransformer payload,
      final Map<String, String> parameters,
      final Boolean useGcmSystemFieldsForCommon) {
    final var json = new JSONObject();
    json.put("apns", personalize(payload.toApns().toString(), parameters));
    json.put("apns_sandbox", personalize(payload.toApns().toString(), parameters));
    json.put("gcm", personalize(payload.toGcm(useGcmSystemFieldsForCommon).toString(), parameters));
    json.put("default", personalize(payload.toDefault(), parameters));

    return json.toString();
  }

  public PushRecordTicket createNewTicket(
      @NotNull final UUID productId,
      @NotNull final UUID applicationId,
      final String alias,
      final UUID deviceId,
      @NotNull final SendType sendType,
      @NotNull final PushMessageMode messageMode,
      @NotNull final SendMode mode,
      @NotNull final Set<String> sectors) {
    try {
      final var recordEntry = recordService.createEntry(productId, applicationId, sendType);

      return PushRecordTicketDto.builder()
          .productId(recordEntry.productId())
          .applicationId(recordEntry.applicationId())
          .entryId(recordEntry.entryId())
          .alias(alias)
          .deviceId(deviceId)
          .method(messageMode)
          .mode(mode)
          .sectors(sectors)
          .requestedAt(ZonedDateTime.now())
          .status(PushRecordStatusType.REQUEST_ACCEPTED)
          .progress(PushTicketProgress.NEW)
          .build();
    } catch (PushException e) {
      return PushRecordTicketDto.builder()
          .productId(productId)
          .applicationId(applicationId)
          .alias(alias)
          .deviceId(deviceId)
          .method(messageMode)
          .mode(mode)
          .sectors(sectors)
          .requestedAt(ZonedDateTime.now())
          .status(PushRecordStatusType.REQUEST_ACCEPTED)
          .build()
          .failed(e.getMessage());
    }
  }

  public PushRecordTicket initializeTicket(
      @NotNull final PushRecordTicket ticket,
      @NotNull final Boolean useGcmSystemFieldsForCommon,
      @NotNull final UUID deviceId,
      final PushPayloadWithCommon payload,
      final Map<String, String> parameters) {
    final var nextTicket = ticket.toBuilder()
        .deviceId(deviceId)
        .parameters(parameters)
        .payload(makePayload(payload, parameters, useGcmSystemFieldsForCommon))
        .build();
    if (ticket.progress() == PushTicketProgress.FAILED) {
      return nextTicket;
    }

    try {
      final var insertedRecord = recordService.insertRecord(nextTicket);

      return nextTicket.toBuilder()
          .recordId(insertedRecord.recordId().longValue())
          .recordCreatedAt(insertedRecord.createdAt())
          .recordCreatedBy(insertedRecord.createdBy())
          .recordUpdatedAt(insertedRecord.updatedAt())
          .recordUpdatedBy(insertedRecord.updatedBy())
          .progress(PushTicketProgress.INITIALIZED)
          .build();
    } catch (PushException e) {
      return nextTicket.failed(e.getMessage());
    }
  }

  public PushRecordTicket initializeTicket(
      @NotNull final PushRecordTicket ticket,
      @NotNull final UUID deviceId,
      @NotNull final UUID templateId,
      Map<String, String> parameters) {
    final var nextTicket = ticket.toBuilder()
        .parameters(parameters)
        .deviceId(deviceId)
        .templateId(templateId)
        .build();
    if (ticket.progress() == PushTicketProgress.FAILED) {
      return nextTicket;
    }

    try {
      final var insertedRecord = recordService.insertRecord(nextTicket);

      return nextTicket.toBuilder()
          .recordId(insertedRecord.recordId().longValue())
          .recordCreatedAt(insertedRecord.createdAt())
          .recordCreatedBy(insertedRecord.createdBy())
          .recordUpdatedAt(insertedRecord.updatedAt())
          .recordUpdatedBy(insertedRecord.updatedBy())
          .progress(PushTicketProgress.INITIALIZED)
          .build();
    } catch (PushException e) {
      return nextTicket.failed(e.getMessage());
    }
  }

  public PushRecordTicket initializeTicket(
      @NotNull final PushRecordTicket ticket,
      @NotNull final Boolean useGcmSystemFieldsForCommon,
      @NotNull final String alias,
      final PushPayloadWithCommon payload,
      final Map<String, String> parameters) {
    final var nextTicket = ticket.toBuilder()
        .alias(alias)
        .payload(makePayload(payload, parameters, useGcmSystemFieldsForCommon))
        .build();
    if (ticket.progress() == PushTicketProgress.FAILED) {
      return nextTicket;
    }

    try {
      final var insertedRecord = recordService.insertRecord(nextTicket);

      return nextTicket.toBuilder()
          .recordId(insertedRecord.recordId().longValue())
          .recordCreatedAt(insertedRecord.createdAt())
          .recordCreatedBy(insertedRecord.createdBy())
          .recordUpdatedAt(insertedRecord.updatedAt())
          .recordUpdatedBy(insertedRecord.updatedBy())
          .progress(PushTicketProgress.INITIALIZED)
          .build();
    } catch (PushException e) {
      return nextTicket.failed(e.getMessage());
    }
  }

  public PushRecordTicket initializeTicket(
      @NotNull final PushRecordTicket ticket,
      @NotNull final String alias,
      final UUID templateId,
      Map<String, String> parameters) {
    final var nextTicket = ticket.toBuilder()
        .alias(alias)
        .templateId(templateId)
        .parameters(parameters)
        .build();
    if (ticket.progress() == PushTicketProgress.FAILED) {
      return nextTicket;
    }

    try {
      final var insertedRecord = recordService.insertRecord(nextTicket);

      return nextTicket.toBuilder()
          .recordId(insertedRecord.recordId().longValue())
          .recordCreatedAt(insertedRecord.createdAt())
          .recordCreatedBy(insertedRecord.createdBy())
          .recordUpdatedAt(insertedRecord.updatedAt())
          .recordUpdatedBy(insertedRecord.updatedBy())
          .progress(PushTicketProgress.INITIALIZED)
          .build();
    } catch (PushException e) {
      return nextTicket.failed(e.getMessage());
    }
  }

  public PushRecordTicket setDeviceUsingDeviceId(@NotNull final PushRecordTicket ticket) {
    if (ticket.progress() == PushTicketProgress.FAILED) {
      return ticket;
    }
    final var method = ticket.method();
    final var deviceId = ticket.deviceId();
    if (method != PushMessageMode.DEVICE_BY_TEMPLATE &&
        method != PushMessageMode.DEVICE_WITHOUT_TEMPLATE && deviceId == null) {
      return ticket.failed(
          "Invalid method invocation; Failed to get device from deviceId; " + deviceId +
              ", method: " + method);
    }

    final var safeSearch = SafeSearchByDeviceIdDto.builder()
        .applicationId(ticket.applicationId())
        .deviceId(deviceId)
        .build();
    final var device = deviceService.getDevice(safeSearch);
    if (device == null) {
      return ticket.failed(
          "Push device not found; deviceId: " + ticket.deviceId() + ", alias: " + ticket.alias());
    }

    return ticket.toBuilder()
        .deviceId(device.deviceId())
        .locale(device.locale())
        .os(device.os())
        .osVersion(device.osVersion())
        .appVersion(device.appVersion())
        .token(device.token())
        .awsEndpointArn(device.awsEndpointArn())
        .platform(device.platform())
        .model(device.model())
        .deviceUuid(device.deviceUuid())
        .progress(PushTicketProgress.DEVICE_SEARCHED)
        .build();
  }

  public List<PushRecordTicket> setDeviceUsingAlias(@NotNull final PushRecordTicket ticket) {
    if (ticket.progress() == PushTicketProgress.FAILED) {
      return List.of(ticket);
    }
    final var method = ticket.method();
    final var alias = ticket.alias();
    if (method != PushMessageMode.ALIAS_BY_TEMPLATE &&
        method != PushMessageMode.ALIAS_WITHOUT_TEMPLATE && alias == null) {
      return List.of(ticket.failed(
          "Invalid method invocation; Failed to get devices from alias; " + alias + ", method: " +
              method));
    }

    final var safeSearch = SafeSearchByAliasDto.builder()
        .applicationId(ticket.applicationId())
        .alias(alias)
        .build();
    final var devices = deviceService.getDeviceOfAlias(safeSearch);
    if (CollectionUtils.isEmpty(devices)) {
      return List.of(ticket.failed(
          "Push device not found; deviceId: " + ticket.deviceId() + ", alias: " + ticket.alias()));
    }

    return Streams.of(devices)
        .map(device -> ticket.toBuilder()
            .deviceId(device.deviceId())
            .locale(device.locale())
            .os(device.os())
            .osVersion(device.osVersion())
            .appVersion(device.appVersion())
            .token(device.token())
            .awsEndpointArn(device.awsEndpointArn())
            .platform(device.platform())
            .model(device.model())
            .deviceUuid(device.deviceUuid())
            .progress(PushTicketProgress.DEVICE_SEARCHED)
            .build())
        .toList();
  }

  public PushRecordTicket setTemplate(@NotNull final PushRecordTicket ticket) {
    if (ticket.progress() == PushTicketProgress.FAILED) {
      return ticket;
    }
    if (ticket.templateId() == null && ticket.payload() == null) {
      return ticket.failed("Push templateId is not defined");
    } else if (StringUtils.isNotBlank(ticket.payload())) {
      return ticket.toBuilder().progress(PushTicketProgress.TEMPLATE_SEARCHED).build();
    }

    final var safeSearch = SafeSearchTemplatePayloadDto.builder()
        .productId(ticket.productId())
        .applicationId(ticket.applicationId())
        .entryId(ticket.entryId())
        .build();
    final var template = templateService.get(safeSearch);

    if (!PredefinedSector.isApproved(template.sectors(), ticket.sectors())) {
      return ticket.failed(
          "Failed to load push template; " + ticket.applicationId() + ", " + ticket.templateId());
    }

    var payload = template.localizedPayloads().get(ticket.locale());
    if (Objects.isNull(payload)) {
      payload = template.localizedPayloads().get(template.defaultLocale());
    }

    return ticket.toBuilder()
        .templateId(template.entryId())
        .payloadId(payload.payloadId())
        .templateName(template.name())
        .payload(makePayload(payload, ticket.parameters(), true))
        .progress(PushTicketProgress.TEMPLATE_SEARCHED)
        .build();
  }

  public PushRecordTicket send(@NotNull final PushApplication application, @NotNull final PushRecordTicket ticket) {
    if (ticket.progress() == PushTicketProgress.FAILED) {
      return ticket;
    }
    try {
      final var awsPublishResult = awsPushClient.publish(
          ticket.payload(),
          ticket.awsEndpointArn(),
          ticket.mode());

      return ticket.toBuilder()
          .awsMessageId(awsPublishResult.msgId())
          .payload(awsPublishResult.payload())
          .progress(PushTicketProgress.SENT)
          .build()
          .submitted();
    } catch (AwsException e) {
      log.debug("[Push failed] Failed while publishing push message; {}", ticket, e);
      return ticket.failed(e.getCause().getMessage());
    }
  }

  public PushRecordTicket finish(@NotNull final PushRecordTicket ticket) {
    try {
      final var record = recordService.updateRecord(ticket);

      return ticket;
    } catch (PushException e) {
      // NOTE: Might need DLQ...?
      return ticket.failed(e.getCause().getMessage()).toBuilder()
          .progress(PushTicketProgress.FINISHED)
          .build();
    }
  }

  public List<PushRecordTicket> finish(@NotNull final List<PushRecordTicket> tickets) {
    try {
      final var records = recordService.updateRecord(tickets);

      return zip(
          Streams.of(tickets),
          Streams.of(records),
          (ticket, record) -> ticket.toBuilder()
              .progress(PushTicketProgress.FINISHED)
              .failedReason(record.failedReason())
              .failedAt(record.failedAt())
              .build()).toList();
    } catch (PushException e) {
      return Streams.of(tickets)
          .map(ticket -> ticket.failed(e.getMessage()))
          .toList();
    }
  }
}
