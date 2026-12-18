package com.hmg.notification.integration.api.sms.service;

import static com.hmg.notification.integration.api.sms.service.CommunicationUtils.toRecordEntriesResponse;
import static com.hmg.notification.integration.api.sms.service.CommunicationUtils.toRecordsResponse;
import static com.hmg.notification.integration.api.sms.service.CommunicationUtils.toResponse;

import com.hmg.notification.backends.admin.AdminService;
import com.hmg.notification.backends.sms.SmsService;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.sms.enumerate.MessageSizeLimitPolicy;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsOptOutType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordEntrySearchType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordEntryStatusType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsWebhookEventType;
import com.hmg.notification.base.common.dto.sms.model.template.SmsPayloadAttachment;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.SmsException;
import com.hmg.notification.base.common.record.SingleRecordSearchOptions;
import com.hmg.notification.base.common.record.SmsRecordEntrySearchOption;
import com.hmg.notification.base.common.record.SmsRecordSearchOptions;
import com.hmg.notification.base.common.utils.DateUtils;
import com.hmg.notification.base.common.utils.TemplateUtils;
import com.hmg.notification.base.domain.admin.product.ProductService;
import com.hmg.notification.base.domain.sms.record.model.dto.SmsRecordStats;
import com.hmg.notification.infra.datasource.redis.SimpleCacheRepository;
import com.hmg.notification.integration.api.sms.model.communication.attachment.AttachmentWithIdResponse;
import com.hmg.notification.integration.api.sms.model.communication.optout.OptOutedNumberSliceResponse;
import com.hmg.notification.integration.api.sms.model.communication.record.RecordEntryPageResponse;
import com.hmg.notification.integration.api.sms.model.communication.record.RecordPageResponse;
import com.hmg.notification.integration.api.sms.model.communication.record.RecordResponse;
import com.hmg.notification.integration.api.sms.model.communication.record.RecordSmsRequest;
import com.hmg.notification.integration.api.sms.model.communication.record.RecordStatsResponse;
import com.hmg.notification.integration.api.sms.model.communication.record.RecordsSingleSliceResponse;
import com.hmg.notification.integration.api.sms.model.communication.record.RecordsSmsRequest;
import com.hmg.notification.integration.api.sms.model.communication.send.SampleExcelRequest;
import com.hmg.notification.integration.api.sms.model.communication.send.SendSingleResponse;
import com.hmg.notification.integration.api.sms.model.communication.sender.SenderResponse;
import com.hmg.notification.integration.api.sms.model.communication.sender.VerifiedPhoneNumberResponse;
import com.hmg.notification.integration.api.sms.model.communication.setting.advertisement.AdvertisementOptOutSettingResponse;
import com.hmg.notification.integration.api.sms.model.communication.setting.advertisement.AdvertisementSettingResponse;
import com.hmg.notification.integration.api.sms.model.communication.setting.webhook.WebhookEndpointResponse;
import com.hmg.notification.integration.api.sms.model.communication.template.TemplateResponse;
import io.micrometer.common.util.StringUtils;
import jakarta.annotation.Nullable;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
public class SmsApiService {

  private static final List<String> QUERY_TARGET_LIST = List.of("recordId", "templateName", "templateId", "senderNumber");

  private final AdminService adminService;
  private final SmsService smsService;
  private final SimpleCacheRepository cacheRepository;
  private final ProductService productService;

  public SmsApiService(
      @NonNull final AdminService adminService,
      @NonNull final SmsService smsService,
      @NonNull final SimpleCacheRepository cacheRepository, ProductService productService) {
    this.adminService = adminService;
    this.smsService = smsService;
    this.cacheRepository = cacheRepository;
    this.productService = productService;
  }

  public List<SenderResponse> getSenders(
      final UUID productId,
      final ApplicationRegion region,
      final Set<String> sectors) {
    return adminService.getSmsApplications(productId, region)
        .stream()
        .filter(application -> PredefinedSector.isApproved(application.sectors(), sectors))
        .map(CommunicationUtils::toResponse)
        .toList();
  }

