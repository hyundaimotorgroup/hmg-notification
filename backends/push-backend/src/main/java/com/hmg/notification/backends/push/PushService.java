package com.hmg.notification.backends.push;

import static com.hmg.notification.backends.push.DtoConversionUtils.toResult;
import static com.hmg.notification.base.common.utils.LambdaUtils.tuples;

import com.hmg.notification.backends.push.model.dto.AwsPublishResultDto;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.constant.OrderBy;
import com.hmg.notification.base.common.constant.TemplateKey;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.admin.model.applications.push.PushApplication;
import com.hmg.notification.base.common.dto.admin.model.applications.push.PushApplicationResult;
import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.common.dto.push.enumerate.PushCredentialType;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import com.hmg.notification.base.common.dto.push.enumerate.SendMode;
import com.hmg.notification.base.common.dto.push.model.device.PushDeviceResult;
import com.hmg.notification.base.common.dto.push.model.device.PushDeviceWithAliasesResult;
import com.hmg.notification.base.common.dto.push.model.device.RegisterDevice;
import com.hmg.notification.base.common.dto.push.model.device.UpdateDevice;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordEntry;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordEntryResult;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordHistory;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordHistoryUpdateResult;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordResult;
import com.hmg.notification.base.common.dto.push.model.template.PushTemplateEntryResult;
import com.hmg.notification.base.common.dto.push.model.template.PushTemplatePayload;
import com.hmg.notification.base.common.dto.push.model.template.PushTemplatePayloadResult;
import com.hmg.notification.base.common.dto.push.model.template.PushTemplateWithPayloadsResult;
import com.hmg.notification.base.common.dto.sector.ResourceSector;
import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.PushException;
import com.hmg.notification.base.common.record.PushRecordEntrySearchOption;
import com.hmg.notification.base.common.record.RecordPushSearchOptions;
import com.hmg.notification.base.common.utils.LambdaUtils;
import com.hmg.notification.base.domain.admin.resource.sector.ResourceSectorService;
import com.hmg.notification.base.domain.push.device.PushDeviceService;
import com.hmg.notification.base.domain.push.device.model.dto.CreatePushDeviceDto;
import com.hmg.notification.base.domain.push.device.model.dto.SafeSearchByAliasDto;
import com.hmg.notification.base.domain.push.device.model.dto.SafeSearchByApplicationIdDto;
import com.hmg.notification.base.domain.push.device.model.dto.SafeSearchByDeviceIdAndAliasDto;
import com.hmg.notification.base.domain.push.device.model.dto.SafeSearchByDeviceIdDto;
import com.hmg.notification.base.domain.push.device.model.dto.UpdateDeviceDto;
import com.hmg.notification.base.domain.push.record.PushRecordService;
import com.hmg.notification.base.domain.push.record.model.PushRecordStats;
import com.hmg.notification.base.domain.push.record.model.dto.CountUnreadPushRecordsDto;
import com.hmg.notification.base.domain.push.record.model.dto.CreatePushRecordEntryDto;
import com.hmg.notification.base.domain.push.record.model.dto.InsertRecordDto;
import com.hmg.notification.base.domain.push.record.model.dto.SafeSearchByApplicationEntryDto;
import com.hmg.notification.base.domain.push.record.model.dto.SafeSearchRecordByIdDto;
import com.hmg.notification.base.domain.push.record.model.dto.SafeSearchRecordPageByEntryDto;
import com.hmg.notification.base.domain.push.record.model.dto.UpdateRecordStatusDto;
import com.hmg.notification.base.domain.push.template.PushTemplateService;
import com.hmg.notification.base.domain.push.template.dto.TemplateSearchOptions;
import com.hmg.notification.base.domain.push.template.model.dto.CreatePushTemplateDto;
import com.hmg.notification.base.domain.push.template.model.dto.CreatePushTemplatePayloadDto;
import com.hmg.notification.base.domain.push.template.model.dto.PushTemplateDetailDto;
import com.hmg.notification.base.domain.push.template.model.dto.SafeSearchTemplateEntryIdsDto;
import com.hmg.notification.base.domain.push.template.model.dto.SafeSearchTemplatePayloadDto;
import com.hmg.notification.base.domain.push.template.model.dto.UpdatePushTemplateEntryMetaDto;
import com.hmg.notification.infra.datasource.redis.SimpleCacheRepository;
import com.hmg.notification.infra.datasource.redis.aop.cache.RedisCacheable;
import com.hmg.notification.infra.datasource.redis.aop.cache.enumerate.EvictionMode;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Slf4j
@Validated
@Component
@ComponentScan({"com.hmg.notification.backends.push.config",})
public class PushService {

