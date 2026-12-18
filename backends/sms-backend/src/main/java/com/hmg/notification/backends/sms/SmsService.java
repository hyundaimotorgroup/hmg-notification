package com.hmg.notification.backends.sms;

import com.hmg.notification.backends.sms.model.PhoneNumberBasedRecordIdentifierDto;
import com.hmg.notification.backends.sms.model.csp.CspSmsResponse;
import com.hmg.notification.backends.sms.model.nhn.OptOutedNumberPageResponse;
import com.hmg.notification.backends.sms.model.nhn.UploadAttachmentRequest;
import com.hmg.notification.backends.sms.verifier.SmsContentVerifier;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.constant.OrderBy;
import com.hmg.notification.base.common.constant.TemplateKey;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.admin.model.applications.sms.SmsApplicationResult;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayer;
import com.hmg.notification.base.common.dto.sector.ResourceSector;
import com.hmg.notification.base.common.dto.sms.constant.SmsAdvertisementConstants;
import com.hmg.notification.base.common.dto.sms.enumerate.MessageSizeLimitPolicy;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsOptOutType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsWebhookEventType;
import com.hmg.notification.base.common.dto.sms.model.optout.SmsOptOutedNumberResult;
import com.hmg.notification.base.common.dto.sms.model.record.SmsRecordEntry;
import com.hmg.notification.base.common.dto.sms.model.record.SmsRecordEntryResult;
import com.hmg.notification.base.common.dto.sms.model.record.SmsRecordResult;
import com.hmg.notification.base.common.dto.sms.model.setting.advertisement.SmsAdvertisementOptOutSetting;
import com.hmg.notification.base.common.dto.sms.model.setting.advertisement.SmsAdvertisementOptOutSettingResult;
import com.hmg.notification.base.common.dto.sms.model.setting.advertisement.SmsAdvertisementSettingResult;
import com.hmg.notification.base.common.dto.sms.model.setting.webhook.SmsWebhookEndpointResult;
import com.hmg.notification.base.common.dto.sms.model.template.SmsPayloadAttachmentResult;
import com.hmg.notification.base.common.dto.sms.model.template.SmsTemplateEntryResult;
import com.hmg.notification.base.common.dto.sms.model.template.SmsTemplatePayloadResult;
import com.hmg.notification.base.common.dto.sms.model.template.SmsTemplateWithPayloadResult;
import com.hmg.notification.base.common.dto.sms.model.template.SmsTemplateWithPayloadsResult;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.NhnCloudException;
import com.hmg.notification.base.common.error.SmsException;
import com.hmg.notification.base.common.record.PhoneNumberBasedRecordIdentifier;
import com.hmg.notification.base.common.record.SingleRecordSearchOptions;
import com.hmg.notification.base.common.record.SmsRecordEntrySearchOption;
import com.hmg.notification.base.common.record.SmsRecordSearchOptions;
import com.hmg.notification.base.common.utils.PhoneUtils;
import com.hmg.notification.base.domain.admin.resource.sector.ResourceSectorService;
import com.hmg.notification.base.domain.sms.record.SmsRecordService;
import com.hmg.notification.base.domain.sms.record.model.dto.CreateSmsRecordDto;
import com.hmg.notification.base.domain.sms.record.model.dto.CreateSmsRecordEntryDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SafeSearchByApplicationDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SafeSearchByProductDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SafeSearchByRecordDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SafeSearchByRecordEntryDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SafeSearchByRequestDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SmsRecordStats;
import com.hmg.notification.base.domain.sms.record.model.dto.UpdateAwsRecordStatusDto;
import com.hmg.notification.base.domain.sms.record.model.dto.UpdateRecordStatusDto;
import com.hmg.notification.base.domain.sms.setting.advertisement.SmsAdvertisementService;
import com.hmg.notification.base.domain.sms.setting.webhook.SmsWebhookService;
import com.hmg.notification.base.domain.sms.template.SmsTemplateService;
import com.hmg.notification.base.domain.sms.template.model.dto.CreateSmsTemplateDto;
import com.hmg.notification.base.domain.sms.template.model.dto.CreateSmsTemplatePayloadDto;
import com.hmg.notification.base.domain.sms.template.model.dto.CreateTemplateAttachmentDto;
import com.hmg.notification.base.domain.sms.template.model.dto.SafeSearchByTemplateEntryIdsDto;
import com.hmg.notification.base.domain.sms.template.model.dto.SafeSearchTemplatePayloadDto;
import com.hmg.notification.base.domain.sms.template.model.dto.SmsPayloadAttachmentDetailDto;
import com.hmg.notification.base.domain.sms.template.model.dto.SmsTemplateWithPayloadsDetailDto;
import com.hmg.notification.base.domain.sms.template.model.dto.UpdateSmsTemplateEntryMetaDto;
import com.hmg.notification.infra.datasource.redis.SimpleCacheRepository;
import com.hmg.notification.infra.datasource.redis.aop.cache.RedisCacheable;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.io.IOException;
import java.io.InputStream;
import java.security.SecureRandom;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.stream.Streams;
import org.apache.commons.lang3.tuple.Pair;
import org.hibernate.validator.constraints.URL;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

@Validated
@Service
@Slf4j
public class SmsService {

  private final SmsRecordService recordService;
  private final SmsTemplateService templateService;
  private final ResourceSectorService resourceSectorService;
  private final SmsWebhookService webhookService;
  private final CspSmsClientFactory cspSmsClientFactory;
  private final SmsContentLimitProperties smsContentLimitProperties;
  private final SmsAdvertisementService advertisementService;
  private final SimpleCacheRepository simpleCacheRepository;
  private final AwsS3Client awsS3Client;
  private final SmsContentVerifier smsContentVerifier;
  private static final VendorPayer DEFAULT_CSP_PAYER = null;