  public void refreshTemplateCache(
      final UUID productId,
      final UUID templateId) {
    try {
      smsService.refreshTemplateCache(productId, templateId);
    } catch (Exception e) {
      log.error(
          "Error while refreshing template cache. productId={} templateId={}",
          productId,
          templateId,
          e);
    }
  }

  @Transactional
  public TemplateResponse registerTemplate(
      final ApplicationRegion region,
      final UUID productId,
      final String name,
      final String description,
      final Set<String> sectors,
      final String type,
      final String title,
      final String content,
      final String deliveryType,
      final Long advertisementOptOutSettingId,
      @Nullable final List<MultipartFile> attachments) {
    final var templateEntry = smsService.createTemplateEntry(productId, name, description, sectors);
    final var smsType = EnumUtils.getEnum(SmsType.class, type);
    final var templatePayload = smsService.updateTemplatePayload(
        productId,
        templateEntry.entryId(),
        smsType,
        title,
        content,
        EnumUtils.getEnumIgnoreCase(SmsDeliveryType.class, deliveryType),
        advertisementOptOutSettingId);

    if (smsType == SmsType.MMS) {
      final var attachmentIds = Streams.of(attachments)
          .map(attachment -> smsService.uploadTemplateAttachment(
              region,
              productId,
              templateEntry.entryId().toString(),
              attachment))
          .map(SmsPayloadAttachment::attachmentId)
          .collect(Collectors.toSet());
      final var payloadAttachments = smsService.updateTemplateAttachmentMapping(
          productId,
          templateEntry.entryId(),
          templatePayload.payloadId(),
          attachmentIds);
      return toResponse(templateEntry, templatePayload, payloadAttachments);
    } else {
      return toResponse(templateEntry, templatePayload);
    }
  }

  @Transactional
  public TemplateResponse registerTemplate(
      final UUID productId,
      final String name,
      final String description,
      final Set<String> sectors,
      final String type,
      final String title,
      final String content,
      final String deliveryType,
      final Long advertisementOptOutSettingId,
      @Nullable final Set<Integer> attachmentIds) {
    final var templateEntry = smsService.createTemplateEntry(productId, name, description, sectors);
    final var smsType = EnumUtils.getEnum(SmsType.class, type);
    final var templatePayload = smsService.updateTemplatePayload(
        productId,
        templateEntry.entryId(),
        smsType,
        title,
        content,
        EnumUtils.getEnumIgnoreCase(SmsDeliveryType.class, deliveryType),
        advertisementOptOutSettingId);

    if (smsType == SmsType.MMS) {
      final var attachments = CollectionUtils.isEmpty(attachmentIds) ?
          null :
          smsService.updateTemplateAttachmentMapping(
              productId,
              templateEntry.entryId(),
              templatePayload.payloadId(),
              Set.copyOf(attachmentIds));
      return toResponse(templateEntry, templatePayload, attachments);
    } else {
      return toResponse(templateEntry, templatePayload);
    }
  }

  public List<TemplateResponse> getTemplates(final UUID productId, final Set<String> sectors) {
    final var templates = smsService.getTemplates(productId, sectors);

    return templates.stream().map(CommunicationUtils::toResponse).toList();
  }

  public TemplateResponse getTemplate(
      final UUID productId,
      final Set<String> sectors,
      final String entryId) {
    final var template = smsService.getTemplate(productId, sectors, UUID.fromString(entryId));

    return toResponse(template);
  }

  public InputStreamResource getTemplateAttachment(
      final UUID productId,
      final Integer attachmentId) {
    var fileInputStream = smsService.getAttachmentInputStream(productId, attachmentId);
    return new InputStreamResource(fileInputStream);
  }

  public AttachmentWithIdResponse uploadTemplateAttachment(
      final ApplicationRegion region,
      final UUID productId,
      MultipartFile file) {
    final var result = smsService.uploadTemplateAttachment(region, productId, "pre-uploaded", file);

    return toResponse(result);
  }