  private final AwsPushClient awsPushClient;
  private final PushDeviceService pushDeviceService;
  private final PushRecordService pushRecordService;
  private final PushTemplateService pushTemplateService;
  private final ResourceSectorService resourceSectorService;
  private final SimpleCacheRepository simpleCacheRepository;

  PushService(
      @NonNull final AwsPushClient awsPushClient,
      @NonNull final PushDeviceService pushDeviceService,
      @NonNull final PushRecordService pushRecordService,
      @NonNull final PushTemplateService pushTemplateService,
      final ResourceSectorService resourceSectorService,
      final SimpleCacheRepository simpleCacheRepository) {
    this.awsPushClient = awsPushClient;
    this.pushDeviceService = pushDeviceService;
    this.pushRecordService = pushRecordService;
    this.pushTemplateService = pushTemplateService;
    this.resourceSectorService = resourceSectorService;
    this.simpleCacheRepository = simpleCacheRepository;
  }

  @Transactional
  public PushDeviceResult registerDevice(
      @NotNull final PushApplicationResult application,
      @NotNull final RegisterDevice registerDevice) {

    var platformArn = getPlatformArn(application, registerDevice.platform(), registerDevice.pushCredential());
    final var awsEndpointArn = awsPushClient.registerPushToken(registerDevice.token(), platformArn);

    final var createPushDevice = CreatePushDeviceDto.builder()
        .token(registerDevice.token())
        .applicationId(application.applicationId())
        .model(registerDevice.model())
        .platform(registerDevice.platform())
        .pushCredential(registerDevice.pushCredential())
        .deviceUuid(registerDevice.deviceUuid())
        .locale(registerDevice.locale())
        .os(registerDevice.os())
        .osVersion(registerDevice.osVersion())
        .appVersion(registerDevice.appVersion())
        .awsEndpointArn(awsEndpointArn)
        .build();

    return pushDeviceService.saveDevice(createPushDevice);
  }

  private static String getPlatformArn(PushApplication application, PlatformType platform, PushCredentialType pushCredential) {
    String platformArn;
    if (pushCredential != null) {
      platformArn = switch (pushCredential) {
        case PushCredentialType.FCM -> application.gcmAwsPlatformApplicationArn();
        case PushCredentialType.APNS -> application.apnsAwsPlatformApplicationArn();
      };
    } else {
      platformArn = switch (platform) {
        case IOS -> application.apnsAwsPlatformApplicationArn();
        case ANDROID -> application.gcmAwsPlatformApplicationArn();
        case IOS_SANDBOX -> application.apnsAwsPlatformApplicationArn();
      };
    }

    if (StringUtils.isBlank(platformArn)) {
      throw PushException.of(
          "Given platform " + platform.name() + " credential " + pushCredential
              + " is not defined in the application",
          ErrorType.PUSH_APPLICATION_CONFIGURATION_ERROR);
    }

    return platformArn;
  }

  @Transactional
  public PushDeviceResult updateDevice(
      @NotNull final UUID applicationId,
      @NotNull final UpdateDevice updateDevice) {

    final var updatePushDevice = UpdateDeviceDto.builder()
        .locale(updateDevice.locale())
        .osVersion(updateDevice.osVersion())
        .appVersion(updateDevice.appVersion())
        .build();

    return pushDeviceService.saveDevice(applicationId, updateDevice.deviceId(), updatePushDevice);
  }

  @Transactional
  public void deleteDevice(@NotNull final PushApplicationResult application, @NotNull final UUID deviceId) {
    final var safeSearch = SafeSearchByDeviceIdDto.builder()
        .deviceId(deviceId)
        .applicationId(application.applicationId())
        .build();

    var device = pushDeviceService.deleteDevice(safeSearch);

    awsPushClient.deletePushToken(device.awsEndpointArn());
  }

