package com.hmg.notification.integration.api.email.service;

import static com.hmg.notification.base.common.utils.LambdaUtils.predicate;
import static com.hmg.notification.base.common.utils.LambdaUtils.toMap;
import static com.hmg.notification.integration.api.email.service.CommunicationUtils.toResponse;

import com.hmg.notification.backends.admin.AdminService;
import com.hmg.notification.backends.email.EmailService;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailDeliveryType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordEntrySearchType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordEntryStatusType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailWebhookEventType;
import com.hmg.notification.base.common.dto.email.model.record.EmailRecordResult;
import com.hmg.notification.base.common.dto.email.model.send.EmailSendSingleTarget;
import com.hmg.notification.base.common.dto.email.model.template.EmailPayloadAttachment;
import com.hmg.notification.base.common.dto.email.model.template.EmailPayloadAttachmentResult;
import com.hmg.notification.base.common.dto.webhook.enumerate.AwsSesNotificationType;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.EmailException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.record.EmailRecordEntrySearchOption;
import com.hmg.notification.base.common.record.EmailRecordSearchOptions;
import com.hmg.notification.base.common.record.SingleRecordSearchOptions;
import com.hmg.notification.base.common.utils.DateUtils;
import com.hmg.notification.base.common.utils.LambdaUtils;
import com.hmg.notification.base.common.utils.TemplateUtils;
import com.hmg.notification.base.domain.email.template.EmailTemplateService;
import com.hmg.notification.base.domain.email.template.model.dto.EmailTemplateEntryPayloadsDetailDto;
import com.hmg.notification.infra.datasource.redis.SimpleCacheRepository;
import com.hmg.notification.integration.api.email.model.communication.attachment.AttachmentWithIdResponse;
import com.hmg.notification.integration.api.email.model.communication.record.RecordEmailRequest;
import com.hmg.notification.integration.api.email.model.communication.record.RecordEntryPageResponse;
import com.hmg.notification.integration.api.email.model.communication.record.RecordPageResponse;
import com.hmg.notification.integration.api.email.model.communication.record.RecordResponse;
import com.hmg.notification.integration.api.email.model.communication.record.RecordStatsResponse;
import com.hmg.notification.integration.api.email.model.communication.record.RecordsEmailRequest;
import com.hmg.notification.integration.api.email.model.communication.record.RecordsSingleSliceResponse;
import com.hmg.notification.integration.api.email.model.communication.send.SampleExcelRequest;
import com.hmg.notification.integration.api.email.model.communication.send.SyncSendMultipleResponse;
import com.hmg.notification.integration.api.email.model.communication.send.SyncSendSingleResponse;
import com.hmg.notification.integration.api.email.model.communication.sender.SenderResponse;
import com.hmg.notification.integration.api.email.model.communication.template.TemplateResponse;
import com.hmg.notification.integration.api.email.model.communication.webhook.WebhookEndpointResponse;
import io.micrometer.common.util.StringUtils;
import jakarta.annotation.Nullable;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
public class EmailApiService {

  private final AdminService adminService;
  private final EmailService emailService;
  private final SimpleCacheRepository cacheRepository;

  public EmailApiService(
      @NonNull final AdminService adminService,
      @NonNull final EmailService emailService,
      @NonNull final SimpleCacheRepository cacheRepository) {
    this.adminService = adminService;
    this.emailService = emailService;
    this.cacheRepository = cacheRepository;
  }

  public List<SenderResponse> getSenders(
      final UUID productId,
      final ApplicationRegion region,
      final Set<String> sectors) {
    return adminService.getEmailApplications(productId, region)
        .stream()
        .filter(application -> PredefinedSector.isApproved(application.sectors(), sectors))
        .map(CommunicationUtils::toResponse)
        .toList();
  }

