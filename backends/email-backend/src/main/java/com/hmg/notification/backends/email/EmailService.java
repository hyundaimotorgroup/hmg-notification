package com.hmg.notification.backends.email;

import com.hmg.notification.backends.email.model.vo.SendEmailAttachment;
import com.hmg.notification.backends.email.model.vo.SendEmailContent;
import com.hmg.notification.backends.email.model.vo.SendEmailWithContentsAndAttachmentsRequest;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.constant.TemplateKey;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.admin.model.applications.email.EmailApplicationResult;
import com.hmg.notification.base.common.dto.email.enumerate.EmailDeliveryType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordStatusType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailWebhookEventType;
import com.hmg.notification.base.common.dto.email.model.record.EmailRecordEntry;
import com.hmg.notification.base.common.dto.email.model.record.EmailRecordEntryResult;
import com.hmg.notification.base.common.dto.email.model.record.EmailRecordResult;
import com.hmg.notification.base.common.dto.email.model.template.EmailPayloadAttachment;
import com.hmg.notification.base.common.dto.email.model.template.EmailPayloadAttachmentResult;
import com.hmg.notification.base.common.dto.email.model.template.EmailTemplateEntryResult;
import com.hmg.notification.base.common.dto.email.model.template.EmailTemplatePayload;
import com.hmg.notification.base.common.dto.email.model.template.EmailTemplatePayloadResult;
import com.hmg.notification.base.common.dto.email.model.template.EmailTemplatePayloadsResult;
import com.hmg.notification.base.common.dto.email.model.webhook.EmailWebhookEndpointResult;
import com.hmg.notification.base.common.dto.sector.ResourceSector;
import com.hmg.notification.base.common.dto.sector.SectoredResource;
import com.hmg.notification.base.common.dto.webhook.enumerate.AwsSesBounceSubType;
import com.hmg.notification.base.common.dto.webhook.enumerate.AwsSesBounceType;
import com.hmg.notification.base.common.dto.webhook.enumerate.AwsSesComplaintFeedbackType;
import com.hmg.notification.base.common.dto.webhook.model.email.AwsSesBouncedRecipientResult;
import com.hmg.notification.base.common.dto.webhook.model.email.AwsSesComplainedRecipientResult;
import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.EmailException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.record.EmailRecordEntrySearchOption;
import com.hmg.notification.base.common.record.EmailRecordSearchOptions;
import com.hmg.notification.base.common.record.SingleRecordSearchOptions;
import com.hmg.notification.base.domain.admin.resource.sector.ResourceSectorService;
import com.hmg.notification.base.domain.email.record.EmailRecordService;
import com.hmg.notification.base.domain.email.record.model.dto.CreateEmailRecordEntryDto;
import com.hmg.notification.base.domain.email.record.model.dto.CreateRecordDto;
import com.hmg.notification.base.domain.email.record.model.dto.EmailRecordDetailDto;
import com.hmg.notification.base.domain.email.record.model.dto.EmailRecordStats;
import com.hmg.notification.base.domain.email.record.model.dto.SafeSearchByApplicationDto;
import com.hmg.notification.base.domain.email.record.model.dto.SafeSearchByMessage;
import com.hmg.notification.base.domain.email.record.model.dto.SafeSearchByProductDto;
import com.hmg.notification.base.domain.email.record.model.dto.SafeSearchByRecordDto;
import com.hmg.notification.base.domain.email.record.model.dto.SafeSearchByRecordEntryDto;
import com.hmg.notification.base.domain.email.record.model.dto.UpdateRecordStatusDto;
import com.hmg.notification.base.domain.email.template.EmailTemplateService;
import com.hmg.notification.base.domain.email.template.model.dto.CreateEmailTemplateDto;
import com.hmg.notification.base.domain.email.template.model.dto.CreateTemplateAttachmentDto;
import com.hmg.notification.base.domain.email.template.model.dto.CreateTemplatePayloadDto;
import com.hmg.notification.base.domain.email.template.model.dto.EmailTemplateEntryPayloadsDetailDto;
import com.hmg.notification.base.domain.email.template.model.dto.SafeSearchByTemplateEntryDto;
import com.hmg.notification.base.domain.email.template.model.dto.SafeSearchByTemplatePayloadDto;
import com.hmg.notification.base.domain.email.template.model.dto.UpdateMetaDto;
import com.hmg.notification.base.domain.email.webhook.EmailWebhookService;
import com.hmg.notification.infra.datasource.redis.SimpleCacheRepository;
import com.hmg.notification.infra.datasource.redis.aop.cache.RedisCacheable;
import com.hmg.notification.infra.datasource.redis.aop.cache.enumerate.EvictionMode;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.stream.Streams;
import org.hibernate.validator.constraints.URL;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

@Validated
@Slf4j
@Service
public class EmailService {

  private static final String SMTP_ENHANCED_STATUS_CODE_DELIVERED = "2.0.0";


  protected final AwsEmailClient awsEmailClient;
  private final AwsS3Client awsS3Client;
  private final EmailTemplateService templateService;
  private final EmailRecordService recordService;
  private final EmailWebhookService webhookService;
  private final ResourceSectorService resourceSectorService;
  private final SimpleCacheRepository simpleCacheRepository;