  public List<? extends PushDeviceResult> getDevicesOfAlias(
      @NotNull final UUID applicationId,
      @NotNull final String alias) {
    final var safeSearch = SafeSearchByAliasDto.builder()
        .applicationId(applicationId)
        .alias(alias)
        .build();

    return pushDeviceService.getDeviceOfAlias(safeSearch);
  }

  public Set<String> getDeviceAliases(
      @NotNull final UUID applicationId,
      @NotNull final UUID deviceId) {
    return pushDeviceService.getMappingOfDevice(applicationId, deviceId);
  }

  public Slice<PushDeviceWithAliasesResult> getDevices(
      @NotNull final UUID applicationId,
      final Integer page,
      final Integer size) {
    final var safeSearch = SafeSearchByApplicationIdDto.builder()
        .applicationId(applicationId)
        .pageRequest(PageRequest.of(page, size))
        .build();
    return pushDeviceService.getDevicesWithAliases(safeSearch);
  }

  public PushDeviceWithAliasesResult getDevice(
      @NotNull final UUID applicationId,
      final UUID deviceId) {
    final var safeSearch = SafeSearchByDeviceIdDto.builder()
        .applicationId(applicationId)
        .deviceId(deviceId)
        .build();
    return pushDeviceService.getDeviceWithAliases(safeSearch);
  }

  public Slice<PushDeviceWithAliasesResult> getDevices(
      @NotNull final UUID applicationId,
      final String alias,
      final Integer page,
      final Integer size) {
    final var safeSearch = SafeSearchByAliasDto.builder()
        .applicationId(applicationId)
        .alias(alias)
        .pageRequest(PageRequest.of(page, size))
        .build();
    return pushDeviceService.getDevicesWithAliases(safeSearch);
  }

  public void mapAlias(
      @NotNull final UUID productId,
      @NotNull final UUID applicationId,
      @NotNull final UUID deviceId,
      @NotNull final String alias) {
    pushDeviceService.createMapping(productId, applicationId, deviceId, alias);
  }

  public void unmapByAlias(@NotNull final UUID applicationId, @NotNull final String alias) {
    final var safeSearch = SafeSearchByAliasDto.builder()
        .applicationId(applicationId)
        .alias(alias)
        .build();

    pushDeviceService.deleteMapping(safeSearch);
  }

  public void unmapByDevice(@NotNull final UUID applicationId, @NotNull final UUID deviceId) {
    final var safeSearch = SafeSearchByDeviceIdDto.builder()
        .applicationId(applicationId)
        .deviceId(deviceId)
        .build();

    pushDeviceService.deleteMapping(safeSearch);
  }

  public void unmapByDeviceAndAlias(
      @NotNull final UUID applicationId,
      @NotNull final UUID deviceID,
      @NotBlank final String alias) {
    final var safeSearch = SafeSearchByDeviceIdAndAliasDto.builder()
        .applicationId(applicationId)
        .deviceId(deviceID)
        .alias(alias)
        .build();

    pushDeviceService.deleteMapping(safeSearch);
  }

  @Transactional
  public PushRecordEntryResult createRecordEntry(
      @NotNull final UUID productId,
      @NotNull final PushApplicationResult application,
      @NotNull final SendType sendType,
      final UUID templateId,
      final String templateName) {
    var createRecordEntry =
        CreatePushRecordEntryDto.builder()
            .productId(productId)
            .applicationId(application.applicationId())
            .sendType(sendType)
            .templateId(templateId)
            .templateName(templateName)
            .build();
    return pushRecordService.createRecordEntry(createRecordEntry);
  }

  public static String personalize(final String template, final Map<String, String> parameters) {
    var personalizedTemplate = template;
    if (MapUtils.isEmpty(parameters)) {
      return template;
    }
    for (var entry : parameters.entrySet()) {
      String value = Matcher.quoteReplacement(entry.getValue());
      personalizedTemplate = personalizedTemplate.replaceAll(
          "\\{\\{" + Pattern.quote(entry.getKey()) + "}}",
          value);
    }

    return personalizedTemplate;
  }