  @Transactional
  public TemplateResponse registerTemplate(
      final UUID productId,
      final Set<String> sectors,
      final String name,
      final String description,
      final String deliveryType,
      final String subject,
      final String text,
      final String html,
      @Nullable final List<MultipartFile> contents,
      @Nullable final List<MultipartFile> attachments) {
    final var templateEntry = emailService.createTemplateEntry(
        productId,
        sectors,
        name,
        description);

    final var templatePayload = emailService.updateTemplatePayload(
        productId,
        templateEntry.entryId(),
        EnumUtils.getEnumIgnoreCase(EmailDeliveryType.class, deliveryType),
        subject,
        text,
        html);

    final var attachmentIds = Streams.of(attachments)
        .map(attachment -> emailService.uploadTemplateAttachment(productId, attachment))
        .map(EmailPayloadAttachment::attachmentId)
        .collect(Collectors.toSet());
    List<? extends EmailPayloadAttachmentResult> payloadAttachments = List.of();
    if (CollectionUtils.isNotEmpty(attachmentIds)) {
      payloadAttachments = emailService.updatePayloadAttachmentMapping(
          productId,
          templateEntry.entryId(),
          templatePayload.payloadId(),
          attachmentIds);
    }
    final var contentIds = Streams.of(contents)
        .map(content -> emailService.uploadTemplateContent(productId, content))
        .map(EmailPayloadAttachment::attachmentId)
        .collect(Collectors.toSet());
    List<? extends EmailPayloadAttachmentResult> payloadContents = List.of();
    if (CollectionUtils.isNotEmpty(contentIds)) {
      payloadContents = emailService.updatePayloadAttachmentMapping(
          productId,
          templateEntry.entryId(),
          templatePayload.payloadId(),
          contentIds);
    }

    final var templatePayloadWithAttachment = templatePayload.withAttachments(payloadAttachments)
        .withContents(payloadContents);
    final var template = EmailTemplateEntryPayloadsDetailDto.of(
        templateEntry,
        List.of(templatePayloadWithAttachment));

    emailService.refreshTemplateCache(templatePayload.productId(), templatePayload.entryId());

    return toResponse(templateEntry, templatePayload, payloadAttachments);
  }

  @Transactional
  public TemplateResponse updateTemplate(
      final UUID productId,
      final Set<String> sectors,
      final UUID templateEntryId,
      final Boolean renewAllContents,
      final Boolean renewAllAttachments,
      final String name,
      final String description,
      final String deliveryType,
      final String subject,
      final String text,
      final String html,
      @Nullable final List<MultipartFile> contents,
      @Nullable final List<MultipartFile> attachments) {
    final var templateEntry = emailService.getTemplateEntry(productId, templateEntryId);

    final var updatedTemplateEntry = emailService.updateTemplateEntryMeta(
        productId,
        templateEntryId,
        name,
        description,
        sectors);

    final var templatePayload = emailService.updateTemplatePayload(
        productId,
        updatedTemplateEntry.entryId(),
        EnumUtils.getEnumIgnoreCase(EmailDeliveryType.class, deliveryType),
        subject,
        text,
        html);
    List<? extends EmailPayloadAttachmentResult> payloadAttachments = List.of();
    if (renewAllAttachments) {
      emailService.unmapAllPayloadAttachments(
          productId,
          templateEntry.entryId(),
          false);
      final var attachmentIds = Streams.of(attachments)
          .map(attachment -> emailService.uploadTemplateAttachment(
              productId,
              attachment))
          .map(EmailPayloadAttachment::attachmentId)
          .collect(Collectors.toSet());
      if (CollectionUtils.isNotEmpty(attachmentIds)) {
        payloadAttachments = emailService.updatePayloadAttachmentMapping(
            productId,
            updatedTemplateEntry.entryId(),
            templatePayload.payloadId(),
            attachmentIds);
      }
    } else {
      payloadAttachments = emailService.remapPayloadAttachmentMapping(
          productId,
          templatePayload.entryId(),
          templatePayload.payloadId(),
          false);
    }

    List<? extends EmailPayloadAttachmentResult> payloadContents = List.of();
    if (renewAllContents) {
      emailService.unmapAllPayloadAttachments(
          productId,
          updatedTemplateEntry.entryId(),
          true);
      final var contentIds = Streams.of(contents)
          .map(content -> emailService.uploadTemplateContent(
              productId,
              content))
          .map(EmailPayloadAttachment::attachmentId)
          .collect(Collectors.toSet());
      if (CollectionUtils.isNotEmpty(contentIds)) {
        payloadContents = emailService.updatePayloadAttachmentMapping(
            productId,
            updatedTemplateEntry.entryId(),
            templatePayload.payloadId(),
            contentIds);
      }
    } else {
      payloadContents = emailService.remapPayloadAttachmentMapping(
          productId,
          templatePayload.entryId(),
          templatePayload.payloadId(),
          false);
    }

    final var templatePayloadWithAttachment = templatePayload.withAttachments(payloadAttachments)
        .withContents(payloadContents);
    final var template = EmailTemplateEntryPayloadsDetailDto.of(
        updatedTemplateEntry,
        List.of(templatePayloadWithAttachment));

    emailService.refreshTemplateCache(template.productId(), template.entryId());

    return toResponse(templateEntry, templatePayload, payloadAttachments);
  }