  EmailService(
      @NonNull final AwsEmailClient awsEmailClient,
      @NonNull final AwsS3Client awsS3Client,
      @NonNull final EmailTemplateService emailTemplateService,
      @NonNull final EmailRecordService emailRecordService,
      @NonNull final EmailWebhookService emailWebhookService,
      @NotNull final ResourceSectorService resourceSectorService,
      @NotNull final SimpleCacheRepository simpleCacheRepository) {
    this.awsEmailClient = awsEmailClient;
    this.templateService = emailTemplateService;
    this.recordService = emailRecordService;
    this.webhookService = emailWebhookService;
    this.awsS3Client = awsS3Client;
    this.resourceSectorService = resourceSectorService;
    this.simpleCacheRepository = simpleCacheRepository;
  }

  private Set<String> applySector(
      @NotNull final SectoredResource resource,
      @NotEmpty final Set<String> sectors) {
    final List<? extends ResourceSector> resourceSectors;
    if (!PredefinedSector.containsPrivileged(sectors)) {
      resourceSectors = resourceSectorService.replaceAll(
          resource,
          PredefinedSector.PRIVILEGED_SECTORS);
    } else {
      resourceSectors = resourceSectorService.replaceAll(resource, sectors);
    }

    return Streams.of(resourceSectors)
        .map(ResourceSector::name)
        .collect(Collectors.toSet());
  }