  // NOTE: `@Transaction` annotation is not allowed to this method because record
  // status should be written as separated as before and after sending message to CSP Push Service.
  public PushRecordResult publish(
      @NotNull final PushApplicationResult application,
      @NotNull final UUID recordEntryId,
      final Long collectorId,
      final Long recordSequence,
      @NotNull final UUID deviceId,
      final String alias,
      @NotNull final String methodKey,
      final Set<String> tags,
      @NotNull final SendMode mode,
      @NotNull final PushTemplatePayload defaultPayload,
      @NotNull final String templateName,
      @NotNull final Map<@NotBlank String, @NotNull ? extends PushTemplatePayload> localizedPayloads,
      final Map<String, String> parameters) {
    final var searchDevice =
        SafeSearchByDeviceIdDto.builder()
            .applicationId(application.applicationId())
            .deviceId(deviceId)
            .build();
    final var device = pushDeviceService.getDevice(searchDevice);
    if (device == null) {
      throw PushException.of(
          "Push device not found; deviceId: " + deviceId, ErrorType.PUSH_DEVICE_NOT_FOUND_ERROR);
    }

    var payload = localizedPayloads.get(device.locale());
    if (Objects.isNull(payload)) {
      payload = defaultPayload;
    }

    final var personalizedApns = personalize(payload.apnsPayload(), parameters);
    final var personalizedGcm = personalize(payload.gcmPayload(), parameters);
    final var personalizedDefault = personalize(payload.defaultPayload(), parameters);

    final var awsPayload = awsPushClient.buildAwsPayload(
        personalizedApns,
        personalizedGcm,
        personalizedDefault
    );

    var insertRecord = InsertRecordDto.builder()
        .productId(application.productId())
        .applicationId(application.applicationId())
        .entryId(recordEntryId)
        .collectorId(collectorId)
        .recordSequence(recordSequence)
        .payloadId(payload.payloadId())
        .templateId(defaultPayload.entryId())
        .templateName(templateName)
        .methodKey(methodKey)
        .awsPayload(awsPayload)
        .deviceId(device.deviceId())
        .alias(alias)
        .token(device.token())
        .deviceUuid(device.deviceUuid())
        .platform(device.platform())
        .locale(device.locale())
        .model(device.model())
        .os(device.os())
        .osVersion(device.osVersion())
        .appVersion(device.appVersion())
        .tags(tags)
        .status(PushRecordStatusType.REQUEST_ACCEPTED)
        .build();

    final var record = pushRecordService.insertRecord(insertRecord);

    final var searchRecord = SafeSearchRecordByIdDto.builder()
        .applicationId(application.applicationId())
        .recordId(record.recordId())
        .build();

    try {
      final var awsPublishResult = awsPushClient.publish(
          personalizedApns,
          personalizedGcm,
          personalizedDefault,
          device.awsEndpointArn(),
          mode);

      final var updatedRecord = pushRecordService.updateRecordStatusAsRequestSubmitted(
          searchRecord,
          awsPublishResult.msgId(),
          awsPublishResult.payload());
      return pushRecordService.insertHistory(updatedRecord);
    } catch (AwsException e) {
      log.debug("[Push failed] Failed while publishing push message; {}", deviceId, e);
      return pushRecordService.updateRecordStatusAsRequestFailed(
          searchRecord,
          e.getCause().getMessage());
    }
  }

  public List<? extends PushRecordHistoryUpdateResult> markRecordsAsRead(
      @NotNull final UUID applicationId,
      @NotNull final UUID deviceId,
      @NotNull final List<UUID> recordEntryIds) {
    return pushRecordService.updateRecordStatusAsRead(applicationId, deviceId, recordEntryIds);
  }

  public Long countUnreadRecords(
      @NotNull final UUID applicationId,
      @NotNull final UUID deviceId,
      @NotNull final ZonedDateTime from,
      @NotNull final ZonedDateTime to) {
    final var countUnreadRecords = CountUnreadPushRecordsDto.builder()
        .applicationId(applicationId)
        .deviceId(deviceId)
        .from(from)
        .to(to)
        .build();

    return pushRecordService.countUnreadRecord(countUnreadRecords);
  }