  @Transactional
  public TemplateResponse registerTemplate(
      final UUID productId,
      final Set<String> sectors,
      final String name,
      final String description,
      final String deliveryType,
      final String subject,
      final String text,
      final String html,
      final List<Integer> attachmentIds) {
    final var templateEntry = emailService.createTemplateEntry(
        productId,
        sectors,
        name,
        description);

    final var templatePayload = emailService.updateTemplatePayload(
        productId,
        templateEntry.entryId(),
        EnumUtils.getEnumIgnoreCase(EmailDeliveryType.class, deliveryType),
        subject,
        text,
        html);

    final var attachments = CollectionUtils.isEmpty(attachmentIds) ?
        null :
        emailService.updatePayloadAttachmentMapping(
            productId,
            templatePayload.entryId(),
            templatePayload.payloadId(),
            Set.copyOf(attachmentIds));

    emailService.refreshTemplateCache(templatePayload.productId(), templatePayload.entryId());

    return toResponse(templateEntry, templatePayload, attachments);
  }

  public List<TemplateResponse> getTemplates(final UUID productId, final Set<String> sectors) {
    final var templates = emailService.getTemplates(productId);

    return templates.stream()
        .filter(template -> PredefinedSector.isApproved(template.sectors(), sectors))
        .map(CommunicationUtils::toResponse)
        .toList();
  }

  public TemplateResponse getTemplate(
      final UUID productId,
      final Set<String> sectors,
      final String entryId) {
    var template = emailService.getTemplateEntryWithPayloads(
        productId,
        UUID.fromString(entryId));

    if (!PredefinedSector.isApproved(template.sectors(), sectors)) {
      throw EmailException.of(
          "Failed to load email template entry with payload; " + productId + ", " + entryId + ", "
              + sectors, ErrorType.EMAIL_TEMPLATES_LOAD_ERROR);
    }

    return toResponse(template);
  }

  public AttachmentWithIdResponse uploadTemplateAttachment(
      final UUID productId,
      MultipartFile file) {
    final var result = emailService.uploadTemplateAttachment(productId, file);

    return toResponse(result);
  }

  @Transactional
  public TemplateResponse updateTemplate(
      final UUID productId,
      final Set<String> sectors,
      final String templateId,
      final String name,
      final String description,
      final String deliveryType,
      final String subject,
      final String text,
      final String html,
      final List<Integer> attachmentIds) {
    var templateEntry = emailService.updateTemplateEntryMeta(
        productId,
        UUID.fromString(templateId),
        name,
        description,
        sectors);

    var templatePayload = emailService.updateTemplatePayload(
        productId,
        UUID.fromString(templateId),
        EnumUtils.getEnumIgnoreCase(EmailDeliveryType.class, deliveryType),
        subject,
        text,
        html);

    final var attachments = CollectionUtils.isEmpty(attachmentIds) ?
        null :
        emailService.updatePayloadAttachmentMapping(
            productId,
            templatePayload.entryId(),
            templatePayload.payloadId(),
            Set.copyOf(attachmentIds));

    emailService.refreshTemplateCache(templatePayload.productId(), templatePayload.entryId());

    return toResponse(templateEntry, templatePayload, attachments);
  }