  @Transactional
  public TemplateResponse updateTemplate(
      final UUID productId,
      final Set<String> sectors,
      final String templateId,
      final String name,
      final String description,
      final String type,
      final String title,
      final String body,
      final String deliveryType,
      final Long advertisementOptOutSettingId,
      final Set<Integer> attachmentIds) {
    final var templateEntry = smsService.updateTemplateEntryMeta(
        productId,
        UUID.fromString(templateId),
        name,
        description,
        sectors);
    final var smsType = EnumUtils.getEnum(SmsType.class, type);
    final var templatePayload = smsService.updateTemplatePayload(
        productId,
        UUID.fromString(templateId),
        EnumUtils.getEnum(SmsType.class, type),
        title,
        body,
        EnumUtils.getEnumIgnoreCase(SmsDeliveryType.class, deliveryType),
        advertisementOptOutSettingId);

    if (smsType == SmsType.MMS) {
      final var attachments = CollectionUtils.isEmpty(attachmentIds) ?
          null :
          smsService.updateTemplateAttachmentMapping(
              productId,
              templateEntry.entryId(),
              templatePayload.payloadId(),
              Set.copyOf(attachmentIds));
      return toResponse(templateEntry, templatePayload, attachments);
    } else {
      return toResponse(templateEntry, templatePayload);
    }
  }

  @Transactional
  public void deleteTemplate(
      final UUID productId,
      final Set<String> sectors,
      final List<String> templateIds) {
    final var templateIdsInUuid = templateIds.stream().map(UUID::fromString).toList();
    smsService.archiveTemplatePayload(productId, templateIdsInUuid);
    smsService.deleteTemplateEntry(productId, templateIdsInUuid);

    smsService.disableTemplateCache(productId, templateIdsInUuid);
  }

  public SendSingleResponse sendSingle(
      final UUID applicationId,
      final ApplicationRegion region,
      final Set<String> sectors,
      final String receiverNumber,
      final String customSenderPhoneNumber,
      final String templateId,
      final String billingKey,
      final Map<String, String> parameters,
      final MessageSizeLimitPolicy messageSizeLimitPolicy,
      @Nullable final List<MultipartFile> attachments) {
    final var application = adminService.getSmsApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw SmsException.of(
          "Failed to load sms application; " + application,
          ErrorType.SMS_APPLICATION_LOAD_ERROR);
    }

    adminService.validateBillingKey(application.productId(), billingKey);

    final var templateWithPayloads = smsService.getTemplate(application.productId(), sectors, UUID.fromString(templateId));

    if (!PredefinedSector.isApproved(templateWithPayloads.sectors(), sectors)) {
      throw SmsException.of(
          "Failed to load sms template; " + templateId,
          ErrorType.SMS_TEMPLATES_LOAD_ERROR
      );
    }

    final var payload = Stream.ofNullable(templateWithPayloads.payloads())
        .map(Map::values)
        .flatMap(Collection::stream)
        .findFirst()
        .orElseThrow(() -> SmsException.of(
            "Failed to get template payload with entry; Empty payload with given templateEntryId; "
                + templateId,
            ErrorType.SMS_TEMPLATE_PAYLOAD_WITH_ENTRY_LOAD_ERROR));

    final var optOutNumber = payload.deliveryType() == SmsDeliveryType.ADVERTISEMENT ? payload.optOutSetting().number() : null;
    final var optOutType = payload.deliveryType() == SmsDeliveryType.ADVERTISEMENT ? payload.optOutSetting().type() : null;

    final var recordEntry = smsService.createRecordEntry(
        application.productId(),
        applicationId,
        SendType.SINGLE,
        messageSizeLimitPolicy,
        application.senderNumber(),
        payload.entryId(),
        templateWithPayloads.name(),
        payload.type(),
        payload.deliveryType(),
        optOutNumber,
        optOutType
    );

    final var record = smsService.send(
        application,
        region,
        payload,
        recordEntry,
        receiverNumber,
        customSenderPhoneNumber,
        parameters,
        messageSizeLimitPolicy,
        billingKey,
        attachments);