  public Slice<PushRecordEntry> getRecordEntries(
      @NotNull final UUID applicationId,
      @NotNull final ZonedDateTime from,
      @NotNull final ZonedDateTime to,
      @NotNull final Integer page,
      @NotNull final Integer size) {
    var pageable = PageRequest.of(
        page,
        size,
        Sort.by(Sort.Order.desc(OrderBy.RECORD_ENTRIES_ORDER_BY_COLUMN)));
    return pushRecordService.getRecordEntries(applicationId, from, to, pageable)
        .map(DtoConversionUtils::toResult);
  }

  public Slice<PushRecordEntry> getRecordEntries(
      final UUID applicationId,
      final PushRecordEntrySearchOption searchOption) {
    var pageable = PageRequest.of(
        searchOption.page(),
        searchOption.size(),
        Sort.by(Sort.Order.desc(OrderBy.RECORD_ENTRIES_ORDER_BY_COLUMN)));
    final var safeSearch = SafeSearchByApplicationEntryDto.builder()
        .applicationId(applicationId)
        .from(searchOption.from())
        .to(searchOption.to())
        .status(searchOption.status())
        .searchKeyword(searchOption.searchKeyword())
        .searchField(searchOption.searchField())
        .sendType(searchOption.sendType())
        .pageRequest(pageable)
        .build();

    final var result = pushRecordService.getRecordEntries(safeSearch);

    return result.map(DtoConversionUtils::toResult);
  }

  public Slice<? extends PushRecordResult> getRecordsOfEntry(
      @NotNull final UUID applicationId,
      @NotNull final UUID recordEntryId,
      @NotNull final ZonedDateTime from,
      @NotNull final ZonedDateTime to,
      final Long bulkRecordNumber,
      @NotNull final Integer page,
      @NotNull final Integer size,
      final Set<String> sectors) {
    var pageRequest = PageRequest.of(
        page,
        size,
        Sort.by(Sort.Order.desc(OrderBy.RECORD_ENTRIES_ORDER_BY_COLUMN)));
    var searchRecord =
        SafeSearchRecordPageByEntryDto.builder()
            .applicationId(applicationId)
            .recordEntryId(recordEntryId)
            .bulkRecordNumber(bulkRecordNumber)
            .from(from)
            .to(to)
            .pageRequest(pageRequest)
            .build();
    return pushRecordService.getRecordsByEntry(searchRecord, sectors);
  }

  public List<? extends PushRecordHistory> getRecordsOfDevice(
      @NotNull final UUID applicationId,
      @NotNull final UUID deviceId,
      @Nullable final String query,
      @NotNull final Integer page,
      @NotNull final Integer size) {
    return pushRecordService.getRecordsByDeviceAndTags(applicationId, deviceId, query, page, size);
  }

  @RedisCacheable(key = /* language=SpEL */ "'templates:push:{' + #productId + '}:' + #pushMessage.entryId()", returnType = PushTemplateDetailDto.class, eviction = EvictionMode.REFRESH)
  public PushTemplatePayloadResult createTemplatePayload(
      @NotNull final UUID productId,
      @NotNull final UUID applicationId,
      @NotNull final PushTemplatePayload pushMessage) {
    final var createPayload = CreatePushTemplatePayloadDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .entryId(pushMessage.entryId())
        .locale(pushMessage.locale())
        .apnsPayload(pushMessage.apnsPayload())
        .gcmPayload(pushMessage.gcmPayload())
        .defaultPayload(pushMessage.defaultPayload())
        .build();
    return pushTemplateService.createPayload(createPayload);
  }

  @RedisCacheable(key = /* language=SpEL */ "'templates:push:{' + #productId + '}:' + #entryId", returnType = PushTemplateDetailDto.class, eviction = EvictionMode.REFRESH)
  @Transactional
  public PushTemplateWithPayloadsResult updateTemplate(
      @NotNull final UUID productId,
      @NotNull final UUID applicationId,
      @NotNull final UUID entryId,
      final Set<String> sectors,
      @NotBlank final String name,
      final String description,
      @NotBlank final String defaultLocale,
      final Boolean isBasicMode,
      Set<String> tags,
      final List<? extends PushTemplatePayload> payloads) {
    if (CollectionUtils.isNotEmpty(payloads)) {
      var result = pushTemplateService.createPayloads(productId, applicationId, entryId, payloads);
    }
    var updatedEntry =
        updateTemplateEntryMeta(productId, applicationId, entryId, name, description, defaultLocale, isBasicMode, sectors, tags);

    return getTemplate(productId, applicationId, sectors, entryId);
  }