  @Transactional
  public void deleteTemplate(
      final UUID productId,
      final Set<String> sectors,
      final List<String> templateIds) {
    templateIds.forEach(templateId -> {
      emailService.archiveTemplatePayload(productId, UUID.fromString(templateId));
      emailService.deleteTemplateEntry(productId, UUID.fromString(templateId));
    });
    emailService.disableTemplateCache(productId, templateIds);
  }

  public SyncSendSingleResponse sendSingle(
      final UUID productId,
      final UUID applicationId,
      final Set<String> sectors,
      final String templateId,
      final EmailSendSingleTarget target) {
    var application = adminService.getEmailApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw AdminException.of(
          "Failed to load email application; " + application,
          ErrorType.EMAIL_APPLICATION_LOAD_ERROR);
    }

    var template = emailService.getTemplateEntryWithPayloads(
        productId,
        UUID.fromString(templateId));

    if (!PredefinedSector.isApproved(template.sectors(), sectors)) {
      throw EmailException.of(
          "Failed to load email template entry with payload; " + productId + ", " + templateId +
              ", "
              + sectors, ErrorType.EMAIL_TEMPLATES_LOAD_ERROR);
    }

    var payload = template.payloads()
        .get(EmailTemplateService.DEFAULT_LOCALE);   // TODO template internationalization

    var fromEmail = application.fromEmail();
    var fromName = application.fromName();

    if (BooleanUtils.isTrue(application.isDomainOnly())) {
      var localPart = adminService.getEmailLocalPart(applicationId, target.localPart());
      fromEmail = localPart.localPart() + '@' + application.fromEmail();
      fromName = localPart.fromName();
    }

    var recordEntry = emailService.createRecordEntry(
        productId,
        applicationId,
        fromEmail,
        template.entryId(),
        template.name(),
        SendType.SINGLE);

    var record = emailService.send(
        productId,
        application,
        recordEntry,
        target.email(),
        target.name(),
        fromEmail,
        fromName,
        payload,
        template.name(),
        target.parameters());