  private String generateMessageId(
      final UUID recordId,
      final Long bulkRecordNumber,
      final Integer recordNumber) {
    return "<" + recordId.toString() + ":" +
        (bulkRecordNumber == null ? (long) recordNumber : bulkRecordNumber) + ">";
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

  @Transactional
  public EmailTemplateEntryResult createTemplateEntry(
      @NotNull final UUID productId,
      final Set<String> sectors,
      @NotNull final String name,
      final String description) {
    final var createTemplate = CreateEmailTemplateDto.builder()
        .productId(productId)
        .name(name)
        .description(description)
        .build();

    final var entry = templateService.createTemplate(createTemplate);

    return entry.toBuilder().sectors(applySector(entry.toResource(), sectors)).build();
  }

  public List<EmailTemplateEntryPayloadsDetailDto> getTemplates(
      @NotNull final UUID productId) {
    return templateService.getAllTemplatesWithPayloads(productId);
  }

  @RedisCacheable(key = /* language=SpEL */ "'templates:email:{' + #productId + '}:' + #entryId", returnType = EmailTemplateEntryPayloadsDetailDto.class, readThrough = true, eviction = EvictionMode.REFRESH)
  public EmailTemplatePayloadsResult getTemplateEntryWithPayloads(
      @NotNull final UUID productId,
      @NotNull UUID entryId) {
    return templateService.getTemplateWithPayloads(productId, entryId);
  }

  public EmailTemplateEntryResult getTemplateEntry(final UUID productId, final UUID entryId) {
    return templateService.getTemplateEntry(SafeSearchByTemplateEntryDto.builder()
        .productId(productId)
        .entryId(entryId)
        .build());
  }

  public EmailTemplatePayloadResult getTemplatePayload(
      @NotNull final UUID productId,
      @NotNull final UUID entryId) {
    final var safeSearch = SafeSearchByTemplateEntryDto.builder()
        .entryId(entryId)
        .productId(productId)
        .build();

    return templateService.getPayload(safeSearch);
  }

  @Transactional
  public EmailTemplateEntryResult updateTemplateEntryMeta(
      @NotNull final UUID productId,
      @NotNull final UUID entryId,
      final String name,
      final String description,
      final Set<String> sectors) {
    final var safeSearch = SafeSearchByTemplateEntryDto.builder()
        .productId(productId)
        .entryId(entryId)
        .build();

    final var update = UpdateMetaDto.builder().name(name).description(description).build();

    final var updatedEntry = templateService.updateTemplateEntryMeta(safeSearch, update);

    return updatedEntry.toBuilder()
        .sectors(applySector(updatedEntry.toResource(), sectors))
        .build();
  }

  @Transactional
  public EmailTemplatePayloadResult updateTemplatePayload(
      @NotNull final UUID productId,
      @NotNull final UUID entryId,
      @NotNull final EmailDeliveryType deliveryType,
      @NotBlank final String subject,
      final String text,
      @NotNull final String html) {
    final var createPayload = CreateTemplatePayloadDto.builder()
        .productId(productId)
        .entryId(entryId)
        .deliveryType(deliveryType)
        .subject(subject)
        .text(StringUtils.defaultIfBlank(text, "Your email client does not support rendering HTML"))
        .html(html)
        .build();

    return templateService.createPayload(createPayload);
  }

  public EmailPayloadAttachmentResult uploadTemplateContent(
      @NotNull final UUID productId,
      @NotNull final MultipartFile file) {
    final var s3Key = awsS3Client.saveObject(productId, file);

    final var createPayloadContent = CreateTemplateAttachmentDto.builder()
        .productId(productId)
        .filename(file.getOriginalFilename())
        .size(file.getSize())
        .s3Location(s3Key)
        .content(true)
        .build();

    return templateService.createAttachment(createPayloadContent);
  }

  public EmailPayloadAttachmentResult uploadTemplateAttachment(
      @NotNull final UUID productId,
      @NotNull final MultipartFile file) {
    final var s3Key = awsS3Client.saveObject(productId, file);

    final var createPayloadAttachment = CreateTemplateAttachmentDto.builder()
        .productId(productId)
        .filename(file.getOriginalFilename())
        .size(file.getSize())
        .s3Location(s3Key)
        .content(false)
        .build();

    return templateService.createAttachment(createPayloadAttachment);
  }

  @Transactional
  public void unmapAllPayloadAttachments(
      final UUID productId,
      final UUID entryId,
      final Boolean isContent) {
    templateService.unmapAttachments(productId, entryId, isContent);
  }

  @Transactional
  public List<? extends EmailPayloadAttachmentResult> updatePayloadAttachmentMapping(
      @NotNull final UUID productId,
      @NotNull final UUID entryId,
      @NotNull final Integer payloadId,
      @NotNull final Set<Integer> attachmentIds) {
    return templateService.updateAttachments(productId, entryId, payloadId, attachmentIds);
  }

  @Transactional
  public List<? extends EmailPayloadAttachmentResult> remapPayloadAttachmentMapping(
      final UUID productId,
      final UUID entryId,
      final Integer payloadId,
      final Boolean isContent) {
    return templateService.remapAttachments(productId, entryId, payloadId, isContent);
  }

  @Transactional
  public void deleteTemplateEntry(@NotNull final UUID productId, @NotNull final UUID entryId) {
    final var safeSearch = SafeSearchByTemplateEntryDto.builder()
        .productId(productId)
        .entryId(entryId)
        .build();
    templateService.disableEntry(safeSearch);
  }

  @Transactional
  public void archiveTemplatePayload(@NotNull final UUID productId, @NotNull final UUID entryId) {
    final var safeSearch = SafeSearchByTemplateEntryDto.builder()
        .productId(productId)
        .entryId(entryId)
        .build();
    templateService.archivePayload(safeSearch);
  }

  public EmailRecordResult send(
      @NotNull final UUID productId,
      @NotNull final EmailApplicationResult application,
      @NotNull final EmailRecordEntry entry,
      @Email @NotNull final String toEmail,
      final String toName,
      @Email @NotNull final String fromEmail,
      final String fromName,
      @NotNull final EmailTemplatePayload payload,
      @NotNull final String templateName,
      final Map<@NotBlank String, @NotNull String> parameters) {
    return send(
        productId,
        application,
        entry,
        toEmail,
        toName,
        fromEmail,
        fromName,
        payload,
        templateName,
        parameters,
        null,
        null);
  }

  public EmailRecordResult send(
      @NotNull final UUID productId,
      @NotNull final EmailApplicationResult application,
      @NotNull final EmailRecordEntry entry,
      @Email @NotNull final String toEmail,
      final String toName,
      final String fromEmail,
      final String fromName,
      @NotNull final EmailTemplatePayload payload,
      @NotNull final String templateName,
      final Map<@NotBlank String, @NotNull String> parameters,
      final List<? extends MultipartFile> personalContents,
      final List<? extends MultipartFile> personalAttachments) {
    final var personalizedText = personalize(payload.text(), parameters);
    final var personalizedHtml = personalize(payload.html(), parameters);
    final var personalizedSubject = personalize(payload.subject(), parameters);

    return send(
        productId,
        application,
        entry,
        toEmail,
        toName,
        fromEmail,
        fromName,
        personalizedSubject,
        personalizedHtml,
        personalizedText,
        payload,
        templateName,
        personalContents,
        personalAttachments);
  }

  public EmailRecordResult send(
      @NotNull final UUID productId,
      @NotNull final EmailApplicationResult application,
      @NotNull final EmailRecordEntry entry,
      @Email final String toEmail,
      final String toName,
      final String fromEmail,
      final String fromName,
      @NotBlank final String subject,
      @NotBlank final String html,
      final String text,
      @NotNull final EmailTemplatePayload payload,
      @NotNull final String templateName,
      final List<? extends MultipartFile> personalContents,
      final List<? extends MultipartFile> personalAttachments) {
    final var createRecord = CreateRecordDto.builder()
        .productId(productId)
        .applicationId(application.applicationId())
        .entryId(entry.entryId())
        .fromEmail(fromEmail)
        .fromName(fromName)
        .toEmail(toEmail)
        .toName(toName)
        .subject(subject)
        .text(text)
        .html(html)
        .deliveryType(payload.deliveryType())
        .attachments(payload.attachments())
        .contents(payload.contents())
        .templateId(payload.entryId())
        .payloadId(payload.payloadId())
        .templateName(templateName)
        .build();
    final var createdRecord = recordService.createRecord(createRecord);

    final var safeSearch = SafeSearchByRecordDto.builder()
        .productId(productId)
        .applicationId(application.applicationId())
        .entryId(entry.entryId())
        .recordId(createdRecord.recordId())
        .build();
    final var emailContent = SendEmailWithContentsAndAttachmentsRequest.builder()
        .fromArn(application.fromArn())
        .configurationSet(application.applicationId().toString())
        .messageId(generateMessageId(createdRecord.entryId(), null, createdRecord.recordId()))
        .fromEmail(fromEmail)
        .fromName(fromName)
        .toEmail(toEmail)
        .toName(toName)
        .subject(subject)
        .text(text)
        .html(html)
        .deliveryType(payload.deliveryType())
        .payloadContents(Streams.of(payload.contents()).map(this::toSendEmailContent).toList())
        .personalContents(personalContents)
        .payloadAttachments(Streams.of(payload.attachments())
            .map(this::toSendEmailAttachment)
            .toList())
        .personalAttachments(personalAttachments)
        .build();

    try {
      final var awsMsgId = awsEmailClient.sendSingle(emailContent);

      return recordService.updateRecordStatusAsRequestSubmitted(safeSearch, awsMsgId);
    } catch (AwsException e) {
      log.error(
          "[Email failed] Email send is failed; recordEntryId: {}; recordId: {}",
          createdRecord.entryId(),
          createdRecord.recordId(),
          e);
      return recordService.updateRecordStatusAsRequestFailed(safeSearch, e.getCause().getMessage());
    }
  }

  public String sendWithoutSave(
      @NotNull final EmailApplicationResult application,
      @NotNull final UUID recordId,
      @NotNull final Long bulkRecordNumber,
      @NotNull @Email final String fromEmail,
      @NotNull final String fromName,
      @NotNull @Email final String toEmail,
      final String toName,
      @NotBlank final String subject,
      final String text,
      @NotBlank final String html,
      @NotNull final EmailDeliveryType emailDeliveryType,
      final List<? extends EmailPayloadAttachment> contents,
      final List<? extends EmailPayloadAttachment> attachments) {
    return awsEmailClient.sendSingle(SendEmailWithContentsAndAttachmentsRequest.builder()
        .fromArn(application.fromArn())
        .configurationSet(application.applicationId().toString())
        .messageId(generateMessageId(recordId, bulkRecordNumber, null))
        .fromEmail(fromEmail)
        .fromName(fromName)
        .toEmail(toEmail)
        .toName(toName)
        .subject(subject)
        .text(text)
        .html(html)
        .deliveryType(emailDeliveryType)
        .payloadContents(Streams.of(contents).map(this::toSendEmailContent).toList())
        .payloadAttachments(Streams.of(attachments).map(this::toSendEmailAttachment).toList())
        .build());
  }

  public String sendWithoutSave(
      @NotNull final EmailApplicationResult application,
      @NotNull final UUID recordId,
      @NotNull final Long bulkRecordNumber,
      @NotNull @Email final String fromEmail,
      @NotNull final String fromName,
      @NotNull @Email final String toEmail,
      final String toName,
      @NotBlank final String subject,
      final String text,
      @NotBlank final String html,
      @NotNull final EmailDeliveryType emailDeliveryType,
      final List<? extends EmailPayloadAttachment> contents,
      final List<? extends EmailPayloadAttachment> attachments,
      Boolean dryRun) {
    return sendWithoutSave(
        application,
        recordId,
        bulkRecordNumber,
        fromEmail,
        fromName,
        toEmail,
        toName,
        subject,
        text,
        html,
        emailDeliveryType,
        contents,
        attachments);
  }

  private Map<String, byte[]> getFileBytes(List<? extends EmailPayloadAttachment> attachments) {
    return Streams.of(attachments)
        .collect(Collectors.toMap(
            EmailPayloadAttachment::filename,
            attachment -> {
              final var inputStream = awsS3Client.getAttachmentByteInputStream(attachment.location());
              try {
                return inputStream.readAllBytes();
              } catch (IOException e) {
                throw EmailException.of(
                    "Failed to get email attachment as byte array",
                    ErrorType.EMAIL_ATTACHMENT_LOAD_ERROR,
                    e);
              }
            }));
  }

  public List<? extends EmailRecordResult> resendWithSameMessageId(
      @NotNull final UUID productId,
      @NotNull final EmailApplicationResult application,
      @NotNull final UUID recordEntryId,
      @NotNull final ZonedDateTime from,
      @NotNull final ZonedDateTime to,
      @NotNull final Integer page,
      @NotNull final Integer size) {
    final var searchOptions = EmailRecordSearchOptions.builder()
        .status(EmailRecordStatusType.REQUEST_SUBMITTED.toString())
        .recordId(recordEntryId)
        .from(from)
        .to(to)
        .build();
    final var records = recordService.getRecords(
        productId,
        searchOptions,
        PredefinedSector.PRIVILEGED_SECTORS,
        PageRequest.of(page, size));
    if (records.isEmpty()) {
      return Collections.emptyList();
    }

    final var firstRecord = records.get().findFirst().orElse(null);
    final Map<String, byte[]> attachments, contents;
    if (firstRecord != null) {
      final var payload = templateService.getPayload(
          SafeSearchByTemplatePayloadDto.builder()
              .productId(productId)
              .payloadId(firstRecord.payloadId())
              .build());
      attachments = getFileBytes(payload.attachments());
      contents = getFileBytes(payload.contents());
    } else {
      attachments = Map.of();
      contents = Map.of();
    }

    return Streams.of(records)
        .map(record -> {
          final var emailContent = SendEmailWithContentsAndAttachmentsRequest.builder()
              .fromArn(application.fromArn())
              .configurationSet(application.applicationId().toString())
              .messageId(generateMessageId(
                  recordEntryId,
                  record.bulkRecordNumber(),
                  record.recordId()))
              .fromEmail(record.fromEmail())
              .fromName(record.fromName())
              .toEmail(record.toEmail())
              .toName(record.toName())
              .subject(record.subject())
              .text(record.text())
              .html(record.html())
              .deliveryType(record.deliveryType())
              .payloadContents(Streams.of(contents.entrySet()).map(this::toSendEmailContent).toList())
              .payloadAttachments(Streams.of(attachments.entrySet()).map(this::toSendEmailAttachment).toList())
              .build();

          final var safeSearch = SafeSearchByRecordDto.builder()
              .productId(productId)
              .applicationId(application.applicationId())
              .recordId(record.recordId())
              .build();
          try {
            final var awsMsgId = awsEmailClient.sendSingle(emailContent);

            return recordService.updateRecordStatusAsRequestSubmitted(safeSearch, awsMsgId);
          } catch (AwsException e) {
            log.warn(
                "[Email failed] Email resend is failed; recordEntryId: {}; recordId: {}",
                recordEntryId,
                record.recordId());
            return recordService.updateRecordStatusAsRequestFailed(
                safeSearch,
                e.getCause().getMessage());
          }
        })
        .toList();
  }

  protected SendEmailAttachment toSendEmailAttachment(final EmailPayloadAttachment attachment) {
    return SendEmailAttachment.builder()
        .filename(attachment.filename())
        .is(awsS3Client.getAttachmentByteInputStream(attachment.location()))
        .build();
  }

  protected SendEmailAttachment toSendEmailAttachment(final Map.Entry<String, byte[]> attachment) {
    return SendEmailAttachment.builder()
        .filename(attachment.getKey())
        .is(new ByteArrayInputStream(attachment.getValue()))
        .build();
  }

//  private String getCidFromFilename(final String filename) {
//    return filename.split("_")[0];
//  }

  protected SendEmailContent toSendEmailContent(final EmailPayloadAttachment content) {
    return SendEmailContent.builder()
        .filename(content.filename())
        .is(awsS3Client.getAttachmentByteInputStream(content.location()))
        .cid(content.filename())
        .build();
  }

  protected SendEmailContent toSendEmailContent(final Map.Entry<String, byte[]> content) {
    return SendEmailContent.builder()
        .filename(content.getKey())
        .is(new ByteArrayInputStream(content.getValue()))
        .cid(content.getKey())
        .build();
  }

  public List<? extends EmailRecordResult> delivered(
      @NotNull @NotBlank final String messageId,
      @NotNull @NotEmpty final List<@NotNull @Email String> recipientEmails,
      @NotNull final ZonedDateTime timestamp) {
    final var safeSearch = SafeSearchByMessage.builder().messageId(messageId);
    final var records = new ArrayList<EmailRecordDetailDto>();

    for (final var recipientEmail : recipientEmails) {
      final var record = recordService.updateRecordStatusAsDelivered(
          safeSearch.recipientEmail(recipientEmail).build(), timestamp, SMTP_ENHANCED_STATUS_CODE_DELIVERED);
      records.add(record);
    }

    return records;
  }

  public List<? extends EmailRecordResult> bounced(
      @NotNull @NotBlank final String messageId,
      @NotNull final ZonedDateTime timestamp,
      @NotNull final AwsSesBounceType bounceType,
      @NotNull final AwsSesBounceSubType bounceSubType,
      @NotNull @NotEmpty final List<@NotNull ? extends AwsSesBouncedRecipientResult> recipients) {
    final var safeSearch = SafeSearchByMessage.builder().messageId(messageId);
    final var records = new ArrayList<EmailRecordDetailDto>();

    for (final var recipient : recipients) {
      final var record = recordService.updateRecordStatusAsDeliveryFailed(
          safeSearch.recipientEmail(recipient.emailAddress()).build(),
          timestamp,
          bounceType,
          bounceSubType,
          recipient.status(),
          recipient.diagnosticCode());
      records.add(record);
    }

    return records;
  }

  public List<? extends EmailRecordResult> complained(
      @NotNull @NotBlank final String messageId,
      @NotNull final ZonedDateTime timestamp,
      @NotNull final AwsSesComplaintFeedbackType feedbackType,
      @NotNull @NotEmpty final List<@NotNull ? extends AwsSesComplainedRecipientResult> recipients) {
    final var safeSearch = SafeSearchByMessage.builder().messageId(messageId);
    final var records = new ArrayList<EmailRecordDetailDto>();

    for (final var recipient : recipients) {
      final var record = recordService.updateRecordStatusAsDeliveryFailed(
          safeSearch.recipientEmail(
              recipient.emailAddress()).build(), timestamp, feedbackType);
      records.add(record);
    }

    return records;
  }

  public List<? extends EmailRecordResult> open(
      @NotNull @NotBlank final String messageId,
      @NotNull final ZonedDateTime timestamp,
      @NotNull @NotEmpty final List<String> recipients
  ) {
    final var safeSearch = SafeSearchByMessage.builder().messageId(messageId);
    final var records = new ArrayList<EmailRecordDetailDto>();

    for (final var recipient : recipients) {
      final var record = recordService.updateRecordAsOpen(
          safeSearch.recipientEmail(recipient).build(),
          timestamp
      );
      records.add(record);
    }

    return records;
  }

  public EmailRecordResult updateRecordSendResult(final UpdateRecordStatusDto updateRecordStatusDto) {
    return recordService.updateRecordSendResult(updateRecordStatusDto);
  }

  public EmailRecordResult updateRecordSendResult(
      final Integer recordId,
      final UUID productId,
      final UUID applicationId,
      final UUID entryId,
      final EmailRecordStatusType status,
      final String failedReason,
      final String awsMessageId
  ) {
    final var safeSearch = SafeSearchByRecordDto.builder()
        .recordId(recordId)
        .applicationId(applicationId)
        .productId(productId)
        .entryId(entryId)
        .build();

    return switch (status) {
      case REQUEST_SUBMITTING -> recordService.updateRecordStatusAsRequestSubmitting(safeSearch);
      case REQUEST_SUBMITTED -> recordService.updateRecordStatusAsRequestSubmitted(safeSearch, awsMessageId);
      case REQUEST_FAILED -> recordService.updateRecordStatusAsRequestFailed(safeSearch, failedReason);
      default -> throw EmailException.of(
          "Unsupoorted status is trying to update",
          ErrorType.EMAIL_RECORD_STATUS_UPDATING_ERROR
      );
    };
  }

  public EmailRecordEntryResult createRecordEntry(
      @NotNull final UUID productId,
      @NotNull final UUID applicationId,
      final String senderEmail,
      final UUID templateId,
      final String templateName,
      SendType sendType) {
    return recordService.createRecordEntry(
        productId,
        applicationId,
        senderEmail,
        templateId,
        templateName,
        sendType);
  }

  public List<? extends EmailRecordEntryResult> createRecordEntry(
      List<CreateEmailRecordEntryDto> createRecordEntries) {
    return recordService.createRecordEntry(createRecordEntries);
  }

  public EmailRecordEntryResult createRecordEntry(
      CreateEmailRecordEntryDto createRecordEntry
  ) {
    return recordService.createRecordEntryWithEntryId(createRecordEntry);
  }

  // TODO: Have to re-consider the alternative logic in order to retrying asynchronous bulk request.
  public EmailRecordEntryResult readyForRetry(
      @NotNull final UUID applicationId,
      @NotNull final UUID entryId) {
    final var safeSearch = SafeSearchByRecordEntryDto.builder()
        .applicationId(applicationId)
        .entryId(entryId)
        .build();
    final var entry = recordService.getEntry(safeSearch);
    if (entry.sendType() == SendType.BULK) {
      log.info(
          "Email can't retry bulk send type applicationId={}, entryId={}",
          applicationId,
          entryId);
      throw EmailException.of("Email can't retry bulk send", ErrorType.EMAIL_RETRY_BULK_SEND_ERROR);
    }

    return recordService.createRecordEntry(
        entry.productId(),
        entry.applicationId(),
        entry.senderEmail(),
        entry.templateId(),
        entry.templateName(),
        entry.sendType());
  }

  // TODO: Need to be combined with synchronous bulk send API logic.
  // NOTE: Cannot retry with personalized attachments when they come with the first trial of sending email request.
  public List<EmailRecordResult> sendAssumedAsFailure(
      @NotNull final EmailApplicationResult application,
      @NotNull final UUID originalRecordEntry,
      @NotNull final EmailRecordEntry newRecordEntry,
      List<MultipartFile> personalContents,
      List<MultipartFile> personalAttachments) {
    final var safeSearchRecordEntry = SafeSearchByRecordEntryDto.builder()
        .applicationId(newRecordEntry.applicationId())
        .entryId(originalRecordEntry)
        .build();

    final var records = recordService.getRecords(safeSearchRecordEntry);

    final var firstRecord = records.get(0);

    final var safeSearchTemplatePayload = SafeSearchByTemplatePayloadDto.builder()
        .payloadId(firstRecord.payloadId())
        .productId(firstRecord.productId())
        .build();
    final var payload = templateService.getPayload(safeSearchTemplatePayload);

    return records.stream()
        .filter(EmailService::checkSoftBounced)
        .filter(EmailService::checkSoftComplaint)
        .map(record -> send(
            record.productId(),
            application,
            newRecordEntry,
            record.toEmail(),
            record.toName(),
            record.fromEmail(),
            record.fromName(),
            record.subject(),
            record.html(),
            record.text(),
            payload,
            record.templateName(),
            personalContents,
            personalAttachments))
        .toList();
  }

  public EmailRecordResult sendSingleFailureMessage(
      final EmailApplicationResult application,
      final EmailRecordResult originalRecord,
      final EmailRecordEntry newRecordEntry,
      final List<MultipartFile> personalContents,
      final List<MultipartFile> personalAttachments,
      final Set<String> sectors) {
    if (!checkSoftBounced(originalRecord) || !checkSoftComplaint(originalRecord)) {
      throw EmailException.of("Email can't retry bounced and complaint type send", ErrorType.EMAIL_RETRY_BOUNCED_AND_COMPLAINTS_SEND_ERROR);
    }

    final var safeSearch = SafeSearchByTemplatePayloadDto.builder()
        .productId(originalRecord.productId())
        .payloadId(originalRecord.payloadId())
        .build();
    final var payload = templateService.getPayload(safeSearch);

    return send(
        originalRecord.productId(),
        application,
        newRecordEntry,
        originalRecord.toEmail(),
        originalRecord.toName(),
        originalRecord.fromEmail(),
        originalRecord.fromName(),
        originalRecord.subject(),
        originalRecord.html(),
        originalRecord.text(),
        payload,
        originalRecord.templateName(),
        null,
        null
    );
  }

  private static boolean checkSoftBounced(@NotNull final EmailRecordResult record) {
    if (record.status() == EmailRecordStatusType.DELIVERED) {
      return false;
    }

    final var primary = record.primaryDeliveryFailedType();
    final var secondary = record.secondaryDeliveryFailedType();

    if (!EnumUtils.isValidEnumIgnoreCase(AwsSesBounceType.class, primary)) {
      return true;
    }

    final var bounceType = EnumUtils.getEnumIgnoreCase(AwsSesBounceType.class, primary);
    final var bounceSubType = EnumUtils.getEnumIgnoreCase(AwsSesBounceSubType.class, secondary);

    if (bounceType == AwsSesBounceType.PERMANENT) {
      return false;
    } else if (bounceType == AwsSesBounceType.TRANSIENT
        && bounceSubType == AwsSesBounceSubType.MESSAGE_TOO_LARGE) {
      return false;
    } else if (bounceType == AwsSesBounceType.TRANSIENT
        && bounceSubType == AwsSesBounceSubType.CONTENT_REJECTED) {
      return false;
    } else if (bounceType == AwsSesBounceType.TRANSIENT
        && bounceSubType == AwsSesBounceSubType.ATTACHMENT_REJECTED) {
      return false;
    }

    return true;
  }

  private static boolean checkSoftComplaint(@NotNull final EmailRecordResult record) {
    if (record.status() == EmailRecordStatusType.DELIVERED) {
      return false;
    }

    final var primary = record.primaryDeliveryFailedType();

    if (!EnumUtils.isValidEnumIgnoreCase(AwsSesComplaintFeedbackType.class, primary)) {
      return true;
    }

    final var feedbackType = EnumUtils.getEnumIgnoreCase(
        AwsSesComplaintFeedbackType.class,
        primary);

    if (feedbackType == AwsSesComplaintFeedbackType.NOT_SPAM) {
      return true;
    }

    return false;
  }

  public Slice<? extends EmailRecordEntryResult> getRecordEntriesByProductId(
      final UUID productId,
      EmailRecordEntrySearchOption searchOption
  ) {
    final var pageRequest = PageRequest.of(searchOption.page(), searchOption.size(), Sort.by(Sort.Order.desc("createdAt")));
    final var safeSearch = SafeSearchByProductDto.builder()
        .productId(productId)
        .from(searchOption.from())
        .to(searchOption.to())
        .status(searchOption.status())
        .searchKeyword(searchOption.searchKeyword())
        .searchField(searchOption.searchField())
        .sendType(searchOption.sendType())
        .pageRequest(pageRequest)
        .build();

    return recordService.getRecordEntriesByProductId(safeSearch);
  }

  public Slice<? extends EmailRecordEntryResult> getRecordEntriesByApplicationId(
      @NotNull final UUID applicationId,
      @NotNull final ZonedDateTime from,
      @NotNull ZonedDateTime to,
      @NotNull final Integer page,
      @NotNull final Integer size,
      @NotBlank final String sort) {
    final var pageRequest = PageRequest.of(page, size, Sort.by(Sort.Order.desc(sort)));

    return recordService.getRecordEntriesByApplicationId(applicationId, from, to, pageRequest);
  }

  public Slice<? extends EmailRecordEntryResult> getRecordEntriesByApplicationId(
      final UUID applicationId,
      final EmailRecordEntrySearchOption searchOption
  ) {
    final var pageRequest = PageRequest.of(searchOption.page(), searchOption.size(), Sort.by(Sort.Order.desc("createdAt")));
    final var safeSearch = SafeSearchByApplicationDto.builder()
        .applicationId(applicationId)
        .from(searchOption.from())
        .to(searchOption.to())
        .status(searchOption.status())
        .searchKeyword(searchOption.searchKeyword())
        .searchField(searchOption.searchField())
        .sendType(searchOption.sendType())
        .pageRequest(pageRequest)
        .build();

    return recordService.getEntrySlice(safeSearch);
  }

  public Page<? extends EmailRecordResult> getDetailedRecords(
      @NotNull final UUID applicationId,
      @NotNull final UUID entryId,
      final Long bulkRecordNumber,
      @NotNull final ZonedDateTime from,
      @NotNull final ZonedDateTime to,
      @NotNull final Integer page,
      @NotNull final Integer size,
      @NotBlank final String sort) {
    final var safeSearch = SafeSearchByRecordEntryDto.builder()
        .entryId(entryId)
        .applicationId(applicationId)
        .bulkRecordNumber(bulkRecordNumber)
        .build();
    final var pageRequest = PageRequest.of(page, size, Sort.by(Sort.Order.desc(sort)));

    return recordService.getRecords(safeSearch, from, to, pageRequest);
  }

  public Slice<? extends EmailRecordResult> getRecords(
      @NotNull final UUID productId,
      @NotNull final Set<String> sectors,
      @NotNull final EmailRecordSearchOptions searchOption) {

    final var pageRequest = PageRequest.of(
        searchOption.page(),
        searchOption.size(),
        Sort.by(Sort.Order.desc("createdAt")));

    return recordService.getRecords(productId, searchOption, sectors, pageRequest);
  }

  public Slice<? extends EmailRecordResult> getRecords(
      UUID applicationId,
      UUID entryId,
      ZonedDateTime from,
      ZonedDateTime to,
      Integer page,
      Integer size,
      String sort
  ) {
    final var pageRequest = PageRequest.of(
        page,
        size,
        Sort.by(Sort.Order.desc(sort)));

    return recordService.getRecordsSlice(
        applicationId,
        entryId,
        from,
        to,
        pageRequest
    );
  }

  public EmailRecordResult getRecord(
      @NotNull final Set<String> sectors,
      @NotNull final SingleRecordSearchOptions searchOption,
      final UUID productId) {

    return recordService.getRecord(searchOption, sectors, productId);
  }

  public EmailWebhookEndpointResult registerWebhookEndpoint(
      @NotNull final UUID productId,
      @NonNull final EmailWebhookEventType eventType,
      @NotNull @NotBlank @URL final String url) {
    return webhookService.register(productId, eventType, url);
  }

  public void deleteWebhookEndpoint(
      @NotNull final UUID productId,
      @NotNull final Integer endpointId) {
    webhookService.delete(productId, endpointId);
  }

  public void enableWebhookEndpoint(
      @NotNull final UUID productId,
      @NotNull final Integer endpointId) {
    webhookService.enable(productId, endpointId);
  }

  public void disableWebhookEndpoint(
      @NotNull final UUID productId,
      @NotNull final Integer endpointId) {
    webhookService.disable(productId, endpointId);
  }

  public void validateWebhookEndpoint(
      @NotNull final UUID productId,
      @NotNull final EmailWebhookEventType eventType,
      @NotNull final String url) {
    webhookService.validate(productId, eventType, url);
  }

  public List<? extends EmailWebhookEndpointResult> getWebhookEndpoints(
      @NotNull final UUID productId) {
    return webhookService.getAll(productId);
  }

  public void sendFeedbackWebhook(@NotNull final EmailRecordResult record) {
    webhookService.sendFeedbackWebhook(record);
  }

  public void refreshTemplateCache(
      @NotNull final UUID productId,
      @NotNull UUID entryId
  ) {
    final var template = templateService.getTemplateWithPayloads(productId, entryId);

    if (template != null) {
      final var key = TemplateKey.getTemplateKey(
          NotificationType.EMAIL,
          productId.toString(),
          entryId.toString());
      simpleCacheRepository.save(key, template);
    }
  }

  public void disableTemplateCache(UUID productId, List<String> templateIds) {
    List<String> keys = templateIds.stream()
        .map(entryId -> TemplateKey.getTemplateKey(
            NotificationType.EMAIL,
            productId.toString(),
            entryId))
        .toList();
    simpleCacheRepository.unlink(keys);
  }

  public EmailRecordResult getRecord(final UUID productId, final UUID entryId, final Integer recordId) {
    var safeSearch = SafeSearchByRecordDto.builder()
        .productId(productId)
        .entryId(entryId)
        .recordId(recordId)
        .build();

    return recordService.getRecord(safeSearch);
  }

  public EmailRecordEntryResult getRecordEntry(final UUID applicationId, final UUID entryId) {
    var safeSearch = SafeSearchByRecordEntryDto.builder()
        .applicationId(applicationId)
        .entryId(entryId)
        .build();

    return recordService.getEntry(safeSearch);
  }

  @Transactional(readOnly = true)
  public List<EmailRecordStats> getRecordStats(
      final UUID productId,
      final UUID recordEntryId) {
    return recordService
        .getRecordStats(productId, recordEntryId);
  }
}