  public SmsService(
      @NonNull final SmsRecordService smsRecordService,
      @NonNull final SmsTemplateService smsTemplateService,
      @NonNull final ResourceSectorService resourceSectorService,
      @NonNull final SmsWebhookService smsWebhookService,
      @NonNull final CspSmsClientFactory cspSmsClientFactory,
      @NonNull final SmsContentLimitProperties smsContentLimitProperties,
      @NonNull final SmsAdvertisementService advertisementService,
      @Nonnull final AwsS3Client awsS3Client,
      @NonNull final SmsContentVerifier smsContentVerifier,
      @NonNull final SimpleCacheRepository simpleCacheRepository) {
    this.recordService = smsRecordService;
    this.templateService = smsTemplateService;
    this.resourceSectorService = resourceSectorService;
    this.webhookService = smsWebhookService;
    this.cspSmsClientFactory = cspSmsClientFactory;
    this.smsContentLimitProperties = smsContentLimitProperties;
    this.advertisementService = advertisementService;
    this.smsContentVerifier = smsContentVerifier;
    this.simpleCacheRepository = simpleCacheRepository;
    this.awsS3Client = awsS3Client;
  }

  public static Pair<String, String> personalize(
      final SmsType type,
      final SmsDeliveryType deliveryType,
      final String title,
      final String body,
      final Map<String, String> parameters,
      final SmsAdvertisementOptOutSetting optOutSetting) {
    String interpolatedTitle = title;
    String interpolatedBody = body;
    if (deliveryType == SmsDeliveryType.ADVERTISEMENT) {
      if (!SmsAdvertisementInterpolation.validateParameters(
          SmsAdvertisementConstants.COUNTRY_CODE_KR,
          parameters)) {
        throw SmsException.of(
            "Insufficient SMS advertisement parameter",
            ErrorType.SMS_ADVERTISEMENT_PARAMETER_INVALID_ERROR);
      }

      // TODO: Need to internationalize
      interpolatedBody = SmsAdvertisementInterpolation.interpolateBody(
          type,
          SmsAdvertisementConstants.COUNTRY_CODE_KR,
          interpolatedBody,
          optOutSetting);
      interpolatedTitle = SmsAdvertisementInterpolation.interpolateTitleKr(title);
    }

    return Pair.of(
        personalize(interpolatedTitle, parameters),
        personalize(interpolatedBody, parameters));
  }

