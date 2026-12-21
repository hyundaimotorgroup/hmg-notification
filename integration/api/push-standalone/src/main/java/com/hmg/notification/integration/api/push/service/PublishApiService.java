package com.hmg.notification.integration.api.push.service;

import static com.hmg.notification.integration.api.push.service.CommunicationUtils.toResponse;

import com.hmg.notification.backends.admin.AdminService;
import com.hmg.notification.backends.push.PushService;
import com.hmg.notification.backends.push.PushV2Service;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.push.enumerate.PushMessageMode;
import com.hmg.notification.base.common.dto.push.enumerate.SendMode;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordResult;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.PushException;
import com.hmg.notification.integration.api.push.model.communication.publish.PushPayloadRequest;
import com.hmg.notification.integration.api.push.model.communication.publish.RecordsResponse;
import com.hmg.notification.integration.api.push.model.communication.record.RecordResponse;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class PublishApiService {

  private final AdminService adminService;
  private final PushService pushService;
  private final PushV2Service pushV2Service;
  private final Long collectorId;

  public PublishApiService(
      @NonNull final AdminService adminService,
      @NonNull final PushService pushService,
      @NonNull final PushV2Service pushV2Service,
      @Qualifier("collectorId") final Long collectorId) {
    this.adminService = adminService;
    this.pushService = pushService;
    this.pushV2Service = pushV2Service;
    this.collectorId = collectorId;
  }

  public RecordResponse publishByDevice(
      final UUID applicationId,
      final Set<String> sectors,
      final String deviceId,
      final Boolean useGcmSystemFieldsForCommon,
      final String mode,
      final PushPayloadRequest payload) {
    final var application = adminService.getPushApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw PushException.of(
          "Failed to load push application; " + application,
          ErrorType.PUSH_APPLICATION_LOAD_ERROR);
    }

    return Optional.ofNullable(pushV2Service.createNewTicket(
            application.productId(),
            application.applicationId(),
            null,
            UUID.fromString(deviceId),
            SendType.SINGLE,
            PushMessageMode.DEVICE_WITHOUT_TEMPLATE,
            EnumUtils.getEnumIgnoreCase(SendMode.class, mode),
            sectors))
        .map(ticket -> pushV2Service.initializeTicket(
            ticket,
            useGcmSystemFieldsForCommon,
            UUID.fromString(deviceId),
            payload.toDto(),
            null))
        .map(pushV2Service::setTemplate)
        .map(pushV2Service::setDeviceUsingDeviceId)
        .map(ticket -> pushV2Service.send(application, ticket))
        .map(pushV2Service::finish)
        .map(RecordResponse::of)
        .orElse(RecordResponse.EMPTY);
  }

  public RecordsResponse publishByAlias(
      final UUID applicationId,
      final Set<String> sectors,
      final String alias,
      final Boolean useGcmSystemFieldsForCommon,
      final String mode,
      final PushPayloadRequest payload) {
    final var application = adminService.getPushApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw PushException.of(
          "Failed to load push application; " + application,
          ErrorType.PUSH_APPLICATION_LOAD_ERROR);
    }

    final var records = Streams.of(pushV2Service.createNewTicket(
            application.productId(),
            application.applicationId(),
            alias,
            null,
            SendType.SINGLE,
            PushMessageMode.ALIAS_WITHOUT_TEMPLATE,
            EnumUtils.getEnumIgnoreCase(SendMode.class, mode),
            sectors))
        .map(pushV2Service::setDeviceUsingAlias)
        .flatMap(tickets -> IntStream.range(0, tickets.size())
            .mapToObj(index -> tickets.get(index)
                .toBuilder()
                .collectorId(collectorId)
                .recordSequence((long) index)
                .build()))
        .map(ticket -> pushV2Service.initializeTicket(
            ticket,
            useGcmSystemFieldsForCommon,
            alias,
            payload.toDto(),
            null
        ))
        .map(pushV2Service::setTemplate)
        .map(ticket -> pushV2Service.send(application, ticket))
        .map(pushV2Service::finish)
        .map(RecordResponse::of)
        .toList();

    return RecordsResponse.builder()
        .records(records)
        .build();
  }

  public RecordResponse publishByDevice(
      final UUID applicationId,
      final Set<String> sectors,
      final String to,
      final String mode,
      final String templateId,
      Map<String, String> parameters) {
    final var application = adminService.getPushApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw PushException.of(
          "Failed to load push application; " + application,
          ErrorType.PUSH_APPLICATION_LOAD_ERROR);
    }

    final var template = pushService.getTemplate(
        application.productId(),
        application.applicationId(),
        sectors,
        UUID.fromString(templateId));

    if (!template.localizedPayloads().containsKey(template.defaultLocale())) {
      throw PushException.of("Template default locale is set as not permitted locale; defaultLocale: " +
              template.defaultLocale(),
          ErrorType.PUSH_TEMPLATE_LOAD_ERROR);
    }

    final var recordEntry = pushService.createRecordEntry(
        application.productId(),
        application,
        SendType.SINGLE,
        template.entryId(),
        template.name());

    final var tags = template.tags();
    final var localizedPayloads = template.localizedPayloads();
    final var defaultPayload = localizedPayloads.get(template.defaultLocale());

    final var result = pushService.publish(
        application,
        recordEntry.entryId(),
        collectorId,
        0L,
        UUID.fromString(to),
        null,
        PushMessageMode.DEVICE_BY_TEMPLATE.name(),
        tags,
        EnumUtils.getEnumIgnoreCase(SendMode.class, mode),
        defaultPayload,
        template.name(),
        localizedPayloads,
        parameters);

    return toResponse(result);
  }

  public RecordsResponse publishByAlias(
      final UUID applicationId,
      final Set<String> sectors,
      final String to,
      final String mode,
      final String templateId,
      final Map<String, String> parameters) {
    final var application = adminService.getPushApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw PushException.of(
          "Failed to load push application; " + application,
          ErrorType.PUSH_APPLICATION_LOAD_ERROR);
    }

    final var template = pushService.getTemplate(
        application.productId(),
        application.applicationId(),
        sectors,
        UUID.fromString(templateId));

    if (!template.localizedPayloads().containsKey(template.defaultLocale())) {
      throw PushException.of("Template default locale is set as not permitted locale; defaultLocale: " +
              template.defaultLocale(),
          ErrorType.PUSH_TEMPLATE_LOAD_ERROR);
    }

    final var recordEntry = pushService.createRecordEntry(
        application.productId(),
        application,
        SendType.SINGLE,
        template.entryId(),
        template.name());

    final var tags = template.tags();
    final var localizedPayloads = template.localizedPayloads();
    final var defaultPayload = localizedPayloads.get(template.defaultLocale());
    var devices = pushService.getDevicesOfAlias(application.applicationId(), to);
    if (devices == null || devices.isEmpty()) {
      throw PushException.of(
          "Push devices not found; alias: " + to,
          ErrorType.PUSH_DEVICES_NOT_FOUND_ERROR);
    }
    final var results = new ArrayList<PushRecordResult>();
    for (int i = 0; i < devices.size(); i++) {
      var result = pushService.publish(
          application,
          recordEntry.entryId(),
          collectorId,
          (long) i,
          devices.get(i).deviceId(),
          to,
          PushMessageMode.ALIAS_BY_TEMPLATE.name(),
          tags,
          EnumUtils.getEnumIgnoreCase(SendMode.class, mode),
          defaultPayload,
          template.name(),
          localizedPayloads,
          parameters);
      results.add(result);
    }

    return toResponse(results);
  }
}