    return toResponse(recordEntry, record);
  }

  public RecordEntryPageResponse getRecordEntryPageByProductId(
      final UUID productId,
      final Set<String> sectors,
      final String from,
      final String to,
      final String status,
      final String searchKeyword,
      final String searchField,
      final List<SmsType> smsTypes,
      final String sendType,
      final Integer page,
      final Integer size) {
    final var dateRange = DateUtils.getDefaultDateRange(from, to, 1L, ChronoUnit.DAYS);
    final var inferredFrom = dateRange.from();
    final var inferredTo = dateRange.to();
    if (!inferredTo.isAfter(inferredFrom)) {
      log.debug(
          "Time range is invalid; productId: {}, sectors: {}, from: {} to: {}",
          productId,
          sectors,
          from,
          to);
      throw SmsException.of(
          "Time range must be positive (to - from > 0)",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    verifyRecordEntrySearchFields(searchKeyword, searchField);

    var searchOption = SmsRecordEntrySearchOption.builder()
        .from(inferredFrom)
        .to(inferredTo)
        .status(EnumUtils.getEnumIgnoreCase(SmsRecordEntryStatusType.class, status))
        .searchKeyword(searchKeyword)
        .searchField(EnumUtils.getEnumIgnoreCase(SmsRecordEntrySearchType.class, searchField))
        .smsTypes(smsTypes)
        .sendType(StringUtils.isBlank(sendType) ? null : SendType.of(sendType))
        .page(page)
        .size(size)
        .build();

    final var recordEntries = smsService.getRecordEntriesByProductId(
        productId,
        searchOption);

    return toRecordEntriesResponse(recordEntries);
  }

  public RecordEntryPageResponse getRecordEntryPageByApplicationId(
      final UUID applicationId,
      final Set<String> sectors,
      final String from,
      final String to,
      final String status,
      final String searchKeyword,
      final String searchField,
      final List<SmsType> smsTypes,
      final String sendType,
      final Integer page,
      final Integer size) {
    final var dateRange = DateUtils.getDefaultDateRange(from, to, 1L, ChronoUnit.DAYS);
    final var inferredFrom = dateRange.from();
    final var inferredTo = dateRange.to();
    if (!inferredTo.isAfter(inferredFrom)) {
      log.debug(
          "Time range is invalid; applicationId: {}, sectors: {}, from: {} to: {}",
          applicationId,
          sectors,
          from,
          to);
      throw SmsException.of(
          "Time range must be positive (to - from > 0)",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    verifyRecordEntrySearchFields(searchKeyword, searchField);

    var searchOption = SmsRecordEntrySearchOption.builder()
        .from(inferredFrom)
        .to(inferredTo)
        .status(EnumUtils.getEnumIgnoreCase(SmsRecordEntryStatusType.class, status))
        .searchKeyword(searchKeyword)
        .searchField(EnumUtils.getEnumIgnoreCase(SmsRecordEntrySearchType.class, searchField))
        .smsTypes(smsTypes)
        .sendType(StringUtils.isBlank(sendType) ? null : SendType.of(
            sendType))
        .page(page)
        .size(size)
        .build();

    final var recordEntries = smsService.getRecordEntriesByApplicationId(
        applicationId,
        searchOption);

    return toRecordEntriesResponse(recordEntries);
  }

  private void verifyRecordEntrySearchFields(
      final String searchKeyword,
      final String searchField) {
    if (StringUtils.isBlank(searchKeyword) && StringUtils.isBlank(searchField)) {
      return;
    }

    if ((StringUtils.isNotBlank(searchKeyword) && StringUtils.isBlank(searchField)) ||
        (StringUtils.isBlank(searchKeyword) && StringUtils.isNotBlank(searchField))) {
      throw SmsException.of(
          "If you use query target then we must also put query value",
          ErrorType.SMS_RECORD_SEARCH_FIELD_AND_KEYWORD_IS_NOT_EXISTS
      );
    }
  }

  public RecordsSingleSliceResponse getRecords(
      final UUID productId,
      final Set<String> sectors,
      final RecordsSmsRequest searchRequest) {
    final var inferredFrom = StringUtils.isBlank(searchRequest.from()) ?
        null :
        ZonedDateTime.parse(searchRequest.from());
    final var inferredTo = StringUtils.isBlank(searchRequest.to()) ?
        null :
        ZonedDateTime.parse(searchRequest.to());

    validateFromTo(inferredTo, inferredFrom);

    final var searchOption = SmsRecordSearchOptions.builder()
        .recordId(StringUtils.isNotBlank(searchRequest.recordId()) ?
            UUID.fromString(searchRequest.recordId()) : null)
        .recipient(searchRequest.recipient())
        .sender(searchRequest.sender())
        .optOutNumber(searchRequest.optOutNumber())
        .status(searchRequest.status())
        .templateId(StringUtils.isNotBlank(searchRequest.templateId()) ?
            UUID.fromString(searchRequest.templateId()) : null)
        .templateName(searchRequest.templateName())
        .smsType(searchRequest.smsTypes())
        .billingKey(searchRequest.billingKey())
        .recordNumber(searchRequest.recordNumber())
        .from(inferredFrom)
        .to(inferredTo)
        .page(searchRequest.page())
        .size(searchRequest.size())
        .build();

    final var records = smsService.getRecords(productId, sectors, searchOption);

    return RecordsSingleSliceResponse.builder()
        .records(records.map(CommunicationUtils::toSingleResponse).toList())
        .hasNext(records.hasNext())
        .hasPrevious(records.hasPrevious())
        .build();
  }

  public RecordPageResponse getRecords(
      final UUID applicationId,
      Set<String> sectors,
      final String entryId,
      final String from,
      final String to,
      final Integer page,
      final Integer size) {
    final var application = adminService.getSmsApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw SmsException.of(
          "Failed to load sms application; " + application,
          ErrorType.SMS_APPLICATION_LOAD_ERROR);
    }

    final var dateRange = DateUtils.getDefaultDateRange(from, to, 1L, ChronoUnit.DAYS);
    final var inferredFrom = dateRange.from();
    final var inferredTo = dateRange.to();

    if (!inferredTo.isAfter(inferredFrom)) {
      log.debug(
          "Time range is invalid; applicationId : {}, from: {} to: {}",
          applicationId,
          from,
          to);
      throw SmsException.of(
          "Time range must be positive (to - from > 0)",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    final var records = smsService.getRecords(
        applicationId,
        UUID.fromString(entryId),
        inferredFrom,
        inferredTo,
        page,
        size,
        "createdAt");

    return toRecordsResponse(records);
  }

  public RecordResponse getRecord(
      Set<String> sectors,
      UUID productId,
      String from,
      String to,
      RecordSmsRequest searchRequest) {
    final var inferredFrom = StringUtils.isBlank(from)
        ? null
        : ZonedDateTime.parse(from);
    final var inferredTo = StringUtils.isBlank(to)
        ? null
        : ZonedDateTime.parse(to);

    validateFromTo(inferredTo, inferredFrom);

    var searchOption = SingleRecordSearchOptions.builder()
        .recordId(StringUtils.isNotBlank(searchRequest.recordId()) ?
            UUID.fromString(searchRequest.recordId()) : null)
        .recordNumber(searchRequest.recordNumber())
        .from(inferredFrom)
        .to(inferredTo)
        .build();

    var record = smsService.getRecord(sectors, searchOption, productId);

    return toResponse(record);
  }

  public RecordStatsResponse getRecordStats(
      final UUID productId,
      final UUID recordEntryId) {
    final var recordStatList = smsService.getRecordStats(productId, recordEntryId);

    var result = RecordStatsResponse.builder().build();

    for (SmsRecordStats recordStats : recordStatList) {
      result = switch (recordStats.status()) {
        case REQUEST_ACCEPTED -> result.withRequestAcceptCount(recordStats.count());
        case REQUEST_SUBMITTING -> result.withRequestSubmittingCount(recordStats.count());
        case REQUEST_SUBMITTED -> result.withRequestSubmittedCount(recordStats.count());
        case REQUEST_FAILED -> result.withDeliveryFailureCount(recordStats.count());
        case DELIVERED -> result.withDeliveryCount(result.deliveryCount() + recordStats.count());
        case DELIVERY_FAILED -> result.withDeliveryFailureCount(recordStats.count());
        case DRY_RUN -> result.withDeliveryCount(result.deliveryCount() + recordStats.count());
        case REQUEST_CANCELED -> result.withCancelCount(recordStats.count());
      };
    }

    return result;
  }

  public WebhookEndpointResponse registerWebhookEndpoint(
      final UUID productId,
      final SmsWebhookEventType eventType,
      final String url) {
    final var endpoint = smsService.registerWebhookEndpoint(productId, eventType, url);

    return toResponse(endpoint);
  }

  public void deleteWebhookEndpoint(final UUID productId, final Integer endpointId) {
    smsService.deleteWebhookEndpoint(productId, endpointId);
  }

  public void enableWebhookEndpoint(final UUID productId, final Integer endpointId) {
    smsService.enableWebhookEndpoint(productId, endpointId);
  }

  public void disableWebhookEndpoint(final UUID productId, final Integer endpointId) {
    smsService.disableWebhookEndpoint(productId, endpointId);
  }

  public void validateWebhookEndpoint(
      final UUID productId,
      final SmsWebhookEventType eventType,
      final String url) {
    smsService.validateWebhookEndpoint(productId, eventType, url);
  }

  public List<WebhookEndpointResponse> getWebhookEndpoints(final UUID productId) {
    final var endpoints = smsService.getWebhookEndpoints(productId);

    return endpoints.stream().map(CommunicationUtils::toResponse).toList();
  }

  private void validateFromTo(
      ZonedDateTime inferredTo,
      ZonedDateTime inferredFrom) {
    if (inferredFrom == null && inferredTo == null) {
      return;
    }

    if (!inferredTo.isAfter(inferredFrom)) {
      log.debug(
          "Time range is invalid; from: {} to: {}",
          inferredFrom,
          inferredTo);
      throw SmsException.of(
          "Time range must be positive (to - from > 0)",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    final var betweenNow = Duration.between(ZonedDateTime.now(), inferredFrom);
    if (betweenNow.toDays() < -91) {
      log.debug(
          "Data before 90 days cannot be retrieved; from : {} to: {};",
          inferredFrom,
          inferredTo);
      throw SmsException.of(
          "Time range must be positive (to - from > 0)",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    final var betweenRange = Duration.between(inferredFrom, inferredTo);
    if (Math.abs(betweenRange.toDays()) > 31) {
      log.debug(
          "Time range must be within 30 days; from : {} to: {};",
          inferredFrom,
          inferredTo);
      throw SmsException.of(
          "Time range must be positive (to - from > 0)",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }
  }

  public SendSingleResponse retryFailedRecord(
      final UUID productId,
      final UUID recordEntryId,
      final Integer recordId,
      final ApplicationRegion region,
      final Set<String> sectors) {
    final var originalRecord = smsService.getRecord(recordEntryId, recordId, productId);
    if (originalRecord.status() != SmsRecordStatusType.DELIVERY_FAILED) {
      throw SmsException.of(
          "Failed to retry failed record; retry logic only can delivery failed status",
          ErrorType.SMS_RECORD_RETRY_STATUS_ERROR);
    }

    final var originalRecordEntry = smsService.getRecordEntry(originalRecord.entryId());

    if (originalRecordEntry.sendType() == SendType.PIPELINE) {
      throw SmsException.of(
          "Failed to retry failed record; record is a pipeline record",
          ErrorType.SMS_PIPELINE_RECORD_RETRY_ERROR);
    }

    final var application = adminService.getSmsApplication(originalRecord.applicationId());
    final var newRecordEntry = smsService.createRecordEntry(
        productId,
        application.applicationId(),
        SendType.SINGLE,
        originalRecordEntry.messageSizeLimitPolicy(),
        originalRecordEntry.senderNumber(),
        originalRecordEntry.templateId(),
        originalRecordEntry.templateName(),
        EnumUtils.getEnumIgnoreCase(SmsType.class, originalRecordEntry.type()),
        originalRecordEntry.deliveryType(),
        originalRecordEntry.optOutNumber(),
        originalRecordEntry.optOutType());

    final var record = smsService.sendSingleFailureMessage(
        application,
        newRecordEntry,
        originalRecord,
        region,
        sectors
    );

    return toResponse(newRecordEntry, record);
  }

  public AdvertisementSettingResponse enableAdvertisementSetting(final UUID productId) {
    final var advertisementSetting = smsService.enableAdvertisement(productId);

    return CommunicationUtils.toResponse(advertisementSetting);
  }

  public AdvertisementSettingResponse disableAdvertisementSetting(final UUID productId) {
    final var advertisementSetting = smsService.disableAdvertisement(productId);

    return CommunicationUtils.toResponse(advertisementSetting);
  }

  public AdvertisementOptOutSettingResponse registerAdvertisementOptOutSetting(
      final UUID productId,
      final Long advertisementSettingId,
      final String type,
      final String number) {
    final var advertisementOptOutSetting = smsService.addOptOutNumber(
        productId,
        advertisementSettingId,
        EnumUtils.getEnumIgnoreCase(SmsOptOutType.class, type),
        number);

    return CommunicationUtils.toResponse(advertisementOptOutSetting);
  }

  public void deleteAdvertisementOptOutSetting(
      final UUID productId,
      final Long advertisementSettingId) {
    smsService.removeOptOutNumber(productId, advertisementSettingId);
  }

  public AdvertisementSettingResponse getAdvertisementSetting(
      final UUID productId,
      final String type) {
    final var smsOptOutType = EnumUtils.getEnumIgnoreCase(SmsOptOutType.class, type, null);
    final var advertisementSetting = smsService.getAdvertisementSetting(productId, smsOptOutType);

    return CommunicationUtils.toResponse(advertisementSetting);
  }

  public OptOutedNumberSliceResponse getOptOutedNumbers(
      final UUID productId,
      final ApplicationRegion region,
      final Long optOutSettingId,
      final String optOutedNumber,
      final Integer page,
      final Integer size) {
    if (region != ApplicationRegion.KR) {
      throw SmsException.of(
          "SMS opt-outed number check API is only allowed in KR region",
          ErrorType.SMS_OPT_OUTED_NUMBER_ONLY_SUPPORTED_IN_KOREA);
    }
    final var optOutedNumbers = smsService.getOptOptedNumberSlice(
        productId,
        region,
        optOutSettingId,
        optOutedNumber,
        page,
        size);

    return OptOutedNumberSliceResponse.builder()
        .numbers(optOutedNumbers.map(optOutedNumberResult -> CommunicationUtils.toResponse(
            optOutSettingId,
            optOutedNumberResult)).toList())
        .hasNext(optOutedNumbers.hasNext())
        .hasPrevious(optOutedNumbers.hasPrevious())
        .build();
  }

  public void addOptOutedNumber(
      final UUID productId,
      final ApplicationRegion region,
      final Long optOutSettingId,
      final String optOutedNumber) {
    if (region != ApplicationRegion.KR) {
      throw SmsException.of(
          "SMS opt-outed number check API is only allowed in KR region",
          ErrorType.SMS_OPT_OUTED_NUMBER_ONLY_SUPPORTED_IN_KOREA);
    }
    smsService.addOptOutedNumber(productId, region, optOutSettingId, optOutedNumber);
  }

  public void removeOptOutedNumber(
      final UUID productId,
      final ApplicationRegion region,
      final Long optOutSettingId,
      final String optOutedNumber) {
    if (region != ApplicationRegion.KR) {
      throw SmsException.of(
          "SMS opt-outed number check API is only allowed in KR region",
          ErrorType.SMS_OPT_OUTED_NUMBER_ONLY_SUPPORTED_IN_KOREA);
    }
    smsService.removeOptOutedNumber(productId, region, optOutSettingId, optOutedNumber);
  }

  public void downloadSampleExcel(final SampleExcelRequest body, final HttpServletResponse response) {
    try {
      List<String> parameterKeys = body != null ? body.parameterKeys() : Collections.emptyList();

      TemplateUtils.downloadSampleExcel(NotificationType.SMS, parameterKeys, response);
    } catch (IOException e) {
      throw SmsException.of(ErrorType.FILE_IO_ERROR.getMessage(), ErrorType.FILE_IO_ERROR, e);
    }
  }
}