  public static String personalize(final String template, final Map<String, String> parameters) {
    var personalizedTemplate = template;
    if (MapUtils.isEmpty(parameters) || !StringUtils.hasText(template)) {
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

  private int getEncodedByteLength(String text) {
    return text.getBytes(this.smsContentLimitProperties.charset()).length;
  }

  public boolean contentByteExceeded(
      SmsType type,
      String personalizedTitle,
      String personalizedBody) {
    if (type == SmsType.SMS) {
      return getEncodedByteLength(personalizedBody) > this.smsContentLimitProperties.sms().body();
    } else if (type == SmsType.LMS) {
      int bodyLength = getEncodedByteLength(personalizedBody);
      int titleLength = getEncodedByteLength(personalizedTitle);
      return titleLength > this.smsContentLimitProperties.lms().title()
          || bodyLength + titleLength > this.smsContentLimitProperties.lms().body();
    }
    return false;
  }

  public SmsTemplateEntryResult createTemplateEntry(
      final UUID productId,
      final String name,
      final String description,
      final Set<String> sectors) {
    final var createTemplateEntry = CreateSmsTemplateDto.builder()
        .productId(productId)
        .name(name)
        .description(description)
        .build();

    final var entry = templateService.create(createTemplateEntry);

    final var resourceSectors = Streams.of(resourceSectorService.replaceAll(
            entry.toResource(),
            sectors))
        .map(ResourceSector::name)
        .collect(Collectors.toSet());

    return entry.toBuilder().sectors(resourceSectors).build();
  }

  public SmsTemplateEntryResult updateTemplateEntryMeta(
      final UUID productId,
      final UUID templateId,
      final String name,
      final String description,
      final Set<String> sectors) {
    final var updateTemplateEntry = UpdateSmsTemplateEntryMetaDto.builder()
        .productId(productId)
        .entryId(templateId)
        .name(name)
        .description(description)
        .build();

    final var entry = templateService.updateTemplateEntryMeta(updateTemplateEntry);

    final var resourcesSectors = Streams.of(resourceSectorService.replaceAll(
            entry.toResource(),
            sectors))
        .map(ResourceSector::name)
        .collect(Collectors.toSet());

    return entry.toBuilder().sectors(resourcesSectors).build();
  }

  public SmsPayloadAttachmentResult uploadTemplateAttachment(
      @NotNull final ApplicationRegion region,
      @NotNull final UUID productId,
      @NotNull final String createUser,
      @NotNull final MultipartFile file) {
    final Integer cspAttachmentId;
    try {
      cspAttachmentId = uploadCspAttachment(
          region,
          createUser,
          file.getOriginalFilename(),
          file.getInputStream());
    } catch (IOException e) {
      throw SmsException.of(
          "Reading multipart inputStream failed. fileName=" + file.getOriginalFilename(),
          ErrorType.SMS_TEMPLATE_ATTACHMENT_READ_ERROR);
    }
    final var s3Key = awsS3Client.saveObject(productId, file);
    final var createPayloadAttachment = CreateTemplateAttachmentDto.builder()
        .productId(productId)
        .filename(file.getOriginalFilename())
        .size(file.getSize())
        .s3Location(s3Key)
        .cspAttachmentId(String.valueOf(cspAttachmentId))
        .build();
    return templateService.createAttachment(createPayloadAttachment);
  }

  public SmsPayloadAttachmentResult uploadAttachmentForSend(
      @NotNull final ApplicationRegion region,
      @NotNull final UUID productId,
      @NotNull final MultipartFile file) {
    final Integer cspAttachmentId;
    try {
      cspAttachmentId = uploadCspAttachment(
          region,
          productId.toString(),
          file.getOriginalFilename(),
          file.getInputStream());
    } catch (IOException e) {
      throw SmsException.of(
          "Reading multipart inputStream failed. fileName=" + file.getOriginalFilename(),
          ErrorType.SMS_TEMPLATE_ATTACHMENT_READ_ERROR);
    }
    final var s3Key = awsS3Client.saveObject(productId, file);
    return SmsPayloadAttachmentDetailDto.builder()
        .filename(file.getOriginalFilename())
        .location(s3Key)
        .cspAttachmentId(String.valueOf(cspAttachmentId))
        .cspAttachedAt(ZonedDateTime.now())
        .build();
  }

  private Integer uploadCspAttachment(
      ApplicationRegion region,
      String createUser,
      String fileName,
      InputStream fileInputStream) {
    byte[] fileBytes;
    try {
      fileBytes = fileInputStream.readAllBytes();
    } catch (IOException e) {
      throw SmsException.of(
          "Reading multipart attachment bytes failed. fileName=" + fileName,
          ErrorType.SMS_TEMPLATE_ATTACHMENT_READ_ERROR);
    }
    final var upload = UploadAttachmentRequest.builder()
        .createUser(createUser)
        .fileBody(Base64.getEncoder().encodeToString(fileBytes))
        .fileName(fileName)
        .build();
    final var uploadResponse = cspSmsClientFactory.getClient(region, DEFAULT_CSP_PAYER).uploadAttachment(upload);
    return uploadResponse.data().fileId();
  }


  @Transactional
  public List<? extends SmsPayloadAttachmentResult> updateTemplateAttachmentMapping(
      @NotNull final UUID productId,
      @NotNull final UUID entryId,
      @NotNull final Integer payloadId,
      @NotEmpty @NotNull final Set<Integer> attachmentIds) {
    return templateService.updateAttachments(productId, entryId, payloadId, attachmentIds);
  }

  public SmsTemplatePayloadResult updateTemplatePayload(
      final UUID productId,
      final UUID templateId,
      final SmsType type,
      final String title,
      final String body,
      final SmsDeliveryType deliveryType,
      final Long advertisementOptOutSettingId) {
    if (deliveryType == SmsDeliveryType.ADVERTISEMENT) {
      final var advertisementSetting = advertisementService.getSetting(productId, "82", null);
      if (advertisementSetting == null || !advertisementSetting.sendAdvertisement()) {
        throw SmsException.of(
            "Advertisement is not allowed to this product; " + productId,
            ErrorType.SMS_SETTINGS_ADVERTISEMENT_NOT_FOUND_ERROR);
      }

      if (Streams.of(advertisementSetting.optOutSettings())
          .noneMatch(optOutSetting -> optOutSetting.advertisementOptOutSettingId()
              .equals(advertisementOptOutSettingId))) {
        throw SmsException.of(
            "Advertisement opt-out setting not found; " + advertisementOptOutSettingId,
            ErrorType.SMS_SETTINGS_ADVERTISEMENT_OPT_OUT_NOT_FOUND_ERROR);
      }


    }

    final var createTemplatePayload = CreateSmsTemplatePayloadDto.builder()
        .productId(productId)
        .entryId(templateId)
        .type(type)
        .title(title)
        .body(body)
        .deliveryType(deliveryType)
        .advertisementOptOutSettingId(advertisementOptOutSettingId)
        .build();

    return templateService.createPayload(createTemplatePayload);
  }

  public List<? extends SmsTemplateWithPayloadResult> getTemplates(
      final UUID productId,
      final Set<String> sectors) {
    return Streams.of(templateService.getAll(productId))
        .filter(template -> PredefinedSector.isApproved(template.sectors(), sectors))
        .toList();
  }

  @RedisCacheable(key = /* language=SpEL */ "'templates:sms:{' + #productId + '}:' + #templateId",
      returnType = SmsTemplateWithPayloadsDetailDto.class, readThrough = true)
  public SmsTemplateWithPayloadsResult getTemplate(
      final UUID productId,
      final Set<String> sectors,
      final UUID templateId) {
    final var safeSearch = SafeSearchTemplatePayloadDto.builder()
        .productId(productId)
        .entryId(templateId)
        .build();

    final var template = templateService.getWithPayloads(safeSearch);

    if (!PredefinedSector.isApproved(template.sectors(), sectors)) {
      throw SmsException.of(
          "Failed to load sms template; " + templateId,
          ErrorType.SMS_TEMPLATES_LOAD_ERROR
      );
    }

    return template;
  }

  @Transactional
  public void deleteTemplateEntry(
      @NotNull final UUID productId,
      @NotNull final List<UUID> entryIds) {
    final var safeSearch = SafeSearchByTemplateEntryIdsDto.builder()
        .productId(productId)
        .entryIds(entryIds)
        .build();
    templateService.archivePayload(safeSearch);
    templateService.disableEntry(safeSearch);
    resourceSectorService.disable(
        productId,
        ApplicationType.SMS,
        SectoredResourceType.TEMPLATE,
        entryIds);
  }

  public void archiveTemplatePayload(
      @NotNull final UUID productId,
      @NotNull final List<UUID> entryIds) {
    final var safeSearch = SafeSearchByTemplateEntryIdsDto.builder()
        .productId(productId)
        .entryIds(entryIds)
        .build();
    templateService.archivePayload(safeSearch);
  }

  public SmsRecordEntryResult createRecordEntry(
      final UUID productId,
      final UUID applicationId,
      final SendType sendType,
      final MessageSizeLimitPolicy messageSizeLimitPolicy,
      final String senderNumber,
      final UUID templateId,
      final String templateName,
      final SmsType type,
      final SmsDeliveryType deliveryType,
      final String optOutNumber,
      final SmsOptOutType optOutType) {
    return recordService.createEntry(
        productId,
        applicationId,
        sendType,
        messageSizeLimitPolicy,
        senderNumber,
        templateId,
        templateName,
        type,
        deliveryType,
        optOutNumber,
        optOutType);
  }

  public List<? extends SmsRecordEntryResult> createRecordEntry(
      List<CreateSmsRecordEntryDto> createRecordEntries) {
    return recordService.createEntry(createRecordEntries);
  }

  public SmsRecordEntryResult createRecordEntry(
      CreateSmsRecordEntryDto createRecordEntry) {
    return recordService.createEntry(createRecordEntry);
  }

  public SmsRecordResult send(
      final SmsApplicationResult application,
      final ApplicationRegion region,
      final SmsTemplatePayloadResult payload,
      final SmsRecordEntry recordEntry,
      final String recipientNumber,
      final String customSenderPhoneNumber,
      final Map<String, String> parameters,
      final MessageSizeLimitPolicy messageSizeLimitPolicy,
      final String billingKey,
      final List<MultipartFile> overrideFiles) {
    List<? extends SmsPayloadAttachmentResult> overrideAttachments = null;

    if (CollectionUtils.isNotEmpty(overrideFiles)) {
      if (payload.type() != SmsType.MMS) {
        throw SmsException.of(
            ErrorType.SMS_ATTACHMENTS_REQUIRE_MMS_TEMPLATE_ERROR.getMessage(), ErrorType.SMS_ATTACHMENTS_REQUIRE_MMS_TEMPLATE_ERROR);
      }
      overrideAttachments = overrideFiles.stream()
          .map(file -> uploadAttachmentForSend(region, application.productId(), file))
          .toList();
    }

    return doSend(application, region, payload, recordEntry, recipientNumber, customSenderPhoneNumber,
        parameters, messageSizeLimitPolicy, billingKey, overrideAttachments);
  }

  private SmsRecordResult doSend(
      final SmsApplicationResult application,
      final ApplicationRegion region,
      final SmsTemplatePayloadResult payload,
      final SmsRecordEntry recordEntry,
      final String recipientNumber,
      final String customSenderPhoneNumber,
      final Map<String, String> parameters,
      final MessageSizeLimitPolicy messageSizeLimitPolicy,
      final String billingKey,
      final List<? extends SmsPayloadAttachmentResult> attachments) {
    final var personalizedTitleBodyPair = personalize(
        payload.type(),
        payload.deliveryType(),
        payload.title(),
        payload.body(),
        parameters,
        payload.optOutSetting());
    final var personalizedTitle = personalizedTitleBodyPair.getLeft();
    final var personalizedBody = personalizedTitleBodyPair.getRight();

    final var smsTargetType = cspSmsClientFactory.getSmsTargetType(region, application.smsTargetType());
    final var senderNumber = application.senderNumber();

    Pair<Integer, String> e164PhoneNumber = PhoneUtils.formatToE164(recipientNumber);

    final var createRecord = CreateSmsRecordDto.builder()
        .productId(application.productId())
        .applicationId(application.applicationId())
        .senderNumber(senderNumber)
        .recipientNumber(recipientNumber)
        .optOutNumber(recordEntry.optOutNumber())
        .optOutType(recordEntry.optOutType())
        .billingKey(billingKey)
        .countryCode(e164PhoneNumber.getLeft())
        .entryId(recordEntry.entryId())
        .payloadId(payload.payloadId())
        .templateId(payload.entryId())
        .templateName(recordEntry.templateName())
        .type(payload.type())
        .deliveryType(payload.deliveryType())
        .title(personalizedTitle)
        .body(personalizedBody)
        .status(SmsRecordStatusType.REQUEST_ACCEPTED)
        .requestTarget(smsTargetType)
        .build();
    var record = recordService.createRecord(createRecord);

    return send(
        application,
        region,
        payload,
        billingKey,
        personalizedTitle,
        personalizedBody,
        senderNumber,
        messageSizeLimitPolicy,
        e164PhoneNumber,
        record,
        attachments
    );
  }

  private PhoneNumberBasedRecordIdentifierDto callSendApi(
      final SmsApplicationResult application,
      final ApplicationRegion region,
      final SmsTemplatePayloadResult payload,
      final String cspBillingKey,
      final Pair<Integer, String> e164PhoneNumber,
      final String trimmedTitle,
      final String trimmedBody,
      final List<? extends SmsPayloadAttachmentResult> attachments) {
    final var isAdvertisement = payload.deliveryType() == SmsDeliveryType.ADVERTISEMENT && payload.optOutSetting().type() == SmsOptOutType.NHN;
    return switch (payload.type()) {
      case SMS -> {
        final var sendResponse = cspSmsClientFactory.getClient(region, application.vendorPayer(), e164PhoneNumber)
            .sendSmsMessage(application, cspBillingKey, e164PhoneNumber.getRight(), trimmedBody, isAdvertisement);

        yield PhoneNumberBasedRecordIdentifierDto.builder()
            .requestId(sendResponse.cspMessageId())
            .recipientSeq(1L)
            .build();
      }
      case LMS -> {
        final var sendResponse = cspSmsClientFactory.getClient(region, application.vendorPayer(), e164PhoneNumber)
            .sendLmsMessage(application, cspBillingKey, e164PhoneNumber.getRight(), trimmedTitle, trimmedBody, isAdvertisement);

        yield PhoneNumberBasedRecordIdentifierDto.builder()
            .requestId(sendResponse.cspMessageId())
            .recipientSeq(1L)
            .build();
      }
      case MMS -> {
        if (CollectionUtils.isEmpty(attachments)) {
          throw SmsException.of(
              "MMS template attachment list is empty",
              ErrorType.SMS_ATTACHMENTS_NOT_FOUND_ERROR);
        }
        final var cspAttachmentIds = new ArrayList<Integer>();
        final var now = ZonedDateTime.now();
        for (final var attachment : attachments) {
          if (isTemplateAttachment(attachment) &&
              (!StringUtils.hasText(attachment.cspAttachmentId()) || now.isAfter(attachment.cspAttachedAt().plusDays(60)))) {
            log.info("MMS Attachment has expired. Uploading again. attachmentId={} fileName={}", attachment.attachmentId(), attachment.filename());
            final var cspAttachmentId = uploadCspAttachmentFromS3(region, application.productId(), payload.entryId().toString(), attachment);
            templateService.updateAttachmentCspAttachmentId(
                application.productId(),
                attachment.attachmentId(),
                String.valueOf(cspAttachmentId));
            cspAttachmentIds.add(cspAttachmentId);
          } else {
            cspAttachmentIds.add(Integer.valueOf(attachment.cspAttachmentId()));
          }
        }
        CspSmsResponse sendResponse;
        try {
          sendResponse = sendMmsInternal(region, application, cspBillingKey, e164PhoneNumber, trimmedTitle, trimmedBody, cspAttachmentIds, isAdvertisement);
        } catch (NhnCloudException e) {
          // If attachment not exists on CSP, upload and try sending again
          if (e.getErrorType().equals(ErrorType.SMS_ATTACHMENT_EXTENSION_IS_NOT_EXIST)) {
            cspAttachmentIds.clear();
            for (final var attachment : attachments) {
              log.warn("MMS Attachment has expired on CSP. Uploading again. attachmentId={} fileName={}", attachment.attachmentId(), attachment.filename());
              final var cspAttachmentId = uploadCspAttachmentFromS3(region, application.productId(), payload.entryId().toString(), attachment);
              if (isTemplateAttachment(attachment)) {
                templateService.updateAttachmentCspAttachmentId(
                    application.productId(),
                    attachment.attachmentId(),
                    String.valueOf(cspAttachmentId));
              }
              cspAttachmentIds.add(cspAttachmentId);
            }
            sendResponse = sendMmsInternal(region, application, cspBillingKey, e164PhoneNumber, trimmedTitle, trimmedBody, cspAttachmentIds, isAdvertisement);
          } else {
            throw e;
          }
        }
        yield PhoneNumberBasedRecordIdentifierDto.builder()
            .requestId(sendResponse.cspMessageId())
            .recipientSeq(1L)
            .build();
      }
      default -> throw new UnsupportedOperationException("Unsupported sms type for " + payload.type());
    };
  }

  public InputStream getAttachmentInputStream(UUID productId, Integer attachmentId) {
    final var attachment = templateService.findAttachment(productId, attachmentId);
    return awsS3Client.getAttachmentByteInputStream(attachment.location());
  }

  private Integer uploadCspAttachmentFromS3(
      ApplicationRegion region,
      UUID productId,
      String createUser,
      SmsPayloadAttachmentResult attachment) {
    final var fileInputStream = awsS3Client.getAttachmentByteInputStream(attachment.location());
    final var cspAttachmentId = uploadCspAttachment(
        region,
        createUser,
        attachment.filename(),
        fileInputStream);
    templateService.updateAttachmentCspAttachmentId(
        productId,
        attachment.attachmentId(),
        String.valueOf(cspAttachmentId));
    return cspAttachmentId;
  }

  private CspSmsResponse sendMmsInternal(
      ApplicationRegion region,
      SmsApplicationResult application,
      String billingKey,
      Pair<Integer, String> e164PhoneNumber,
      String personalizedTitle,
      String personalizedBody,
      ArrayList<Integer> cspAttachmentIds,
      Boolean advertisement) throws NhnCloudException {
    return cspSmsClientFactory.getClient(region, application.vendorPayer(), e164PhoneNumber)
        .sendMmsMessage(
            application,
            billingKey,
            e164PhoneNumber.getRight(),
            personalizedTitle,
            personalizedBody,
            cspAttachmentIds,
            advertisement);
  }


  public Slice<? extends SmsRecordEntryResult> getRecordEntriesByProductId(
      final UUID productId,
      final SmsRecordEntrySearchOption searchOption) {
    final var pageRequest = PageRequest.of(searchOption.page(), searchOption.size(), Sort.by(Sort.Order.desc("createdAt")));
    final var safeSearch = SafeSearchByProductDto.builder()
        .productId(productId)
        .from(searchOption.from())
        .to(searchOption.to())
        .status(searchOption.status())
        .searchKeyword(searchOption.searchKeyword())
        .searchField(searchOption.searchField())
        .smsTypes(searchOption.smsTypes())
        .sendType(searchOption.sendType())
        .pageRequest(pageRequest)
        .build();

    return recordService.getEntryPage(safeSearch);
  }

  public Slice<? extends SmsRecordEntryResult> getRecordEntriesByApplicationId(
      final UUID applicationId,
      final SmsRecordEntrySearchOption searchOption) {
    final var pageRequest = PageRequest.of(searchOption.page(), searchOption.size(), Sort.by(Sort.Order.desc("createdAt")));
    final var safeSearch = SafeSearchByApplicationDto.builder()
        .applicationId(applicationId)
        .from(searchOption.from())
        .to(searchOption.to())
        .status(searchOption.status())
        .searchKeyword(searchOption.searchKeyword())
        .searchField(searchOption.searchField())
        .smsTypes(searchOption.smsTypes())
        .sendType(searchOption.sendType())
        .pageRequest(pageRequest)
        .build();

    return recordService.getEntryPage(safeSearch);
  }

  public Slice<? extends SmsRecordResult> getRecords(
      final UUID applicationId,
      final UUID recordEntryId,
      final ZonedDateTime from,
      final ZonedDateTime to,
      final Integer page,
      final Integer size,
      final String sort) {
    final var pageRequest = PageRequest.of(page, size, Sort.by(Sort.Order.desc(sort)));
    final var safeSearch = SafeSearchByRecordEntryDto.builder()
        .applicationId(applicationId)
        .recordEntryId(recordEntryId)
        .from(from)
        .to(to)
        .pageRequest(pageRequest)
        .build();

    return recordService.getRecordPage(safeSearch);
  }

  public SmsRecordResult requestSubmitting(
      final UUID applicationId,
      final Integer recordId) {
    final var safeSearch = SafeSearchByRecordDto.builder()
        .recordId(recordId)
        .applicationId(applicationId)
        .build();

    return recordService.updateRecordStatusAsRequestSubmitting(safeSearch);
  }

  public SmsRecordResult requestSubmitted(
      final UUID applicationId,
      final Integer recordId,
      final PhoneNumberBasedRecordIdentifier identifier) {
    final var safeSearch = SafeSearchByRecordDto.builder()
        .recordId(recordId)
        .applicationId(applicationId)
        .build();

    return recordService.updateRecordStatusAsRequestSubmitted(safeSearch, identifier);
  }

  public SmsRecordResult requestFailed(
      final UUID applicationId,
      final Integer recordId,
      final String failedReason) {
    final var safeSearch = SafeSearchByRecordDto.builder()
        .recordId(recordId)
        .applicationId(applicationId)
        .build();

    return recordService.updateRecordStatusAsRequestFailed(safeSearch, failedReason);
  }

  public SmsRecordResult delivered(
      final String requestId,
      final Long recipientSeq,
      final ZonedDateTime timestamp) {
    final var safeSearch = SafeSearchByRequestDto.builder()
        .requestId(requestId)
        .recipientSeq(recipientSeq)
        .build();

    return recordService.updateRecordStatusAsDelivered(safeSearch, timestamp);
  }

  public SmsRecordResult deliveryFailed(
      final String requestId,
      final Long recipientSeq,
      final String resultCode,
      final String resultStatus,
      final String failedReason,
      final ZonedDateTime timestamp) {
    final var safeSearch = SafeSearchByRequestDto.builder()
        .requestId(requestId)
        .recipientSeq(recipientSeq)
        .build();

    return recordService.updateRecordStatusAsDeliveryFailed(
        safeSearch,
        resultCode,
        resultStatus,
        failedReason,
        timestamp);
  }

  public SmsRecordResult updateRecordSendResult(final UpdateRecordStatusDto updateRecordStatusDto) {
    return recordService.updateRecordSendResult(updateRecordStatusDto);
  }

  public SmsRecordResult updateRecordSendResult(
      final Integer recordId,
      final UUID applicationId,
      final SmsRecordStatusType status,
      final PhoneNumberBasedRecordIdentifier identifier,
      final String failedReason) {
    final var safeSearch = SafeSearchByRecordDto.builder()
        .recordId(recordId)
        .applicationId(applicationId)
        .build();

    if (status == SmsRecordStatusType.REQUEST_SUBMITTING) {
      return recordService.updateRecordStatusAsRequestSubmitting(safeSearch);
    } else if (status == SmsRecordStatusType.REQUEST_SUBMITTED) {
      return recordService.updateRecordStatusAsRequestSubmitted(safeSearch, identifier);
    } else if (status == SmsRecordStatusType.REQUEST_FAILED) {
      return recordService.updateRecordStatusAsRequestFailed(safeSearch, failedReason);
    }

    throw SmsException.of(
        "Unsupported status is trying to update",
        ErrorType.SMS_RECORD_STATUS_UPDATING_ERROR);
  }

  public SmsRecordResult updateRecordDeliveryResult(final UpdateAwsRecordStatusDto updateAwsRecordStatusDto) {
    return recordService.updateRecordSendResult(updateAwsRecordStatusDto);
  }

  public SmsWebhookEndpointResult registerWebhookEndpoint(
      @NotNull final UUID productId,
      @NonNull final SmsWebhookEventType eventType,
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
      @NotNull final SmsWebhookEventType eventType,
      @NotNull final String url) {
    webhookService.validate(productId, eventType, url);
  }

  public List<? extends SmsWebhookEndpointResult> getWebhookEndpoints(
      @NotNull final UUID productId) {
    return webhookService.getAll(productId);
  }

  public void sendFeedbackWebhook(@NotNull final SmsRecordResult record) {
    webhookService.sendFeedbackWebhook(record);
  }

  public Slice<? extends SmsRecordResult> getRecords(
      @NotNull final UUID productId,
      final Set<String> sectors,
      @NotNull final SmsRecordSearchOptions searchOption) {
    final var pageRequest = PageRequest.of(
        searchOption.page(),
        searchOption.size(),
        Sort.by(Sort.Order.desc(OrderBy.RECORDS_ORDER_BY_COLUMN)));

    return recordService.getRecords(productId, sectors, searchOption, pageRequest);
  }

  public SmsRecordResult getRecord(
      final Set<String> sectors,
      @NotNull final SingleRecordSearchOptions searchOption,
      final UUID productId) {

    return recordService.getRecord(searchOption, sectors, productId);
  }

  public List<SmsRecordStats> getRecordStats(
      final UUID productId,
      final UUID recordEntryId) {
    return recordService.getRecordStats(productId, recordEntryId);
  }

  public void refreshTemplateCache(
      final UUID productId,
      final UUID templateId
  ) {
    final var safeSearch = SafeSearchTemplatePayloadDto.builder()
        .productId(productId)
        .entryId(templateId)
        .build();

    final var template = templateService.getWithPayloads(safeSearch);

    if (template != null) {
      final var key = TemplateKey.getTemplateKey(
          NotificationType.SMS, productId.toString(),
          templateId.toString());
      simpleCacheRepository.save(key, template);
    }
  }

  public void disableTemplateCache(UUID productId, List<UUID> templateIdsInUuid) {
    List<String> keys = templateIdsInUuid.stream()
        .map(entryId -> TemplateKey.getTemplateKey(
            NotificationType.SMS, productId.toString(),
            entryId.toString()))
        .toList();
    simpleCacheRepository.unlink(keys);
  }

  private String createCspBillingKey(String productId, String billingKey) {
    if (billingKey == null) {
      return productId;
    }
    return productId + ":" + billingKey;
  }

  public SmsRecordResult getRecord(
      final UUID entryId,
      final Integer recordId,
      final UUID productId) {
    return recordService.getRecord(entryId, recordId, productId);
  }

  public SmsRecordEntryResult getRecordEntry(final UUID entryId) {
    return recordService.getRecordEntry(entryId);
  }

  public SmsRecordResult sendSingleFailureMessage(
      final SmsApplicationResult application,
      final SmsRecordEntryResult newRecordEntry,
      final SmsRecordResult originalRecord,
      final ApplicationRegion region,
      final Set<String> sectors) {
    final var smsTargetType = cspSmsClientFactory.getClient(region, application.vendorPayer()).getSmsTargetType();

    Pair<Integer, String> e164PhoneNumber = PhoneUtils.formatToE164(originalRecord.recipientNumber());

    final var templatePayload = templateService.getPayload(originalRecord.payloadId());
    final var optOutNumber = templatePayload.deliveryType() == SmsDeliveryType.ADVERTISEMENT ? templatePayload.optOutSetting().number() : null;
    final var optOutType = templatePayload.deliveryType() == SmsDeliveryType.ADVERTISEMENT ? templatePayload.optOutSetting().type() : null;

    final var createRecord = CreateSmsRecordDto.builder()
        .productId(application.productId())
        .applicationId(application.applicationId())
        .senderNumber(application.senderNumber())
        .recipientNumber(originalRecord.recipientNumber())
        .optOutNumber(optOutNumber)
        .optOutType(optOutType)
        .countryCode(e164PhoneNumber.getLeft())
        .entryId(newRecordEntry.entryId())
        .payloadId(originalRecord.payloadId())
        .billingKey(originalRecord.billingKey())
        .templateId(originalRecord.templateId())
        .templateName(originalRecord.templateName())
        .type(originalRecord.type())
        .title(originalRecord.title())
        .body(originalRecord.body())
        .status(SmsRecordStatusType.REQUEST_ACCEPTED)
        .requestTarget(smsTargetType)
        .build();
    var record = recordService.createRecord(createRecord);

    return send(
        application,
        region,
        templatePayload,
        originalRecord.billingKey(),
        originalRecord.title(),
        originalRecord.body(),
        originalRecord.senderNumber(),
        newRecordEntry.messageSizeLimitPolicy(),
        e164PhoneNumber,
        record,
        null
    );
  }

  private SmsRecordResult send(
      final SmsApplicationResult application,
      final ApplicationRegion region,
      final SmsTemplatePayloadResult payload,
      final String billingKey,
      final String personalizedTitle,
      final String personalizedBody,
      final String senderNumber,
      final MessageSizeLimitPolicy messageSizeLimitPolicy,
      final Pair<Integer, String> e164PhoneNumber,
      final SmsRecordResult record,
      final List<? extends SmsPayloadAttachmentResult> overrideAttachments
  ) {
    final var safeSearchByRecord = SafeSearchByRecordDto.builder()
        .recordId(record.recordId())
        .applicationId(application.applicationId())
        .build();

    final var attachments = CollectionUtils.isEmpty(overrideAttachments) ? payload.attachments() : overrideAttachments;
    try {
      if (isInternationalSendingDisabledForKoreanRegion(application.internationalSendingEnabled(), record.recipientNumber(), region)) {
        throw SmsException.of(ErrorType.SMS_NOT_ENABLED_INTERNATIONAL_SENDING.getMessage(), ErrorType.SMS_NOT_ENABLED_INTERNATIONAL_SENDING);
      }
      if (payload.deliveryType() == SmsDeliveryType.ADVERTISEMENT &&
          !SmsAdvertisementInterpolation.checkIfAbleToSend(SmsAdvertisementConstants.COUNTRY_CODE_KR)) {
        throw SmsException.of(
            "Advertisement SMS tried to send during night time from 9 PM to 8 AM",
            ErrorType.SMS_ADVERTISEMENT_NOT_ALLOWED_TIME);
      }

      // Check the content is exceeded
      var isExceeded = smsContentVerifier.isContentExceeded(region, payload.type(),
          personalizedTitle, personalizedBody);

      if ((messageSizeLimitPolicy == null || messageSizeLimitPolicy == MessageSizeLimitPolicy.FAILED) && isExceeded) {
        throw SmsException.of("Content size is exceeded", ErrorType.SMS_CONTENT_BYTE_EXCEEDED_ERROR);
      } else if ((region == null || region == ApplicationRegion.KR)
          && messageSizeLimitPolicy == MessageSizeLimitPolicy.SPLIT_SEND) {
        throw SmsException.of("KR region don't support SPLIT_SEND yet", ErrorType.SMS_LIMIT_POLICY_NOT_SUPPORTED_ERROR);
      } else if (payload.deliveryType() == SmsDeliveryType.ADVERTISEMENT &&
          messageSizeLimitPolicy == MessageSizeLimitPolicy.TRUNCATE_SEND) {
        throw SmsException.of(
            "Advertisement SMS is not allowed to send by TRUNCATE_SEND mode",
            ErrorType.SMS_LIMIT_POLICY_NOT_SUPPORTED_ERROR);
      }

      // Trim content
      var trimmedTitle = smsContentVerifier.trimExceedTitle(region, messageSizeLimitPolicy, payload.type(),
          personalizedTitle);
      var trimmedBody = smsContentVerifier.trimExceedContent(region, messageSizeLimitPolicy, payload.type(),
          trimmedTitle, personalizedBody);

      final var cspBillingKey = createCspBillingKey(application.productId().toString(), billingKey);

      var recordIdentifier = callSendApi(application, region, payload,
          cspBillingKey, e164PhoneNumber, trimmedTitle, trimmedBody, attachments);

      return recordService.updateRecordStatusAsRequestSubmitted(
          safeSearchByRecord,
          recordIdentifier);
    } catch (NhnCloudException e) {
      log.error("[Sms failed] Sms send is failed by nhn cloud; recordEntry: {}; recordId: {}", record.entryId(), record.recordId());
      return recordService.updateRecordStatusAsRequestFailed(
          safeSearchByRecord,
          e.getDescription());
    } catch (SmsException | UnsupportedOperationException e) {
      log.info("[Sms failed] Sms send is failed; recordEntry: {}; recordId: {}", record.entryId(), record.recordId());
      return recordService.updateRecordStatusAsRequestFailed(safeSearchByRecord, e.getMessage());
    }
  }

  private boolean isTemplateAttachment(SmsPayloadAttachmentResult attachment) {
    return attachment.attachmentId() != null;
  }

  private boolean isInternationalSendingDisabledForKoreanRegion(Boolean internationalSendingEnabled, String recipientNumber, ApplicationRegion region) {
    return BooleanUtils.isNotTrue(internationalSendingEnabled) && !PhoneUtils.isKoreanNumber(recipientNumber)
        && ApplicationRegion.KR.equals(region);
  }

  public SmsAdvertisementSettingResult enableAdvertisement(final UUID productId) {
    // TODO: country code and send after night flag will be controlled by API
    return advertisementService.saveSetting(productId, "82", true, false);
  }

  public SmsAdvertisementSettingResult disableAdvertisement(final UUID productId) {
    final var existTemplate = templateService.checkIfTemplateExistsOfDeliveryType(
        productId,
        SmsDeliveryType.ADVERTISEMENT);
    if (existTemplate) {
      throw SmsException.of(
          "One or more SMS advertisement template exists",
          ErrorType.SMS_SETTINGS_ADVERTISEMENT_DELETE_OPT_OUT_STILL_IN_USE_ERROR);
    }

    return advertisementService.saveSetting(productId, "82", false, false);
  }

  public SmsAdvertisementOptOutSettingResult addOptOutNumber(
      final UUID productId,
      final Long advertisementSettingId,
      final SmsOptOutType type,
      final String optOutNumber) {
    if (!PhoneUtils.checkIfKrOptOutNumber(optOutNumber)) {
      throw SmsException.of(
          "080 opt-out number is not valid; " + optOutNumber,
          ErrorType.SMS_SETTINGS_ADVERTISEMENT_OPT_OUT_LOAD_ERROR);
    }
    return advertisementService.insertOptOutSetting(
        productId,
        advertisementSettingId,
        type,
        optOutNumber);
  }

  public void removeOptOutNumber(
      final UUID productId,
      final Long advertisementOptOutSettingId) {

    final var existTemplate = templateService.checkIfPayloadExistsOfDeliveryTypeAndOptOutSetting(
        productId,
        SmsDeliveryType.ADVERTISEMENT,
        advertisementOptOutSettingId);
    if (existTemplate) {
      throw SmsException.of(
          "One or more SMS template is using given opt-out number",
          ErrorType.SMS_SETTINGS_ADVERTISEMENT_DELETE_TEMPLATE_EXISTS_ERROR);
    }

    advertisementService.deleteOptOutSetting(productId, advertisementOptOutSettingId);
  }

  public SmsAdvertisementSettingResult getAdvertisementSetting(
      final UUID productId,
      final SmsOptOutType type) {
    // TODO: country code will be controlled by API
    return advertisementService.getSetting(productId, "82", type);
  }

  public Slice<? extends SmsOptOutedNumberResult> getOptOptedNumberSlice(
      final UUID productId,
      final ApplicationRegion region,
      final Long optOutSettingId,
      final String optOutedNumber,
      final Integer page,
      final Integer size) {
    final var optOutSetting = advertisementService.getOptOutSetting(productId, optOutSettingId);
    final var type = optOutSetting.type();
    if (type == SmsOptOutType.EXTERNAL) {
      throw SmsException.of(
          "SMS opt-out with EXTERNAL type is not supported",
          ErrorType.SMS_OPT_OUTED_NUMBER_ONLY_SUPPORTED_BY_NHN);
    }
    final var optOutedNumbersResponse = cspSmsClientFactory.getClient(region, DEFAULT_CSP_PAYER).getSmsOptOutedNumbers(
        optOutSetting.number(),
        optOutedNumber,
        page,
        size);

    return OptOutedNumberPageResponse.toDetailDto(optOutedNumbersResponse);
  }

  public void addOptOutedNumber(
      final UUID productId,
      final ApplicationRegion region,
      final Long optOutSettingId,
      final String optOutedNumber) {
    final var optOutSetting = advertisementService.getOptOutSetting(productId, optOutSettingId);
    if (optOutSetting.type() == SmsOptOutType.EXTERNAL) {
      throw SmsException.of(
          "SMS opt-out with EXTERNAL type is not supported",
          ErrorType.SMS_OPT_OUTED_NUMBER_ONLY_SUPPORTED_BY_NHN);
    }
    cspSmsClientFactory.getClient(region, DEFAULT_CSP_PAYER).addSmsOptOutedNumber(
        optOutSetting.number(),
        optOutedNumber);
  }

  public void removeOptOutedNumber(
      final UUID productId,
      final ApplicationRegion region,
      final Long optOutSettingId,
      final String optOutedNumber) {
    final var optOutSetting = advertisementService.getOptOutSetting(productId, optOutSettingId);
    if (optOutSetting.type() == SmsOptOutType.EXTERNAL) {
      throw SmsException.of(
          "SMS opt-out with EXTERNAL type is not supported",
          ErrorType.SMS_OPT_OUTED_NUMBER_ONLY_SUPPORTED_BY_NHN);
    }
    cspSmsClientFactory.getClient(region, DEFAULT_CSP_PAYER).removeSmsOptOutedNumber(
        optOutSetting.number(),
        "",
        optOutedNumber);
  }

}
