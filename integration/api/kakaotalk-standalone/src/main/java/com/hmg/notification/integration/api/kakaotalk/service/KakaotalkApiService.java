package com.hmg.notification.integration.api.kakaotalk.service;

import static com.hmg.notification.integration.api.kakaotalk.service.CommunicationUtils.toResponse;

import com.hmg.notification.backends.admin.AdminService;
import com.hmg.notification.backends.kakaotalk.KakaotalkService;
import com.hmg.notification.backends.kakaotalk.model.nhn.template.TemplateCategory;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.constant.TemplateKey;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkRecordStatusType;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkWebhookEventType;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.TemplateRegistrationStatus;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.KakaotalkException;
import com.hmg.notification.base.common.record.KakaotalkRecordSearchOptions;
import com.hmg.notification.base.common.record.SingleRecordSearchOptions;
import com.hmg.notification.base.common.utils.DateUtils;
import com.hmg.notification.base.domain.admin.resource.sector.ResourceSectorService;
import com.hmg.notification.infra.datasource.redis.SimpleCacheRepository;
import com.hmg.notification.integration.api.kakaotalk.model.communication.record.RecordEntryPageResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.record.RecordPageResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.record.RecordResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.record.RecordsKakaotalkRequest;
import com.hmg.notification.integration.api.kakaotalk.model.communication.record.RecordsSingleSliceResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.send.SendSingleResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.sender.SenderResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.template.RegisterTemplateRequest;
import com.hmg.notification.integration.api.kakaotalk.model.communication.template.TemplateImageResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.template.TemplateResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.webhook.WebhookEndpointResponse;
import io.micrometer.common.util.StringUtils;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
public class KakaotalkApiService {

  private final AdminService adminService;
  private final KakaotalkService kakaotalkService;
  private final ResourceSectorService resourceSectorService;
  private final SimpleCacheRepository cacheRepository;
  private final ExecutorService executorService;

  public KakaotalkApiService(
      @NonNull AdminService adminService,
      @NonNull KakaotalkService kakaotalkService,
      @NonNull final ResourceSectorService resourceSectorService,
      @NonNull final SimpleCacheRepository cacheRepository,
      @NonNull @Qualifier("templateStatusUpdateThreadPool") ExecutorService executorService) {
    this.adminService = adminService;
    this.kakaotalkService = kakaotalkService;
    this.resourceSectorService = resourceSectorService;
    this.cacheRepository = cacheRepository;
    this.executorService = executorService;
  }

  @Transactional
  public TemplateResponse registerTemplate(
      final UUID applicationId,
      final Set<String> sectors,
      final RegisterTemplateRequest request) {
    var application = adminService.getKakaotalkApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw AdminException.of(
          "Failed to load kakaotalk application; " + application,
          ErrorType.KAKAOTALK_APPLICATION_LOAD_ERROR);
    }

    request.validate();

    var template = kakaotalkService.createTemplate(
        request.toCreateTemplateDto(
            application.productId(),
            application.applicationId(),
            application.channelId()),
        request.toCreateButtonDtos(),
        request.toCreateRepresentLinkDto());

    resourceSectorService.replaceAll(template.toResource(), sectors);

    var senderKey = application.channelSenderKey();
    var registerTemplateRequest = request.toRegisterDto();
    kakaotalkService.registerTemplate(senderKey, registerTemplateRequest);

