package com.hmg.notification.base.domain.email.template;

import com.hmg.notification.base.common.dto.email.model.template.EmailPayloadAttachmentResult;
import com.hmg.notification.infra.datasource.redis.SimpleCacheRepository;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.constant.TemplateKey;
import com.hmg.notification.base.common.dto.email.enumerate.EmailDeliveryType;
import com.hmg.notification.base.common.error.EmailException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.domain.email.sector.EmailResourceSectorEntity;
import com.hmg.notification.base.domain.email.template.model.dto.CreateEmailTemplateDto;
import com.hmg.notification.base.domain.email.template.model.dto.CreateTemplateAttachmentDto;
import com.hmg.notification.base.domain.email.template.model.dto.CreateTemplatePayloadDto;
import com.hmg.notification.base.domain.email.template.model.dto.EmailPayloadAttachmentDetailDto;
import com.hmg.notification.base.domain.email.template.model.dto.EmailTemplateDetailDto;
import com.hmg.notification.base.domain.email.template.model.dto.EmailTemplateEntryDetailDto;
import com.hmg.notification.base.domain.email.template.model.dto.EmailTemplateEntryPayloadsDetailDto;
import com.hmg.notification.base.domain.email.template.model.dto.EmailTemplatePayloadDetailDto;
import com.hmg.notification.base.domain.email.template.model.dto.SafeSearchByTemplateEntryDto;
import com.hmg.notification.base.domain.email.template.model.dto.SafeSearchByTemplatePayloadDto;
import com.hmg.notification.base.domain.email.template.model.dto.UpdateMetaDto;
import jakarta.persistence.PersistenceException;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class EmailTemplateService {

  private final EmailPayloadAttachmentRepository attachmentRepository;
  private final EmailTemplateEntryRepository entryRepository;
  private final EmailTemplatePayloadRepository payloadRepository;
  private final EmailTemplatePayloadWithEntryRepository payloadWithEntryRepository;
  private final EmailTemplateEntryWithPayloadRepository entryWithPayloadRepository;
  private final SimpleCacheRepository cacheRepository;

  public static final String DEFAULT_LOCALE = "UNDEFINED";

  EmailTemplateService(
      @NonNull final EmailTemplateEntryRepository entryRepository,
      @NonNull final EmailTemplatePayloadRepository payloadRepository,
      @NonNull final EmailTemplatePayloadWithEntryRepository payloadWithEntryRepository,
      @NonNull final EmailPayloadAttachmentRepository payloadAttachmentRepository,
      @NonNull final EmailTemplateEntryWithPayloadRepository entryWithPayloadRepository,
      @NonNull final SimpleCacheRepository cacheRepository) {
    this.entryRepository = entryRepository;
    this.payloadRepository = payloadRepository;
    this.payloadWithEntryRepository = payloadWithEntryRepository;
    this.attachmentRepository = payloadAttachmentRepository;
    this.entryWithPayloadRepository = entryWithPayloadRepository;
    this.cacheRepository = cacheRepository;
  }

  private static EmailTemplateEntryDetailDto toDetailDto(final EmailTemplateEntryEntity entity) {
    return EmailTemplateEntryDetailDto.builder()
        .productId(entity.getProductId())
        .entryId(entity.getId())
        .name(entity.getName())
        .description(entity.getDescription())
        .enabled(entity.getEnabled())
        .sectors(Streams.of(entity.getSectors())
            .map(EmailResourceSectorEntity::getName)
            .collect(Collectors.toSet()))
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .build();
  }

  private static EmailTemplatePayloadDetailDto toDetailDto(
      final EmailTemplatePayloadEntity entity) {
    return EmailTemplatePayloadDetailDto.builder()
        .productId(entity.getProductId())
        .entryId(entity.getEntryId())
        .payloadId(entity.getId())
        .subject(entity.getSubject())
        .text(entity.getText())
        .html(entity.getHtml())
        .locale(entity.getLocale())
        .deliveryType(EnumUtils.getEnumIgnoreCase(
            EmailDeliveryType.class,
            entity.getDeliveryType()))
        .archived(entity.getArchived())
        .contents(Streams.of(entity.getAttachments())
            .filter(EmailPayloadAttachmentEntity::getContent)
            .map(EmailTemplateService::toDetailDto)
            .toList())
        .attachments(Streams.of(entity.getAttachments())
            .filter(attachment -> !attachment.getContent())
            .map(EmailTemplateService::toDetailDto)
            .toList())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .build();
  }

  private static EmailPayloadAttachmentDetailDto toDetailDto(
      final EmailPayloadAttachmentEntity entity) {
    return EmailPayloadAttachmentDetailDto.builder()
        .productId(entity.getProductId())
        .payloadId(entity.getPayloadId())
        .attachmentId(entity.getId())
        .filename(entity.getFilename())
        .location(entity.getLocation())
        .size(entity.getSize())
        .content(entity.getContent())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .build();
  }

  private static EmailTemplateDetailDto toDetailDto(
      final EmailTemplatePayloadWithEntryEntity entity) {
    return EmailTemplateDetailDto.builder()
        .productId(entity.getProductId())
        .entryId(entity.getEntry().getId())
        .payloadId(entity.getId())
        .name(entity.getEntry().getName())
        .description(entity.getEntry().getDescription())
        .enabled(entity.getEntry().getEnabled())
        .subject(entity.getSubject())
        .text(entity.getText())
        .html(entity.getHtml())
        .deliveryType(EnumUtils.getEnumIgnoreCase(
            EmailDeliveryType.class,
            entity.getDeliveryType()))
        .archived(entity.getArchived())
        .contents(Streams.of(entity.getAttachments())
            .filter(EmailPayloadAttachmentEntity::getContent)
            .map(EmailTemplateService::toDetailDto)
            .toList())
        .attachments(Streams.of(entity.getAttachments())
            .filter(attachment -> !attachment.getContent())
            .map(EmailTemplateService::toDetailDto)
            .toList())
        .sectors(Streams.of(entity.getEntry())
            .map(EmailTemplateEntryEntity::getSectors)
            .flatMap(Collection::stream)
            .map(EmailResourceSectorEntity::getName)
            .collect(Collectors.toSet()))
        .createdAt(entity.getEntry().getCreatedAt())
        .createdBy(entity.getEntry().getCreatedBy())
        .updatedAt(entity.getCreatedAt())
        .updatedBy(entity.getCreatedBy())
        .build();
  }

  public static EmailTemplateEntryPayloadsDetailDto toDetailDto(
      final EmailTemplateEntryWithPayloadEntity entity) {
    if (entity == null) {
      return EmailTemplateEntryPayloadsDetailDto.builder().build();
    }

    return EmailTemplateEntryPayloadsDetailDto.builder()
        .productId(entity.getProductId())
        .entryId(entity.getId())
        .name(entity.getName())
        .description(entity.getDescription())
        .defaultLocale(entity.getDefaultLocale())
        .enabled(entity.getEnabled())
        .sectors(Streams.of(entity.getSectors())
            .map(EmailResourceSectorEntity::getName)
            .collect(Collectors.toSet()))
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .payloads(entity.getPayloads()
            .stream()
            .collect(Collectors.toMap(
                EmailTemplatePayloadEntity::getLocale,
                EmailTemplateService::toDetailDto)))
        .build();
  }

  @Transactional
  public EmailTemplateEntryDetailDto createTemplate(final CreateEmailTemplateDto createTemplate) {
    try {
      var entity = EmailTemplateEntryEntity.builder()
          .productId(createTemplate.productId())
          .name(createTemplate.name())
          .description(createTemplate.description())
          .defaultLocale(DEFAULT_LOCALE) // initially hard coded
          .enabled(true)
          .build();

      var insertedEntity = entryRepository.save(entity);

      return toDetailDto(insertedEntity);
    } catch (PersistenceException e) {
      log.debug("Email template entry creation failed; createEmailTemplate: {}", createTemplate, e);
      throw EmailException.of(
          "Failed to create email template entry; " + createTemplate,
          ErrorType.EMAIL_TEMPLATE_CREATING_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public List<EmailTemplateDetailDto> getTemplates(
      final UUID productId) {
    try {
      final var entities = payloadWithEntryRepository.findByProductIdAndEntryEnabledAndArchived(
          productId,
          true,
          false);

      return entities.stream().map(EmailTemplateService::toDetailDto).toList();
    } catch (PersistenceException e) {
      log.debug("Email template entry page loading failed; productId: {}", productId, e);
      throw EmailException.of(
          "Failed to load email template entry page; " + productId,
          ErrorType.EMAIL_TEMPLATES_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public List<EmailTemplateEntryPayloadsDetailDto> getAllTemplatesWithPayloads(
      final UUID productId) {
    try {
      final var entities = entryWithPayloadRepository.findByProductIdAndEnabledAndPayloads_Archived(
          productId,
          true,
          false);

      return entities.stream().map(EmailTemplateService::toDetailDto).toList();
    } catch (PersistenceException e) {
      log.debug("Email template entry with payload loading failed; productId: {}", productId, e);
      throw EmailException.of(
          "Failed to load email template entry with payload; " + productId,
          ErrorType.EMAIL_TEMPLATES_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public EmailTemplateEntryPayloadsDetailDto getTemplateWithPayloads(
      final UUID productId,
      final UUID entryId) {
    try {
      final var entity = entryWithPayloadRepository.findByProductIdAndEntryIdAndEnabledAndPayloads_Archived(
          productId,
          entryId,
          true,
          false);

      if (entity == null) {
        throw EmailException.of(
            "Failed to load email template entry with payload; " + productId + ", " + entryId,
            ErrorType.EMAIL_TEMPLATES_LOAD_ERROR);
      }

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      log.debug("Email template entry with payload loading failed; productId: {}", productId, e);
      throw EmailException.of(
          "Failed to load email template entry with payload; " + productId,
          ErrorType.EMAIL_TEMPLATES_LOAD_ERROR,
          e);
    }

  }

  @Transactional(readOnly = true)
  public EmailTemplateEntryDetailDto getTemplateEntry(
      final SafeSearchByTemplateEntryDto safeSearch) {
    try {
      var entity = entryRepository.findByIdAndProductIdAndEnabled(
          safeSearch.entryId(),
          safeSearch.productId(),
          true);

      if (entity == null) {
        throw EmailException.of(
            "Failed to load email template entry with payload; " + safeSearch,
            ErrorType.EMAIL_TEMPLATES_LOAD_ERROR);
      }

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      log.debug("Email template entry loading failed; safeSearch: {}", safeSearch, e);
      throw EmailException.of(
          "Failed to load email template entry; " + safeSearch,
          ErrorType.EMAIL_TEMPLATE_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public EmailTemplatePayloadDetailDto getPayload(final SafeSearchByTemplatePayloadDto safeSearch) {
    try {
      var entity = payloadRepository.findByIdAndProductId(
          safeSearch.payloadId(),
          safeSearch.productId());

      if (entity == null) {
        throw EmailException.of(
            "Failed to load email template payload with attachments; " + safeSearch,
            ErrorType.EMAIL_TEMPLATES_LOAD_ERROR);
      }

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      log.debug(
          "Email template payload with attachments loading failed; safeSearch: {}",
          safeSearch,
          e);
      throw EmailException.of(
          "Failed to load email template payload with attachments; " + safeSearch,
          ErrorType.EMAIL_TEMPLATE_PAYLOAD_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public EmailTemplatePayloadDetailDto getPayload(final SafeSearchByTemplateEntryDto safeSearch) {
    try {
      var entity = payloadRepository.findByEntryIdAndProductIdAndArchived(
          safeSearch.entryId(),
          safeSearch.productId(),
          false);

      if (entity == null) {
        throw EmailException.of(
            "Failed to load email template payload with attachments; " + safeSearch,
            ErrorType.EMAIL_TEMPLATES_LOAD_ERROR);
      }

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      log.debug(
          "Email template payload with attachments loading failed; safeSearch: {}",
          safeSearch,
          e);
      throw EmailException.of(
          "Failed to load email template payload with attachments; " + safeSearch,
          ErrorType.EMAIL_TEMPLATE_PAYLOAD_LOAD_ERROR,
          e);
    }
  }

  @Transactional
  public EmailTemplateEntryDetailDto updateTemplateEntryMeta(
      final SafeSearchByTemplateEntryDto safeSearch,
      final UpdateMetaDto update) {
    try {
      var entity = entryRepository.findByIdAndProductIdAndEnabled(
          safeSearch.entryId(),
          safeSearch.productId(),
          true);

      if (entity == null) {
        throw EmailException.of(
            "Failed to load email template entry with payload; " + safeSearch,
            ErrorType.EMAIL_TEMPLATES_LOAD_ERROR);
      }

      entity.setName(update.name());
      entity.setDescription(update.description());

      var updatedEntity = entryRepository.save(entity);

      return toDetailDto(updatedEntity);
    } catch (PersistenceException e) {
      log.debug(
          "Email template entry updating failed; safeSearch: {}, update: {}",
          safeSearch,
          update,
          e);
      throw EmailException.of(
          "Failed to update email template entry; " + safeSearch + ", " + update,
          ErrorType.EMAIL_TEMPLATE_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public EmailTemplatePayloadDetailDto createPayload(final CreateTemplatePayloadDto createPayload) {
    try {
      var originalPayloadEntity = payloadRepository.findByProductIdAndEntryIdAndLocaleAndArchived(
          createPayload.productId(),
          createPayload.entryId(),
          DEFAULT_LOCALE,
          false);
      if (Objects.nonNull(originalPayloadEntity)) {
        var key = TemplateKey.getTemplateKey(
            NotificationType.EMAIL,
            createPayload.productId().toString(),
            createPayload.entryId().toString());
        cacheRepository.unlink(List.of(key));
        originalPayloadEntity.setArchived(true);
        payloadRepository.save(originalPayloadEntity);
      }

      var newPayloadEntity = EmailTemplatePayloadEntity.builder()
          .productId(createPayload.productId())
          .entryId(createPayload.entryId())
          .locale(DEFAULT_LOCALE) // initially hard coded
          .deliveryType(createPayload.deliveryType().name())
          .subject(createPayload.subject())
          .text(createPayload.text())
          .html(createPayload.html())
          .archived(false)
          .build();
      var updatedEntity = payloadRepository.save(newPayloadEntity);

      return toDetailDto(updatedEntity);
    } catch (PersistenceException e) {
      log.debug("Email template payload updating failed; createPayload: {}", createPayload, e);
      throw EmailException.of(
          "Failed to update email template payload; " + createPayload,
          ErrorType.EMAIL_TEMPLATE_PAYLOAD_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public EmailPayloadAttachmentDetailDto createAttachment(
      final CreateTemplateAttachmentDto createAttachment) {
    try {
      final var entity = EmailPayloadAttachmentEntity.builder()
          .productId(createAttachment.productId())
          .filename(createAttachment.filename())
          .size(createAttachment.size())
          .location(createAttachment.s3Location())
          .deleted(false)
          .content(createAttachment.content())
          .build();

      final var newAttachmentEntity = attachmentRepository.save(entity);

      return toDetailDto(newAttachmentEntity);
    } catch (PersistenceException e) {
      log.debug(
          "Email template attachment uploading failed; createPayload: {}",
          createAttachment,
          e);
      throw EmailException.of(
          "Failed to upload email template attachment; " + createAttachment,
          ErrorType.EMAIL_ATTACHMENT_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public void unmapAttachments(final UUID productId, final UUID entryId, final Boolean isContent) {
    try {
      final var entities = attachmentRepository.findByProductIdAndEntryIdAndContentAndDeleted(
          productId,
          entryId,
          isContent,
          false);
      if (entities == null) {
        return;
      }
      entities.forEach(entity -> entity.setDeleted(true));
      attachmentRepository.saveAll(entities);
    } catch (final PersistenceException e) {
      log.error("Failed to unmap template and attachments", e);
      throw EmailException.of(ErrorType.EMAIL_ATTACHMENT_UPDATING_ERROR, e);
    }
  }

  @Transactional
  public List<? extends EmailPayloadAttachmentResult> remapAttachments(
      final UUID productId,
      final UUID entryId,
      final Integer payloadId,
      final Boolean isContent) {
    try {
      final var entities =  attachmentRepository.findByProductIdAndEntryIdAndContentAndDeleted(
          productId,
          entryId,
          isContent,
          false
      );
      if (entities == null) {
        return List.of();
      }
      entities.forEach(entity -> entity.setPayloadId(payloadId));
      final var updatedEntities = attachmentRepository.saveAll(entities);

      return Streams.of(updatedEntities)
          .map(EmailTemplateService::toDetailDto)
          .toList();
    } catch (final PersistenceException e) {
      log.error("Failed to remap template and attachments", e);
      throw EmailException.of(ErrorType.EMAIL_ATTACHMENT_UPDATING_ERROR, e);
    }
  }

  @Transactional
  public List<EmailPayloadAttachmentDetailDto> updateAttachments(
      final UUID productId,
      final UUID entryId,
      final Integer payloadId,
      final Set<Integer> attachmentIds) {
    try {
      final var entities = attachmentRepository.findAllByIdInAndProductId(attachmentIds, productId);

      if (attachmentIds.size() != entities.size()) {
        throw EmailException.of(
            "Failed to load the attachments of one or more given attachmentIds: " + attachmentIds,
            ErrorType.EMAIL_ATTACHMENTS_NOT_FOUND_ERROR);
      }

      final var wrongTargetedEntities = entities.stream()
          .filter(entity -> entity.getEntryId() != null && !entity.getEntryId().equals(entryId))
          .toList();
      if (!wrongTargetedEntities.isEmpty()) {
        throw EmailException.of(
            "Some attachments attached in other template are trying to updated; "
                + wrongTargetedEntities, ErrorType.EMAIL_ATTACHMENTS_INVALID_UPDATING_ERROR);
      }

      final var originalEntities = attachmentRepository.findByProductIdAndEntryIdAndDeleted(productId, entryId, false);

      if (CollectionUtils.isNotEmpty(originalEntities)) {

        final var deleteCandidateEntities = originalEntities.stream()
            .filter(entity -> !attachmentIds.contains(entity.getId()))
            .peek(entity -> entity.setDeleted(true))
            .toList();

        attachmentRepository.saveAll(deleteCandidateEntities);
      }

      final var updateCandidateEntities = entities.stream()
          .peek(entity -> entity.setEntryId(entryId))
          .peek(entity -> entity.setPayloadId(payloadId))
          .toList();

      final var updatedEntities = attachmentRepository.saveAll(updateCandidateEntities);

      return updatedEntities.stream().map(EmailTemplateService::toDetailDto).toList();
    } catch (PersistenceException e) {
      log.debug(
          "Email template attachment updating failed; entryId: {}, payloadId: {}, attachmentIds: {}",
          entryId,
          payloadId,
          attachmentIds,
          e);
      throw EmailException.of(
          "FAiled to update email template attachment; " + entryId + ", " + attachmentIds,
          ErrorType.EMAIL_ATTACHMENT_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public void disableEntry(final SafeSearchByTemplateEntryDto safeSearch) {
    try {
      var entity = entryRepository.findByIdAndProductIdAndEnabled(
          safeSearch.entryId(),
          safeSearch.productId(),
          true);

      entity.setEnabled(false);
      entryRepository.save(entity);
    } catch (PersistenceException e) {
      log.debug("Email template entry disabling failed; safeSearch: {}", safeSearch, e);
      throw EmailException.of(
          "Failed to delete email template entry; " + safeSearch,
          ErrorType.EMAIL_TEMPLATE_DISABLING_ERROR,
          e);
    }
  }

  @Transactional
  public void archivePayload(final SafeSearchByTemplateEntryDto safeSearch) {
    try {
      var entity = payloadRepository.findByEntryIdAndProductIdAndArchived(
          safeSearch.entryId(),
          safeSearch.productId(),
          false);

      entity.setArchived(true);
      payloadRepository.save(entity);
    } catch (PersistenceException e) {
      log.debug("Email template payload archiving failed; safeSearch: {}", safeSearch, e);
      throw EmailException.of(
          "Failed to delete email template payload; " + safeSearch,
          ErrorType.EMAIL_TEMPLATE_DISABLING_ERROR,
          e);
    }
  }
}