    return toResponse(recordEntry, record);
  }

  public SyncSendSingleResponse sendSingle(
      final UUID productId,
      final UUID applicationId,
      final Set<String> sectors,
      final String templateId,
      final EmailSendSingleTarget target,
      final List<MultipartFile> contents,
      final List<MultipartFile> attachments) {
    var application = adminService.getEmailApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw AdminException.of(
          "Failed to load email application; " + application,
          ErrorType.EMAIL_APPLICATION_LOAD_ERROR);
    }

    var template = emailService.getTemplateEntryWithPayloads(
        productId,
        UUID.fromString(templateId));

    if (!PredefinedSector.isApproved(template.sectors(), sectors)) {
      throw EmailException.of(
          "Failed to load email template entry with payload; " + productId + ", " + templateId +
              ", "
              + sectors, ErrorType.EMAIL_TEMPLATES_LOAD_ERROR);
    }

    var payload = template.payloads()
        .get(EmailTemplateService.DEFAULT_LOCALE);   // TODO template internationalization

    var fromEmail = application.fromEmail();
    var fromName = application.fromName();

    if (BooleanUtils.isTrue(application.isDomainOnly())) {
      var localPart = adminService.getEmailLocalPart(applicationId, target.localPart());
      fromEmail = localPart.localPart() + '@' + application.fromEmail();
      fromName = localPart.fromName();
    }

    var recordEntry = emailService.createRecordEntry(
        productId,
        applicationId,
        fromEmail,
        template.entryId(),
        template.name(),
        SendType.SINGLE);

    var record = emailService.send(
        productId,
        application,
        recordEntry,
        target.email(),
        target.name(),
        fromEmail,
        fromName,
        payload,
        template.name(),
        Streams.of(target.parameters())
            .flatMap(map -> map.entrySet().stream())
            .map(LambdaUtils::tuples)
            .filter(predicate((key, value) -> value != null))
            .collect(toMap()),
        contents,
        attachments);

    return toResponse(recordEntry, record);
  }

  public SyncSendMultipleResponse sendMultiple(
      final UUID productId,
      final UUID applicationId,
      final Set<String> sectors,
      final String templateId,
      final List<EmailSendSingleTarget> targets) {
    var application = adminService.getEmailApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw AdminException.of(
          "Failed to load email application; " + application,
          ErrorType.EMAIL_APPLICATION_LOAD_ERROR);
    }

    var template = emailService.getTemplateEntryWithPayloads(
        productId,
        UUID.fromString(templateId));

    if (!PredefinedSector.isApproved(template.sectors(), sectors)) {
      throw EmailException.of(
          "Failed to load email template entry with payload; " + productId + ", " + templateId +
              ", "
              + sectors, ErrorType.EMAIL_TEMPLATES_LOAD_ERROR);
    }

    var payload = template.payloads()
        .get(EmailTemplateService.DEFAULT_LOCALE);   // TODO template internationalization

    var fromEmail = application.fromEmail();
    var fromName = application.fromName();

    if (BooleanUtils.isTrue(application.isDomainOnly())) {
      throw EmailException.of("Application which use local-part feature can't use multiple send API",
          ErrorType.EMAIL_APPLICATIONS_LOCAL_PART_SEND_MULTIPLE_EMAIL_ERROR
      );
    }

    var recordEntry = emailService.createRecordEntry(
        productId,
        applicationId,
        fromEmail,
        template.entryId(),
        template.name(),
        SendType.MULTIPLE);

    var records = new ArrayList<EmailRecordResult>();
    for (var target : targets) {
      var record = emailService.send(
          productId,
          application,
          recordEntry,
          target.email(),
          target.name(),
          fromEmail,
          fromName,
          payload,
          template.name(),
          target.parameters());

      records.add(record);
    }

    return toResponse(recordEntry, records);
  }

  public SyncSendMultipleResponse sendRetryWithSameMessageId(
      final UUID productId,
      final UUID applicationId,
      final String recordId,
      final String from,
      final String to,
      final Integer page,
      final Integer size) {
    final var inferredFrom = StringUtils.isBlank(from) ?
        ZonedDateTime.now().minusDays(1L) :
        ZonedDateTime.parse(from);
    final var inferredTo = StringUtils.isBlank(to) ?
        ZonedDateTime.now() :
        ZonedDateTime.parse(to);

    if (!inferredTo.isAfter(inferredFrom)) {
      log.debug("Time range is invalid; productId: {}, from: {} to: {}", productId, from, to);
      throw EmailException.of(
          "Time range must be positive (to - from > 0)",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    var application = adminService.getEmailApplication(applicationId);

    return toResponse(
        UUID.fromString(recordId),
        emailService.resendWithSameMessageId(
            productId,
            application,
            UUID.fromString(recordId),
            inferredFrom,
            inferredTo,
            page,
            size));
  }

  public RecordEntryPageResponse getRecordEntryPageByProductId(
      final UUID productId,
      final Set<String> sectors,
      final String from,
      final String to,
      final String status,
      final String searchKeyword,
      final String searchField,
      final String sendType,
      final Integer page,
      final Integer size) {
    final var inferredFrom = StringUtils.isBlank(from) ?
        ZonedDateTime.now().minusMinutes(5L) :
        ZonedDateTime.parse(from);
    final var inferredTo = StringUtils.isBlank(to) ? ZonedDateTime.now() : ZonedDateTime.parse(to);
    if (!inferredTo.isAfter(inferredFrom)) {
      log.debug("Time range is invalid; productId: {}, from: {} to: {}", productId, from, to);
      throw EmailException.of(
          "Time range must be positive (to - from > 0)",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    verifyRecordEntrySearchFields(searchKeyword, searchField);

    var searchOption = EmailRecordEntrySearchOption.builder()
        .from(inferredFrom)
        .to(inferredTo)
        .status(EnumUtils.getEnumIgnoreCase(EmailRecordEntryStatusType.class, status))
        .searchKeyword(searchKeyword)
        .searchField(EnumUtils.getEnumIgnoreCase(EmailRecordEntrySearchType.class, searchField))
        .sendType(StringUtils.isBlank(sendType) ? null : SendType.of(sendType))
        .page(page)
        .size(size)
        .build();

    var recordEntries = emailService.getRecordEntriesByProductId(productId, searchOption);

    return RecordEntryPageResponse.builder()
        .entries(recordEntries.map(CommunicationUtils::toResponse).toList())
        .page(recordEntries.getNumber())
        .size(recordEntries.getSize())
        .hasNext(recordEntries.hasNext())
        .hasPrevious(recordEntries.hasPrevious())
        .build();
  }

  public RecordEntryPageResponse getRecordEntryPageByApplicationId(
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
    final var dateRage = DateUtils.getDefaultDateRange(from, to, 1L, ChronoUnit.DAYS);
    final var inferredFrom = StringUtils.isBlank(from) ?
        ZonedDateTime.now().minusMinutes(5L) :
        ZonedDateTime.parse(from);
    final var inferredTo = StringUtils.isBlank(to) ? ZonedDateTime.now() : ZonedDateTime.parse(to);
    if (!inferredTo.isAfter(inferredFrom)) {
      log.debug(
          "Time range is invalid; applicationId: {}, from: {} to: {}",
          applicationId,
          from,
          to);
      throw EmailException.of(
          "Time range must be positive (to - from > 0)",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    verifyRecordEntrySearchFields(searchKeyword, searchField);

    var searchOption = EmailRecordEntrySearchOption.builder()
        .from(inferredFrom)
        .to(inferredTo)
        .status(EnumUtils.getEnumIgnoreCase(EmailRecordEntryStatusType.class, status))
        .searchKeyword(searchKeyword)
        .searchField(EnumUtils.getEnumIgnoreCase(EmailRecordEntrySearchType.class, searchField))
        .sendType(StringUtils.isBlank(sendType) ? null : SendType.of(sendType))
        .page(page)
        .size(size)
        .build();

    final var recordEntries = emailService.getRecordEntriesByApplicationId(applicationId, searchOption);

    return RecordEntryPageResponse.builder()
        .entries(recordEntries.map(CommunicationUtils::toResponse).toList())
        .page(recordEntries.getNumber())
        .size(recordEntries.getSize())
        .hasNext(recordEntries.hasNext())
        .hasPrevious(recordEntries.hasPrevious())
        .build();
  }

  public RecordPageResponse getRecords(
      final UUID applicationId,
      final Set<String> sectors,
      final String entryId,
      final Long bulkRecordNumber,
      final String from,
      final String to,
      final Integer page,
      final Integer size) {
    final var dateRage = DateUtils.getDefaultDateRange(from, to, 1L, ChronoUnit.DAYS);
    final var inferredFrom = dateRage.from();
    final var inferredTo = dateRage.to();
    if (!inferredTo.isAfter(inferredFrom)) {
      log.debug(
          "Time range is invalid; applicationId: {}, from: {} to: {}",
          applicationId,
          from,
          to);

      throw EmailException.of(
          "Time range must be positive (to - from > 0)",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    var records =
        emailService.getDetailedRecords(
            applicationId,
            UUID.fromString(entryId),
            bulkRecordNumber,
            inferredFrom,
            inferredTo,
            page,
            size,
            "createdAt");

    return RecordPageResponse.builder()
        .records(records.map(CommunicationUtils::toResponse).toList())
        .page(records.getNumber())
        .size(records.getSize())
        .totalItems(records.getTotalElements())
        .build();
  }

  public RecordsSingleSliceResponse getRecords(
      final UUID productId,
      final Set<String> sectors,
      final String from,
      final String to,
      final RecordsEmailRequest searchRequest) {
    final var inferredFrom = StringUtils.isBlank(from)
        ? null
        : ZonedDateTime.parse(from);
    final var inferredTo = StringUtils.isBlank(to)
        ? null
        : ZonedDateTime.parse(to);

    validateFromTo(inferredTo, inferredFrom);

    var searchOption = EmailRecordSearchOptions.builder()
        .recordId(searchRequest.recordId() != null ? UUID.fromString(searchRequest.recordId()) : null)
        .recipient(searchRequest.recipient())
        .sender(searchRequest.sender())
        .templateId(searchRequest.templateId() != null ? UUID.fromString(searchRequest.templateId()) : null)
        .templateName(searchRequest.templateName())
        .status(searchRequest.status())
        .eventType(EnumUtils.getEnumIgnoreCase(AwsSesNotificationType.class, searchRequest.eventType()))
        .from(inferredFrom)
        .to(inferredTo)
        .page(searchRequest.page())
        .size(searchRequest.size())
        .build();

    var records = emailService.getRecords(
        productId,
        sectors,
        searchOption);

    return RecordsSingleSliceResponse.builder()
        .records(records.map(CommunicationUtils::toSingleResponse).toList())
        .hasNext(records.hasNext())
        .hasPrevious(records.hasPrevious())
        .build();
  }

  public RecordResponse getRecord(
      final Set<String> sectors,
      final UUID productId,
      final String from,
      final String to,
      final RecordEmailRequest searchRequest) {
    final var inferredFrom = StringUtils.isBlank(from)
        ? null
        : ZonedDateTime.parse(from);
    final var inferredTo = StringUtils.isBlank(to)
        ? null
        : ZonedDateTime.parse(to);

    validateFromTo(inferredTo, inferredFrom);

    var searchOption = SingleRecordSearchOptions.builder()
        .recordId(searchRequest.recordId() != null ? UUID.fromString(searchRequest.recordId()) : null)
        .recordNumber(searchRequest.recordNumber())
        .from(inferredFrom)
        .to(inferredTo)
        .build();

    var record = emailService.getRecord(sectors, searchOption, productId);

    return toResponse(record);
  }

  private void validateFromTo(ZonedDateTime inferredTo, ZonedDateTime inferredFrom) {
    if (inferredFrom == null && inferredTo == null) {
      return;
    }

    if (!inferredTo.isAfter(inferredFrom)) {
      log.debug(
          "Time range is invalid; from: {} to: {}",
          inferredFrom,
          inferredTo);
      throw EmailException.of(
          "Time range must be positive (to - from > 0)",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    var betweenNow = Duration.between(ZonedDateTime.now(), inferredFrom);
    if (betweenNow.toDays() < -91) {
      log.debug(
          "Data before 90 days cannot be retrieved; from : {} to: {};",
          inferredFrom,
          inferredTo);
      throw EmailException.of(
          "Time range must be positive (to - from > 0)",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    var betweenRange = Duration.between(inferredFrom, inferredTo);
    if (Math.abs(betweenRange.toDays()) > 31) {
      log.debug(
          "Time range must be within 30 days; from : {} to: {};",
          inferredFrom,
          inferredTo);
      throw EmailException.of(
          "Time range must be positive (to - from > 0)",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }
  }

  public SyncSendMultipleResponse retryFailedRecords(
      final UUID applicationId,
      final Set<String> sectors,
      final String entryId) {
    return retryFailedRecords(applicationId, sectors, entryId, null);
  }

  public SyncSendMultipleResponse retryFailedRecords(
      final UUID applicationId,
      final Set<String> sectors,
      final String entryId,
      final List<MultipartFile> attachments) {
    final var originalRecordEntryId = UUID.fromString(entryId);
    final var newRecordEntry = emailService.readyForRetry(applicationId, originalRecordEntryId);

    var application = adminService.getEmailApplication(applicationId);

    final var records = emailService.sendAssumedAsFailure(
        application,
        originalRecordEntryId,
        newRecordEntry,
        null,
        attachments);

    return toResponse(newRecordEntry, records);
  }

  public WebhookEndpointResponse registerWebhookEndpoint(
      final UUID productId,
      final EmailWebhookEventType eventType,
      final String url) {
    final var endpoint = emailService.registerWebhookEndpoint(productId, eventType, url);

    return toResponse(endpoint);
  }

  public void deleteWebhookEndpoint(final UUID productId, final Integer endpointId) {
    emailService.deleteWebhookEndpoint(productId, endpointId);
  }

  public void enableWebhookEndpoint(final UUID productId, final Integer endpointId) {
    emailService.enableWebhookEndpoint(productId, endpointId);
  }

  public void disableWebhookEndpoint(final UUID productId, final Integer endpointId) {
    emailService.disableWebhookEndpoint(productId, endpointId);
  }

  public void validateWebhookEndpoint(
      final UUID productId,
      final EmailWebhookEventType eventType,
      final String url) {
    emailService.validateWebhookEndpoint(productId, eventType, url);
  }

  public List<WebhookEndpointResponse> getWebhookEndpoints(final UUID productId) {
    final var endpoints = emailService.getWebhookEndpoints(productId);

    return endpoints.stream().map(CommunicationUtils::toResponse).toList();
  }

  public SyncSendSingleResponse retryFailedRecord(
      UUID productId,
      UUID recordEntryId,
      Integer recordId,
      Set<String> sectors,
      List<MultipartFile> attachments) {
    final var originalRecord = emailService.getRecord(productId, recordEntryId, recordId);
    final var oldRecordEntry = emailService.getRecordEntry(originalRecord.applicationId(), originalRecord.entryId());

    if (oldRecordEntry.sendType() == SendType.PIPELINE) {
      throw EmailException.of(
          "Failed to retry failed record; record is a pipeline record",
          ErrorType.EMAIL_PIPELINE_RECORD_RETRY_ERROR);
    }

    final var newRecordEntry = emailService.createRecordEntry(
        productId,
        originalRecord.applicationId(),
        oldRecordEntry.senderEmail(),
        oldRecordEntry.templateId(),
        oldRecordEntry.templateName(),
        SendType.SINGLE);

    final var application = adminService.getEmailApplication(originalRecord.applicationId());
    final var records = emailService.sendSingleFailureMessage(
        application,
        originalRecord,
        newRecordEntry,
        null,
        attachments,
        sectors
    );

    return toResponse(newRecordEntry, records);
  }

  private void verifyRecordEntrySearchFields(
      final String searchKeyword,
      final String searchField) {
    if (StringUtils.isBlank(searchKeyword) && StringUtils.isBlank(searchField)) {
      return;
    }

    if ((StringUtils.isNotBlank(searchKeyword) && StringUtils.isBlank(searchField)) ||
        (StringUtils.isBlank(searchKeyword) && StringUtils.isNotBlank(searchField))) {
      throw EmailException.of(
          "If you use query target then we must also put query value",
          ErrorType.EMAIL_RECORD_SEARCH_FIELD_AND_KEYWORD_IS_NOT_EXISTS
      );
    }
  }


  public void downloadSampleExcel(final SampleExcelRequest body, final HttpServletResponse response) {
    try {
      List<String> parameterKeys = body != null ? body.parameterKeys() : Collections.emptyList();

      TemplateUtils.downloadSampleExcel(NotificationType.EMAIL, parameterKeys, response);
    } catch (IOException e) {
      throw EmailException.of(ErrorType.FILE_IO_ERROR.getMessage(), ErrorType.FILE_IO_ERROR, e);
    }
  }

  public RecordStatsResponse getRecordStats(
      final UUID productId,
      final UUID recordEntryId) {
    final var recordStatList = emailService.getRecordStats(productId, recordEntryId);

    var result = RecordStatsResponse.builder().build();

    for (var recordStats : recordStatList) {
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
}