  public PushTemplateWithPayloadsResult createTemplate(
      @NotNull final UUID productId,
      @NotNull final UUID applicationId,
      final Set<String> sectors,
      @NotBlank final String name,
      final String description,
      @NotBlank final String defaultLocale,
      final Boolean isBasicMode,
      Set<String> tags,
      @NotEmpty final List<? extends PushTemplatePayload> payloads) {
    final var createTemplateEntry = CreatePushTemplateDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .name(name)
        .description(description)
        .defaultLocale(defaultLocale)
        .isBasicMode(isBasicMode)
        .tags(tags)
        .build();

    final var createdEntry = pushTemplateService.create(createTemplateEntry);

    final var resourceSectors = Streams.of(resourceSectorService.replaceAll(
            createdEntry.toResource(),
            sectors))
        .map(ResourceSector::name)
        .collect(Collectors.toSet());

    final var createdPayloads = payloads.stream()
        .map(payload -> CreatePushTemplatePayloadDto.builder()
            .productId(productId)
            .applicationId(applicationId)
            .entryId(createdEntry.entryId())
            .locale(payload.locale())
            .apnsPayload(payload.apnsPayload())
            .gcmPayload(payload.gcmPayload())
            .defaultPayload(payload.defaultPayload())
            .build())
        .map(pushTemplateService::createPayload)
        .map(createdPayload -> tuples(createdPayload.locale(), createdPayload))
        .collect(LambdaUtils.toMap());

    return toResult(createdEntry.toBuilder().sectors(resourceSectors).build(), createdPayloads);
  }

  public List<? extends PushTemplateEntryResult> getTemplateEntries(
      @NotNull final UUID applicationId,
      Set<String> sectors) {
    return Streams.of(pushTemplateService.getAll(applicationId))
        .filter(template -> PredefinedSector.isApproved(template.sectors(), sectors))
        .toList();
  }

  public Slice<? extends PushTemplateWithPayloadsResult> getTemplateEntries(
      final TemplateSearchOptions searchOptions,
      Set<String> sectors,
      final PageRequest pageRequest) {

    return pushTemplateService.getAll(searchOptions, sectors, pageRequest);
  }

  @Transactional(readOnly = true)
  @RedisCacheable(key = /* language=SpEL */ "'templates:push:{' + #productId + '}:' + #entryId", returnType = PushTemplateDetailDto.class, readThrough = true)
  public PushTemplateWithPayloadsResult getTemplate(
      @NotNull final UUID productId,
      @NotNull final UUID applicationId,
      Set<String> sectors,
      @NotNull final UUID entryId) {
    final var safeSearch = SafeSearchTemplatePayloadDto.builder()
        .applicationId(applicationId)
        .entryId(entryId)
        .productId(productId)
        .build();

    final var template = pushTemplateService.get(safeSearch);

    if (!PredefinedSector.isApproved(template.sectors(), sectors)) {
      throw PushException.of(
          "Failed to load push template; " + applicationId + ", " + entryId,
          ErrorType.PUSH_TEMPLATE_LOAD_ERROR);
    }

    return template;
  }

  @Transactional
  public PushTemplateEntryResult updateTemplateEntryMeta(
      @NotNull final UUID productId,
      @NotNull final UUID applicationId,
      @NotNull final UUID templateId,
      final String name,
      final String description,
      final String defaultLocale,
      final Boolean isBasicMode,
      final Set<String> sectors,
      final Set<String> tags) {
    final var updateTemplateEntry = UpdatePushTemplateEntryMetaDto.builder()
        .applicationId(applicationId)
        .entryId(templateId)
        .name(name)
        .description(description)
        .defaultLocale(defaultLocale)
        .isBasicMode(isBasicMode)
        .tags(tags)
        .build();

    final var entry = pushTemplateService.updateTemplateEntryMeta(updateTemplateEntry);

    if (!PredefinedSector.isApproved(sectors, entry.sectors())) {
      throw PushException.of(
          "Failed to load push template; " + applicationId + ", " + templateId,
          ErrorType.PUSH_TEMPLATE_LOAD_ERROR);
    }

    final var resourceSectors = Streams.of(resourceSectorService.replaceAll(
            entry.toResource(),
            sectors))
        .map(ResourceSector::name)
        .collect(Collectors.toSet());

    // NOTE: For template cache refresh
    refreshTemplateCache(productId, applicationId, entry.entryId());

    return entry.toBuilder().sectors(resourceSectors).build();
  }

