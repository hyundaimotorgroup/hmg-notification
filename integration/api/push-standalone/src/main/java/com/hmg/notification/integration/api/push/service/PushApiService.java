package com.hmg.notification.integration.api.push.service;

import static com.hmg.notification.base.common.utils.LambdaUtils.function;
import static com.hmg.notification.base.common.utils.SafeNullUtils.safeFromUuid;
import static com.hmg.notification.integration.api.push.service.CommunicationUtils.toDto;
import static com.hmg.notification.integration.api.push.service.CommunicationUtils.toResponse;

import com.hmg.notification.backends.admin.AdminService;
import com.hmg.notification.backends.push.PushService;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.common.dto.push.enumerate.PushCredentialType;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordEntrySearchType;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordEntryStatusType;
import com.hmg.notification.base.common.dto.push.model.device.PushDeviceWithAliasesResult;
import com.hmg.notification.base.common.dto.push.model.record.PushRecord;
import com.hmg.notification.base.common.dto.push.model.template.PushTemplatePayload;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.PushException;
import com.hmg.notification.base.common.record.PushRecordEntrySearchOption;
import com.hmg.notification.base.common.record.RecordPushSearchOptions;
import com.hmg.notification.base.common.utils.DateUtils;
import com.hmg.notification.base.common.utils.LambdaUtils;
import com.hmg.notification.base.common.utils.TemplateUtils;
import com.hmg.notification.base.domain.push.record.model.PushRecordStats;
import com.hmg.notification.base.domain.push.template.dto.TemplateSearchOptions;
import com.hmg.notification.infra.datasource.redis.SimpleCacheRepository;
import com.hmg.notification.integration.api.push.model.communication.device.DevicePageResponse;
import com.hmg.notification.integration.api.push.model.communication.device.DeviceResponse;
import com.hmg.notification.integration.api.push.model.communication.device.GetDevicesRequest;
import com.hmg.notification.integration.api.push.model.communication.record.RecordEntryPageResponse;
import com.hmg.notification.integration.api.push.model.communication.record.RecordPageResponse;
import com.hmg.notification.integration.api.push.model.communication.record.RecordPushRequest;
import com.hmg.notification.integration.api.push.model.communication.record.RecordSingleSliceResponse;
import com.hmg.notification.integration.api.push.model.communication.record.RecordStatsResponse;
import com.hmg.notification.integration.api.push.model.communication.record.SampleExcelRequest;
import com.hmg.notification.integration.api.push.model.communication.sender.SenderResponse;
import com.hmg.notification.integration.api.push.model.communication.template.TemplateEntriesResponse;
import com.hmg.notification.integration.api.push.model.communication.template.TemplateEntryResponse;
import com.hmg.notification.integration.api.push.model.communication.template.TemplatePayloadCommunicate;
import com.hmg.notification.integration.api.push.model.communication.template.TemplatePayloadResponse;
import com.hmg.notification.integration.api.push.model.communication.template.TemplateSearchRequest;
import com.hmg.notification.integration.api.push.model.communication.template.TemplateWithPayloadResponse;
import com.hmg.notification.integration.api.push.model.dto.RegisterDeviceDto;
import com.hmg.notification.integration.api.push.model.dto.UpdateDeviceDto;
import io.micrometer.common.util.StringUtils;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class PushApiService {

  private static final List<String> QUERY_TARGET_LIST = List.of("deviceId", "alias", "templateId",
      "templateName", "recordId");

  private final AdminService adminService;
  private final PushService pushService;

  public PushApiService(
      @NonNull final AdminService adminService,
      @NonNull final PushService pushService,
      @NonNull final SimpleCacheRepository cacheRepository) {
    this.adminService = adminService;
    this.pushService = pushService;
  }

  public DeviceResponse registerPushToken(
      final UUID applicationId,
      final Set<String> sectors,
      final List<String> aliases,
      final String token,
      final String platform,
      final String pushCredential,
      final String locale,
      final String deviceUuid,
      final String os,
      final String osVersion,
      final String appVersion) {
    final var application = adminService.getPushApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw AdminException.of(
          "Failed to load email application; " + application,
          ErrorType.EMAIL_APPLICATION_LOAD_ERROR);
    }

    final var registerDevice = RegisterDeviceDto.builder()
        .token(token)
        .platform(EnumUtils.getEnumIgnoreCase(PlatformType.class, platform))
        .locale(locale)
        .deviceUuid(deviceUuid)
        .pushCredential(pushCredential == null ? null : EnumUtils.getEnumIgnoreCase(
            PushCredentialType.class, pushCredential))
        .os(os)
        .osVersion(osVersion)
        .appVersion(appVersion)
        .build();

    final var deviceResult = pushService.registerDevice(application, registerDevice);

    if (CollectionUtils.isNotEmpty(aliases)) {
      for (final var alias : aliases) {
        pushService.mapAlias(
            application.productId(),
            application.applicationId(),
            deviceResult.deviceId(),
            alias);
      }
    }

    final var updatedAliases = pushService.getDeviceAliases(
        application.applicationId(),
        deviceResult.deviceId());

    return toResponse(deviceResult, updatedAliases);
  }

  public DeviceResponse updateDevice(
      final UUID applicationId,
      final Set<String> sectors,
      final String deviceId,
      final String locale,
      final String osVersion,
      final String appVersion) {
    final var application = adminService.getPushApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw AdminException.of(
          "Failed to load email application; " + application,
          ErrorType.EMAIL_APPLICATION_LOAD_ERROR);
    }

    final var updateDevice = UpdateDeviceDto.builder()
        .deviceId(UUID.fromString(deviceId))
        .locale(locale)
        .osVersion(osVersion)
        .appVersion(appVersion)
        .build();

    final var deviceResult = pushService.updateDevice(application.applicationId(), updateDevice);

    final var aliases = pushService.getDeviceAliases(
        application.applicationId(),
        deviceResult.deviceId());

    return toResponse(deviceResult, aliases);
  }

  public void createDeviceMapping(
      final UUID applicationId,
      Set<String> sectors,
      final String deviceId,
      final String alias) {
    final var application = adminService.getPushApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw AdminException.of(
          "Failed to load email application; " + application,
          ErrorType.EMAIL_APPLICATION_LOAD_ERROR);
    }

    pushService.mapAlias(
        application.productId(),
        application.applicationId(),
        UUID.fromString(deviceId),
        alias);
  }

  public void deleteAliasMappings(
      final UUID applicationId,
      final Set<String> sectors,
      final String alias) {
    final var application = adminService.getPushApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw AdminException.of(
          "Failed to load email application; " + application,
          ErrorType.EMAIL_APPLICATION_LOAD_ERROR);
    }

    pushService.unmapByAlias(application.applicationId(), alias);
  }

  public void deleteDeviceMappings(
      final UUID applicationId,
      final Set<String> sectors,
      final String deviceId) {
    final var application = adminService.getPushApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw AdminException.of(
          "Failed to load email application; " + application,
          ErrorType.EMAIL_APPLICATION_LOAD_ERROR);
    }

    pushService.unmapByDevice(application.applicationId(), UUID.fromString(deviceId));
  }

  public void deleteDeviceAliasMapping(
      final UUID applicationId,
      final Set<String> sectors,
      final String deviceId,
      final String alias) {
    final var application = adminService.getPushApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw AdminException.of(
          "Failed to load email application; " + application,
          ErrorType.EMAIL_APPLICATION_LOAD_ERROR);
    }

    pushService.unmapByDeviceAndAlias(
        application.applicationId(),
        UUID.fromString(deviceId),
        alias);
  }

  public void deleteDeviceId(
      final UUID applicationId,
      final Set<String> sectors,
      final String deviceId) {
    final var application = adminService.getPushApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw AdminException.of(
          "Failed to load email application; " + application,
          ErrorType.EMAIL_APPLICATION_LOAD_ERROR);
    }

    pushService.deleteDevice(application, UUID.fromString(deviceId));
  }

  public RecordEntryPageResponse getRecordEntries(
      final UUID applicationId,
      final Set<String> sectors,
      final String from,
      final String to,
      final String status,
      final String searchKeyword,
      final String searchField,
      final String sendType,
      final Integer page,
      final Integer size) {
    final var application = adminService.getPushApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw AdminException.of(
          "Failed to load push application; " + application,
          ErrorType.PUSH_APPLICATION_LOAD_ERROR);
    }

    final var dateRange = DateUtils.getDefaultDateRange(from, to, 1L, ChronoUnit.DAYS);
    final var inferredFrom = dateRange.from();
    final var inferredTo = dateRange.to();
    if (!inferredTo.isAfter(inferredFrom)) {
      log.debug("Time range is invalid; applicationId: {}, from: {} to: {}", applicationId, from,
          to);
      throw PushException.of("Time range must be positive (to - from > 0)",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    verifyRecordEntrySearchFields(searchKeyword, searchField);

    final var searchOptions = PushRecordEntrySearchOption.builder()
        .from(inferredFrom)
        .to(inferredTo)
        .status(EnumUtils.getEnumIgnoreCase(PushRecordEntryStatusType.class, status))
        .searchKeyword(searchKeyword)
        .searchField(EnumUtils.getEnumIgnoreCase(PushRecordEntrySearchType.class, searchField))
        .sendType(EnumUtils.getEnumIgnoreCase(SendType.class, sendType))
        .page(page)
        .size(size)
        .build();

    final var entries = pushService.getRecordEntries(applicationId, searchOptions);

    return RecordEntryPageResponse.builder()
        .recordEntries(entries.get().map(CommunicationUtils::toResponse).toList())
        .page(entries.getNumber())
        .size(entries.getSize())
        .hasNext(entries.hasNext())
        .hasPrevious(entries.hasPrevious())
        .build();
  }

  public RecordPageResponse getRecordsOfEntry(
      final UUID applicationId,
      final Set<String> sectors,
      final String recordEntryId,
      final String from,
      final String to,
      final Long bulkRecordNumber,
      final Integer page,
      final Integer size) {
    final var application = adminService.getPushApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw AdminException.of(
          "Failed to load email application; " + application,
          ErrorType.EMAIL_APPLICATION_LOAD_ERROR);
    }

    final var dateRange = DateUtils.getDefaultDateRange(from, to, 1L, ChronoUnit.DAYS);
    final var inferredFrom = dateRange.from();
    final var inferredTo = dateRange.to();
    if (!inferredTo.isAfter(inferredFrom)) {
      log.debug("Time range is invalid; applicationId: {}, from: {} to: {}", applicationId, from,
          to);
      throw PushException.of("Time range must be positive (to - from > 0)",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    var recordPage = pushService.getRecordsOfEntry(
        applicationId, UUID.fromString(recordEntryId), inferredFrom, inferredTo, bulkRecordNumber, page, size, sectors);

    return RecordPageResponse.builder()
        .records(recordPage.get().map(CommunicationUtils::toResponse).toList())
        .page(recordPage.getNumber())
        .size(recordPage.getSize())
        .hasNext(recordPage.hasNext())
        .hasPrevious(recordPage.hasPrevious())
        .build();
  }

  @Transactional
  public TemplateWithPayloadResponse registerTemplate(
      final UUID applicationId,
      final Set<String> sectors,
      final String name,
      final String description,
      final String defaultLocale,
      final Boolean isBasicMode,
      final Set<String> tags,
      final Map<String, TemplatePayloadCommunicate> localizedPayloads) {
    final var application = adminService.getPushApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw AdminException.of(
          "Failed to load email application; " + application,
          ErrorType.EMAIL_APPLICATION_LOAD_ERROR);
    }

    final var templatePayloads = localizedPayloads.entrySet()
        .stream()
        .map(LambdaUtils::tuples)
        .map(function(CommunicationUtils::toDto))
        .toList();

    var createdTemplate = pushService.createTemplate(
        application.productId(),
        application.applicationId(),
        sectors,
        name,
        description,
        defaultLocale,
        isBasicMode == null ? false : isBasicMode,
        tags,
        templatePayloads);

    pushService.refreshTemplateCache(createdTemplate.productId(), createdTemplate.applicationId(),
        createdTemplate.entryId());

    return toResponse(createdTemplate);
  }

  public TemplateEntriesResponse getTemplateEntries(
      final UUID applicationId,
      final Set<String> sectors,
      final TemplateSearchRequest searchRequest) {
    if (applicationId == null) {
      throw PushException.of("The Push API requires an application id", ErrorType.APPLICATION_ID_REQUIRED);
    }
    var searchOptions = TemplateSearchOptions.builder()
        .applicationId(applicationId)
        .templateId(StringUtils.isBlank(searchRequest.templateId()) ? null : UUID.fromString(searchRequest.templateId()))
        .templateName(StringUtils.isBlank(searchRequest.templateName()) ? null : searchRequest.templateName())
        .locale(StringUtils.isBlank(searchRequest.locale()) ? null : searchRequest.locale())
        .build();
    var pageRequest = PageRequest.of(searchRequest.page(), searchRequest.size(), Sort.by(Sort.Order.desc("createdAt")));

    final var templateEntries = pushService.getTemplateEntries(searchOptions, sectors, pageRequest);

    return TemplateEntriesResponse.builder()
        .results(templateEntries.stream().map(CommunicationUtils::toTemplateResponse).toList())
        .hasNext(templateEntries.hasNext())
        .hasPrevious(templateEntries.hasPrevious())
        .build();
  }

  public TemplateWithPayloadResponse getTemplatePayloads(
      final UUID applicationId,
      final Set<String> sectors,
      final String templateId) {
    final var application = adminService.getPushApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw AdminException.of(
          "Failed to load email application; " + application,
          ErrorType.EMAIL_APPLICATION_LOAD_ERROR);
    }

    final var templatePayloads = pushService.getTemplate(
        application.productId(),
        application.applicationId(),
        sectors,
        UUID.fromString(templateId));

    return toResponse(templatePayloads);
  }

  public TemplatePayloadResponse updateTemplatePayload(
      final UUID applicationId,
      final Set<String> sectors,
      final String templateId,
      final String locale,
      final Boolean isBasicMode,
      final TemplatePayloadCommunicate payload) {
    final var application = adminService.getPushApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw AdminException.of(
          "Failed to load email application; " + application,
          ErrorType.EMAIL_APPLICATION_LOAD_ERROR);
    }

    final var payloadDto = toDto(
        application.productId(),
        application.applicationId(),
        UUID.fromString(templateId),
        locale,
        payload);
    final var createdPayload = pushService.createTemplatePayload(
        application.productId(),
        applicationId,
        payloadDto);

    final var entry = pushService.updateMode(
        application.productId(),
        application.applicationId(),
        templateId,
        sectors,
        isBasicMode != null && isBasicMode);

    pushService.refreshTemplateCache(createdPayload.productId(), applicationId,
        createdPayload.entryId());

    return toResponse(createdPayload);
  }

  public TemplateEntryResponse updateTemplateMeta(
      final UUID applicationId,
      final String templateId,
      final String name,
      final String description,
      final String defaultLocale,
      final Boolean isBasicMode,
      final Set<String> sectors,
      final Set<String> tags) {
    final var application = adminService.getPushApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw AdminException.of(
          "Failed to load email application; " + application,
          ErrorType.EMAIL_APPLICATION_LOAD_ERROR);
    }

    final var updatedTemplate = pushService.updateTemplateEntryMeta(
        application.productId(),
        application.applicationId(),
        UUID.fromString(templateId),
        name,
        description,
        defaultLocale,
        isBasicMode == null ? false : isBasicMode,
        sectors,
        tags);

    pushService.refreshTemplateCache(updatedTemplate.productId(), applicationId,
        updatedTemplate.entryId());

    return toResponse(updatedTemplate);
  }

  @Transactional
  public TemplateWithPayloadResponse updateRichTemplate(
      final UUID applicationId,
      final UUID entryId,
      final Set<String> sectors,
      final String name,
      final String description,
      final String defaultLocale,
      final Boolean isBasicMode,
      final Set<String> tags,
      final Map<String, TemplatePayloadCommunicate> localizedPayloads) {
    final var application = adminService.getPushApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw AdminException.of(
          "Failed to load push application; " + application,
          ErrorType.PUSH_APPLICATION_LOAD_ERROR);
    }

    final var templatePayloads = localizedPayloads == null ? new ArrayList<PushTemplatePayload>()
        : localizedPayloads.entrySet()
            .stream()
            .map(LambdaUtils::tuples)
            .map(function(CommunicationUtils::toDto))
            .toList();

    var updatedTemplate = pushService.updateTemplate(
        application.productId(),
        applicationId,
        entryId,
        sectors,
        name,
        description,
        defaultLocale,
        isBasicMode == null ? false : isBasicMode,
        tags,
        templatePayloads
    );

    return toResponse(updatedTemplate);
  }

  public List<SenderResponse> getSenders(
      final UUID productId,
      final ApplicationRegion region,
      final Set<String> sectors) {
    return adminService.getPushApplications(productId, region)
        .stream()
        .filter(application -> PredefinedSector.isApproved(application.sectors(), sectors))
        .map(CommunicationUtils::toResponse)
        .toList();

  }

  public RecordSingleSliceResponse getRecords(
      final UUID productId,
      final Set<String> sectors,
      final RecordPushRequest recordPushRequest) {
    final var inferredFrom = StringUtils.isBlank(recordPushRequest.from()) ?
        null :
        ZonedDateTime.parse(recordPushRequest.from());
    final var inferredTo = StringUtils.isBlank(recordPushRequest.to()) ?
        null :
        ZonedDateTime.parse(recordPushRequest.to());

    validateFromTo(inferredFrom, inferredTo);

    final var searchOption = RecordPushSearchOptions.builder()
        .from(inferredFrom)
        .to(inferredTo)
        .productId(productId)
        .applicationId(safeFromUuid(recordPushRequest.applicationId()))
        .query(recordPushRequest.query())
        .queryTarget(recordPushRequest.queryTarget())
        .status(recordPushRequest.status())
        .page(recordPushRequest.page())
        .size(recordPushRequest.size())
        .build();
    verifyQueryTarget(searchOption.query(), searchOption.queryTarget());

    final var records = pushService.getRecords(sectors, searchOption);

    final var applicationIds = records.stream()
        .map(PushRecord::applicationId)
        .filter(Objects::nonNull)
        .distinct()
        .toList();

    final var applications = adminService.getPushApplications(applicationIds);

    return toResponse(records, applications);
  }

  private void validateFromTo(
      ZonedDateTime from,
      ZonedDateTime to) {
    if (from == null && to == null) {
      return;
    }

    if (from == null || to == null) {
      log.debug("From or To date is null; from: {}, to: {}", from, to);
      throw PushException.of("Both from and to dates must be provided",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    if (!to.isAfter(from)) {
      log.debug("Invalid time range - 'to' date must be after 'from' date; from: {}, to: {}", from,
          to);
      throw PushException.of("Time range must be positive (to - from > 0)",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    final var betweenNow = Duration.between(ZonedDateTime.now(), from);
    if (betweenNow.toDays() < -91) {
      log.debug("Data request exceeds 90 day limit; from: {}, to: {}, days: {}",
          from, to, betweenNow.toDays());
      throw PushException.of("Historical data can only be retrieved for the last 90 days",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    final var betweenRange = Duration.between(from, to);
    if (Math.abs(betweenRange.toDays()) > 31) {
      log.debug("Date range exceeds 30 day limit; from: {}, to: {}, days: {}",
          from, to, Math.abs(betweenRange.toDays()));
      throw PushException.of("Date range cannot exceed 30 days",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }
  }

  private void verifyQueryTarget(
      final String query,
      final String queryTarget
  ) {

    if (StringUtils.isBlank(query) && StringUtils.isBlank(queryTarget)) {
      return;
    } else if ((StringUtils.isNotBlank(query) && StringUtils.isBlank(queryTarget)) ||
        (StringUtils.isBlank(query) && StringUtils.isNotBlank(queryTarget))
    ) {
      throw PushException.of(
          "If you use query target then we must also put query value",
          ErrorType.PUSH_RECORD_QUERY_TARGET_AND_QUERY_IS_NOT_EXISTS
      );
    }

    var isContains = QUERY_TARGET_LIST.contains(queryTarget);

    if (!isContains && StringUtils.isNotBlank(queryTarget)) {
      throw PushException.of(
          "Query target only supported deviceId, alias, templateId, templateName",
          ErrorType.PUSH_RECORD_QUERY_TARGET_NOT_SUPPORTED_ERROR);
    }
  }

  public DevicePageResponse getDevices(UUID applicationId, GetDevicesRequest searchRequest) {
    final Slice<PushDeviceWithAliasesResult> devices;
    if (searchRequest.isSearchByAlias()) {
      devices = pushService.getDevices(applicationId, searchRequest.alias(), searchRequest.page(), searchRequest.size());
    } else if (searchRequest.isSearchByDeviceId()) {
      devices = new SliceImpl<>(List.of(pushService.getDevice(applicationId, UUID.fromString(searchRequest.deviceId()))));
    } else {
      devices = pushService.getDevices(applicationId, searchRequest.page(), searchRequest.size());
    }
    return DevicePageResponse.builder()
        .devices(devices.stream().map(CommunicationUtils::toResponse).toList())
        .page(devices.getNumber())
        .size(devices.getSize())
        .hasNext(devices.hasNext())
        .hasPrevious(devices.hasPrevious())
        .build();
  }

  public DeviceResponse getDevice(UUID applicationId, UUID deviceId) {
    var device = pushService.getDevice(applicationId, deviceId);
    return toResponse(device);
  }

  public void deleteTemplate(
      final UUID productId,
      final Set<String> sectors,
      final List<String> templateIds) {
    final var templateIdsInUuid = templateIds.stream().map(UUID::fromString).toList();
    pushService.deleteTemplateEntry(productId, templateIdsInUuid);

    pushService.disableTemplateCache(productId, templateIdsInUuid);
  }

  private void verifyRecordEntrySearchFields(
      final String searchKeyword,
      final String searchField) {
    if (StringUtils.isBlank(searchKeyword) && StringUtils.isBlank(searchField)) {
      return;
    }

    if ((StringUtils.isNotBlank(searchKeyword) && StringUtils.isBlank(searchField)) ||
        (StringUtils.isBlank(searchKeyword) && StringUtils.isNotBlank(searchField))) {
      throw PushException.of(
          "If you use query target then we must also put query value",
          ErrorType.SMS_RECORD_SEARCH_FIELD_AND_KEYWORD_IS_NOT_EXISTS
      );
    }
  }

  public void downloadSampleExcel(
      final SampleExcelRequest body,
      final HttpServletResponse response) {
    try {
      List<String> parameterKeys = body != null ? body.parameterKeys() : Collections.emptyList();

      TemplateUtils.downloadSampleExcel(NotificationType.PUSH, parameterKeys, response);
    } catch (IOException e) {
      throw PushException.of(ErrorType.FILE_IO_ERROR.getMessage(), ErrorType.FILE_IO_ERROR, e);
    }
  }

  public RecordStatsResponse getRecordStats(UUID applicationId, UUID recordEntryId) {
    final var recordStatList = pushService.getRecordStats(applicationId, recordEntryId);

    var result = RecordStatsResponse.builder().build();

    for (PushRecordStats recordStats : recordStatList) {
      result = switch (recordStats.status()) {
        case REQUEST_ACCEPTED -> result.withRequestAcceptCount(recordStats.count());
        case REQUEST_SUBMITTING -> result.withRequestSubmittingCount(recordStats.count());
        case REQUEST_SUBMITTED -> result.withRequestSubmittedCount(recordStats.count());
        case REQUEST_FAILED -> result.withRequestFailureCount(recordStats.count());
        case DELIVERED -> result.withDeliveryCount(result.deliveryCount() + recordStats.count());
        case DELIVERY_FAILED -> result.withDeliveryFailureCount(recordStats.count());
        case REQUEST_CANCELED -> result.withCancelCount(recordStats.count());
        default -> null; // TODO: if we added new status on PushRecordStatusType, you should added this logic too
      };
    }

    return result;
  }
}