    var key = TemplateKey.getTemplateKey(
        NotificationType.KAKAOTALK,
        template.productId().toString(),
        template.templateId().toString());
    cacheRepository.save(key, template);
    return toResponse(template);
  }

  public List<TemplateResponse> getTemplates(final UUID productId, final Set<String> sectors) {
    var templates = kakaotalkService.getTemplates(productId, sectors);

    return templates.stream().map(template -> {
      if (isChangeableStatus(template.registrationStatus())) {
        updateTemplateRegistrationStatus(
            template.applicationId(),
            template.templateId(),
            template.templateCode(),
            sectors);
      }

      return CommunicationUtils.toResponse(template);
    }).toList();
  }

  /*
    TODO: Change updating template status by webhook
   */
  private CompletableFuture<Void> updateTemplateRegistrationStatus(
      final UUID applicationId,
      final UUID templateId,
      final String templateCode,
      final Set<String> sectors) {
    return CompletableFuture.runAsync(
        () -> {
          var application = adminService.getKakaotalkApplication(applicationId);

          if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
            throw AdminException.of(
                "Failed to load kakaotalk application; " + application,
                ErrorType.KAKAOTALK_APPLICATION_LOAD_ERROR);
          }

          var nhnTemplateDetail = kakaotalkService.getTemplateFromVendor(
              application.channelSenderKey(),
              templateCode);
          kakaotalkService.updateTemplateRegistrationStatus(
              application.productId(),
              templateId,
              TemplateRegistrationStatus.convert(nhnTemplateDetail.status()),
              nhnTemplateDetail.templateContent());
        }, executorService);
  }

  private boolean isChangeableStatus(TemplateRegistrationStatus registrationStatus) {
    return registrationStatus == TemplateRegistrationStatus.REQUESTED
        || registrationStatus == TemplateRegistrationStatus.UNDER_INSPECTION;
  }

  public List<TemplateCategory> getTemplateCategories() {
    return kakaotalkService.getTemplateCategories();
  }

  public TemplateResponse getTemplate(
      final UUID productId,
      final Set<String> sectors,
      final String templateId) {
    var template = kakaotalkService.getTemplate(productId, sectors, UUID.fromString(templateId));

    if (BooleanUtils.isFalse(template.enabled())) {
      throw KakaotalkException.of(ErrorType.KAKAOTALK_TEMPLATE_DOES_NOT_EXIST.getMessage(), ErrorType.KAKAOTALK_TEMPLATE_DOES_NOT_EXIST);
    }

    if (isChangeableStatus(template.registrationStatus())) {
      updateTemplateRegistrationStatus(
          template.applicationId(),
          template.templateId(),
          template.templateCode(),
          sectors)
          .join();
      template = kakaotalkService.getTemplate(productId, sectors, UUID.fromString(templateId));
    }

    if (template.registrationStatus() == TemplateRegistrationStatus.REJECTED) {
      var application = adminService.getKakaotalkApplication(template.applicationId());

      if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
        throw AdminException.of(
            "Failed to load kakaotalk application; " + application,
            ErrorType.KAKAOTALK_APPLICATION_LOAD_ERROR);
      }

      var nhnTemplateDetail = kakaotalkService.getTemplateFromVendor(
          application.channelSenderKey(),
          template.templateCode());

      return toResponse(template, nhnTemplateDetail.comments());
    }

    return toResponse(template);
  }

  public void deleteTemplate(
      final UUID productId,
      final Set<String> sectors,
      final String templateId) {
    var template = kakaotalkService.getTemplate(productId, sectors, UUID.fromString(templateId));

    var application = adminService.getKakaotalkApplication(template.applicationId());

    kakaotalkService.deleteTemplate(productId, application.channelSenderKey(), UUID.fromString(templateId));

    resourceSectorService.disable(productId, ApplicationType.KAKAOTALK, SectoredResourceType.TEMPLATE, UUID.fromString(templateId));
  }

  public SendSingleResponse sendSingle(
      final UUID productId,
      final UUID applicationId,
      final Set<String> sectors,
      final String receiverNumber,
      final String billingKey,
      final String templateId,
      final Map<String, String> parameters) {
    var application = adminService.getKakaotalkApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw AdminException.of(
          "Failed to load kakaotalk application; " + application,
          ErrorType.KAKAOTALK_APPLICATION_LOAD_ERROR);
    }

    adminService.validateBillingKey(application.productId(), billingKey);

    var recordEntry = kakaotalkService.createRecordEntry(
        application.applicationId(),
        productId,
        SendType.SINGLE);
    var record = kakaotalkService.send(
        application.applicationId(),
        productId,
        application.channelSenderKey(),
        recordEntry,
        receiverNumber,
        billingKey,
        UUID.fromString(templateId),
        parameters,
        sectors);
    return toResponse(recordEntry, record);
  }

  public RecordEntryPageResponse getRecordEntryPage(
      final UUID applicationId,
      final Set<String> sectors,
      final String from,
      final String to,
      final Integer page,
      final Integer size) {
    var application = adminService.getKakaotalkApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw AdminException.of(
          "Failed to load kakaotalk application; " + application,
          ErrorType.KAKAOTALK_APPLICATION_LOAD_ERROR);
    }

    final var dateRange = DateUtils.getDefaultDateRange(from, to, 1L, ChronoUnit.DAYS);
    final var inferredFrom = dateRange.from();
    final var inferredTo = dateRange.to();
    if (!inferredTo.isAfter(inferredFrom)) {
      log.debug(
          "Time range is invalid; applicationId: {}, from: {} to: {}",
          application.applicationId(),
          from,
          to);
      throw KakaotalkException.of(
          "Time range must be positive (to - from > 0)",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    var recordEntries =
        kakaotalkService.getRecordEntries(application.applicationId(), inferredFrom, inferredTo,
            page, size, "createdAt");
    return RecordEntryPageResponse.of(
        recordEntries.get()
            .map(CommunicationUtils::toResponse)
            .toList(),
        page,
        size,
        recordEntries.hasNext(),
        recordEntries.hasPrevious()
    );
  }

  public RecordPageResponse getRecordPage(
      final UUID applicationId,
      final Set<String> sectors,
      final String recordEntryId,
      final String from,
      final String to,
      final Integer page,
      final Integer size) {
    final var inferredFrom = StringUtils.isBlank(from)
        ? null
        : ZonedDateTime.parse(from);
    final var inferredTo = StringUtils.isBlank(to)
        ? null
        : ZonedDateTime.parse(to);
    if (!inferredTo.isAfter(inferredFrom)) {
      log.debug("Time range is invalid; applicationId: {}, from: {} to: {}",
          applicationId, from, to);
      throw KakaotalkException.of("Time range must be positive (to - from > 0)",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    var application = adminService.getKakaotalkApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw AdminException.of(
          "Failed to load kakaotalk application; " + application,
          ErrorType.KAKAOTALK_APPLICATION_LOAD_ERROR);
    }

    var records = kakaotalkService.getRecords(
        application.applicationId(),
        UUID.fromString(recordEntryId),
        inferredFrom,
        inferredTo,
        page,
        size);
    return RecordPageResponse.of(
        records.get().map(CommunicationUtils::toResponse).toList(),
        page,
        size,
        records.hasNext(),
        records.hasPrevious());
  }

  public RecordResponse getRecord(
      final Set<String> sectors,
      final UUID productId,
      final UUID recordEntryId,
      final Integer recordNumber,
      final String from,
      final String to) {
    final var dateRange = DateUtils.getDefaultDateRange(from, to, 1L, ChronoUnit.DAYS);
    final var inferredFrom = dateRange.from();
    final var inferredTo = dateRange.to();
    if (!inferredTo.isAfter(inferredFrom)) {
      log.debug("Time range is invalid; from: {} to: {}", from, to);
      throw KakaotalkException.of("Time range must be positive (to - from > 0)",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    var searchOption = SingleRecordSearchOptions.builder()
        .recordId(recordEntryId)
        .recordNumber(recordNumber)
        .from(inferredFrom)
        .to(inferredTo)
        .build();

    var record = kakaotalkService.getRecord(sectors, searchOption, productId);

    return toResponse(record);
  }

  public RecordsSingleSliceResponse getRecords(
      UUID productId,
      Set<String> sectors,
      RecordsKakaotalkRequest searchRequest) {
    final var inferredFrom = StringUtils.isBlank(searchRequest.from()) ?
        null :
        ZonedDateTime.parse(searchRequest.from());
    final var inferredTo = StringUtils.isBlank(searchRequest.to()) ?
        null :
        ZonedDateTime.parse(searchRequest.to());

    var searchOption = KakaotalkRecordSearchOptions.builder()
        .recordId(searchRequest.recordId() != null ? UUID.fromString(searchRequest.recordId()) : null)
        .recipient(searchRequest.recipient())
        .sender(searchRequest.sender())
        .templateId(searchRequest.templateId() != null ? UUID.fromString(searchRequest.templateId()) : null)
        .templateName(searchRequest.templateName())
        .status(searchRequest.status())
        .from(inferredFrom)
        .to(inferredTo)
        .page(searchRequest.page())
        .size(searchRequest.size())
        .build();

    validateFromTo(productId, searchRequest, inferredTo, inferredFrom);

    var records = kakaotalkService.getRecords(productId, sectors, searchOption);

    return RecordsSingleSliceResponse.builder()
        .records(records.map(CommunicationUtils::toSingleResponse).toList())
        .hasNext(records.hasNext())
        .hasPrevious(records.hasPrevious())
        .build();
  }

  public WebhookEndpointResponse registerWebhookEndpoint(final UUID productId,
      final KakaotalkWebhookEventType eventType, final String url) {
    final var endpoint = kakaotalkService.registerWebhookEndpoint(productId, eventType, url);

    return toResponse(endpoint);
  }

  public void deleteWebhookEndpoint(final UUID productId, final Integer endpointId) {
    kakaotalkService.deleteWebhookEndpoint(productId, endpointId);
  }

  public void enableWebhookEndpoint(final UUID productId, final Integer endpointId) {
    kakaotalkService.enableWebhookEndpoint(productId, endpointId);
  }

  public void disableWebhookEndpoint(final UUID productId, final Integer endpointId) {
    kakaotalkService.disableWebhookEndpoint(productId, endpointId);
  }

  public void validateWebhookEndpoint(final UUID productId,
      final KakaotalkWebhookEventType eventType, final String url) {
    kakaotalkService.validateWebhookEndpoint(productId, eventType, url);
  }

  public List<WebhookEndpointResponse> getWebhookEndpoints(final UUID productId) {
    final var endpoints = kakaotalkService.getWebhookEndpoints(productId);

    return endpoints.stream().map(CommunicationUtils::toResponse).toList();
  }

  private void validateFromTo(
      final UUID productId,
      final RecordsKakaotalkRequest searchRequest,
      final ZonedDateTime inferredTo,
      final ZonedDateTime inferredFrom) {
    if (inferredFrom == null && inferredTo == null) {
      return;
    }

    if (!inferredTo.isAfter(inferredFrom)) {
      log.debug(
          "Time range is invalid; productId: {}, from: {} to: {}",
          productId,
          searchRequest.from(),
          searchRequest.to());
      throw KakaotalkException.of("Time range must be positive (to - from > 0)",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    var betweenNow = Duration.between(ZonedDateTime.now(), inferredFrom);
    if (betweenNow.toDays() < -91) {
      log.debug("Data before 90 days cannot be retrieved; productId:{} from : {} to: {};",
          productId, searchRequest.from(), searchRequest.to());
      throw KakaotalkException.of("Time range must be positive (to - from > 0)",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    var betweenRange = Duration.between(inferredFrom, inferredTo);
    if (Math.abs(betweenRange.toDays()) > 31) {
      log.debug("Time range must be within 30 days; productId: {} from : {} to: {};", productId,
          searchRequest.from(), searchRequest.to());
      throw KakaotalkException.of("Time range must be positive (to - from > 0)",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }
  }

  public List<SenderResponse> getSenders(
      final UUID productId,
      final Set<String> sectors,
      final ApplicationRegion region) {
    return Streams.of(adminService.getKakaotalkApplications(productId, region))
        .filter(application -> PredefinedSector.isApproved(application.sectors(), sectors))
        .map(CommunicationUtils::toResponse)
        .toList();
  }

  public SendSingleResponse retryFailedRecord(
      final UUID productId,
      final UUID entryId,
      final Integer recordId,
      final ApplicationRegion region,
      final Set<String> sectors) {
    final var now = ZonedDateTime.now();

    final var originalRecord = kakaotalkService.getRecord(productId, entryId, recordId);
    if (originalRecord.status() != KakaotalkRecordStatusType.DELIVERY_FAILED) {
      throw KakaotalkException.of(
          "Failed to retry failed record; retry logic only can delivery failed status",
          ErrorType.KAKAOTALK_RECORD_RETRY_STATUS_ERROR
      );
    }

    final var originalRecordEntry = kakaotalkService.getRecordEntry(
        originalRecord.applicationId(), entryId, now.minusMonths(1), now);

    if (originalRecordEntry.sendType() == SendType.PIPELINE) {
      throw KakaotalkException.of(

          "Failed to retry failed record; record is a pipeline record",
          ErrorType.KAKAOTALK_PIPELINE_RECORD_RETRY_ERROR
      );
    }

    final var application = adminService.getKakaotalkApplication(originalRecord.applicationId());
    final var newRecordEntry = kakaotalkService.createRecordEntry(application.applicationId(), productId, SendType.SINGLE);

    final var record = kakaotalkService.sendSingleFailureMessage(
        application,
        newRecordEntry,
        originalRecord,
        region,
        sectors
    );

    return toResponse(newRecordEntry, record);
  }

  public TemplateImageResponse uploadTemplateImage(MultipartFile file) {
    var imageUrl = kakaotalkService.uploadTemplateImage(file);

    return TemplateImageResponse.builder()
        .imageUrl(imageUrl)
        .build();
  }

}