  @Transactional
  public void deleteTemplateEntry(@NotNull final UUID productId, @NotNull final List<UUID> entryIds) {
    final var safeSearch = SafeSearchTemplateEntryIdsDto.builder()
        .productId(productId)
        .entryIds(entryIds)
        .build();
    pushTemplateService.archivePayload(safeSearch);
    pushTemplateService.disable(safeSearch);
    resourceSectorService.disable(
        productId,
        ApplicationType.PUSH,
        SectoredResourceType.TEMPLATE,
        entryIds);
  }

  public String sendWithoutSave(PushApplication application, InsertRecordDto record) {
    AwsPublishResultDto publish = awsPushClient.publish(
        record.awsPayload(), record.awsEndpointArn(), SendMode.SEND_AND_HISTORY);
    return publish.msgId();
  }

  public String sendWithoutSave(
      final String payload,
      final String awsEndpointArn
  ) {
    AwsPublishResultDto publish = awsPushClient.publish(
        payload,
        awsEndpointArn,
        SendMode.SEND_AND_HISTORY);
    return publish.msgId();
  }

  public void refreshTemplateCache(@NotNull final UUID productId,
      @NotNull final UUID applicationId,
      @NotNull final UUID entryId) {
    final var safeSearch = SafeSearchTemplatePayloadDto.builder()
        .applicationId(applicationId)
        .entryId(entryId)
        .productId(productId)
        .build();

    final var template = pushTemplateService.get(safeSearch);

    if (template != null) {
      final var key = TemplateKey.getTemplateKey(NotificationType.PUSH, productId.toString(), entryId.toString());
      simpleCacheRepository.save(key, template);
    }
  }

  public Slice<? extends PushRecordResult> getRecords(
      final Set<String> sectors,
      final RecordPushSearchOptions searchOption) {
    final var pageRequest = PageRequest.of(
        searchOption.page(),
        searchOption.size(),
        Sort.by(Sort.Order.desc(OrderBy.RECORDS_ORDER_BY_COLUMN)));

    return pushRecordService.getRecords(sectors, searchOption, pageRequest);
  }

  public void disableTemplateCache(UUID productId, List<UUID> templateIds) {
    List<String> keys = templateIds.stream()
        .map(entryId -> TemplateKey.getTemplateKey(
            NotificationType.PUSH,
            productId.toString(),
            entryId.toString()))
        .toList();
    simpleCacheRepository.unlink(keys);
  }

  @Transactional
  public PushTemplateEntryResult updateMode(
      final UUID productId,
      final UUID applicationId,
      final String templateId,
      final Set<String> sectors,
      final Boolean isBasicMode) {
    final var entryId = UUID.fromString(templateId);
    final var entry = pushTemplateService.getEntry(applicationId, entryId);

    return updateTemplateEntryMeta(
        productId,
        applicationId,
        entry.entryId(),
        entry.name(),
        entry.description(),
        entry.defaultLocale(),
        isBasicMode,
        entry.sectors(),
        entry.tags()
    );
  }

  public PushRecordResult updateRecordSendResult(final UpdateRecordStatusDto statusDto) {
    return pushRecordService.updateRecordStatusSendResult(statusDto);
  }

  public String buildAwsPayload(
      final String apnsPayload,
      final String gcmPayload,
      final String defaultPayload
  ) throws AwsException {
    return awsPushClient.buildAwsPayload(apnsPayload, gcmPayload, defaultPayload);
  }

  public List<PushRecordStats> getRecordStats(
      final UUID applicationId,
      final UUID recordEntryId) {
    return pushRecordService.getRecordStats(applicationId, recordEntryId);
  }
}
