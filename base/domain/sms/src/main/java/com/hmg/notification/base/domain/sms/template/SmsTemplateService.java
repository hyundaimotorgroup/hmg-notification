package com.hmg.notification.base.domain.sms.template;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.SmsException;
import com.hmg.notification.base.domain.sms.sector.SmsResourceSectorEntity;
import com.hmg.notification.base.domain.sms.setting.advertisement.SmsAdvertisementOptOutSettingEntity;
import com.hmg.notification.base.domain.sms.setting.advertisement.SmsAdvertisementOptOutSettingRepository;
import com.hmg.notification.base.domain.sms.template.model.dto.CreateSmsTemplateDto;
import com.hmg.notification.base.domain.sms.template.model.dto.CreateSmsTemplatePayloadDto;
import com.hmg.notification.base.domain.sms.template.model.dto.CreateTemplateAttachmentDto;
import com.hmg.notification.base.domain.sms.template.model.dto.SafeSearchByTemplateEntryIdsDto;
import com.hmg.notification.base.domain.sms.template.model.dto.SafeSearchTemplatePayloadDto;
import com.hmg.notification.base.domain.sms.template.model.dto.SmsPayloadAttachmentDetailDto;
import com.hmg.notification.base.domain.sms.template.model.dto.SmsTemplateEntryDetailDto;
import com.hmg.notification.base.domain.sms.template.model.dto.SmsTemplatePayloadDetailDto;
import com.hmg.notification.base.domain.sms.template.model.dto.SmsTemplateWithPayloadDetailDto;
import com.hmg.notification.base.domain.sms.template.model.dto.SmsTemplateWithPayloadsDetailDto;
import com.hmg.notification.base.domain.sms.template.model.dto.UpdateSmsTemplateEntryMetaDto;
import jakarta.persistence.PersistenceException;
import java.text.MessageFormat;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class SmsTemplateService {

  private final SmsTemplateEntryRepository entryRepository;
  private final SmsTemplatePayloadRepository payloadRepository;
  private final SmsTemplatePayloadWithEntryRepository payloadWithEntryRepository;
  private final SmsTemplateEntryWithPayloadRepository entryWithPayloadRepository;
  private final SmsPayloadAttachmentRepository attachmentRepository;
  private final SmsAdvertisementOptOutSettingRepository optOutSettingRepository;

  public SmsTemplateService(
      @NonNull final SmsTemplateEntryRepository smsTemplateEntryRepository,
      @NonNull final SmsTemplatePayloadRepository smsTemplatePayloadRepository,
      @NonNull final SmsTemplatePayloadWithEntryRepository smsTemplatePayloadWithEntryRepository,
      @NonNull final SmsTemplateEntryWithPayloadRepository entryWithPayloadRepository,
      @NonNull final SmsPayloadAttachmentRepository attachmentRepository,
      @NonNull final SmsAdvertisementOptOutSettingRepository optOutSettingRepository) {
    this.entryRepository = smsTemplateEntryRepository;
    this.payloadRepository = smsTemplatePayloadRepository;
    this.payloadWithEntryRepository = smsTemplatePayloadWithEntryRepository;
    this.entryWithPayloadRepository = entryWithPayloadRepository;
    this.attachmentRepository = attachmentRepository;
    this.optOutSettingRepository = optOutSettingRepository;
  }

  private static SmsTemplateEntryDetailDto toDetailDto(final SmsTemplateEntryEntity entity) {
    return SmsTemplateEntryDetailDto.builder()
        .productId(entity.getProductId())
        .entryId(entity.getId())
        .name(entity.getName())
        .description(entity.getDescription())
        .enabled(entity.getEnabled())
        .sectors(Streams.of(entity.getSectors())
            .map(SmsResourceSectorEntity::getName)
            .collect(Collectors.toSet()))
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .build();
  }

  private static SmsTemplatePayloadDetailDto toDetailDto(final SmsTemplatePayloadEntity entity) {
    return SmsTemplatePayloadDetailDto.builder()
        .productId(entity.getProductId())
        .entryId(entity.getEntryId())
        .payloadId(entity.getId())
        .type(EnumUtils.getEnum(SmsType.class, entity.getType()))
        .title(entity.getTitle())
        .body(entity.getBody())
        .archived(entity.getArchived())
        .attachments(Streams.of(entity.getAttachments())
            .map(SmsTemplateService::toDetailDto)
            .toList())
        .deliveryType(entity.getDeliveryType())
        .optOutSetting(Optional.ofNullable(entity.getOptOutSetting())
            .map(SmsAdvertisementOptOutSettingEntity::toDetailDto)
            .orElse(null))
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .build();
  }

  private static SmsTemplateWithPayloadDetailDto toDetailDto(
      final SmsTemplatePayloadWithEntryEntity entity) {
    return SmsTemplateWithPayloadDetailDto.builder()
        .productId(entity.getProductId())
        .entryId(entity.getEntry().getId())
        .payloadId(entity.getId())
        .enabled(entity.getEntry().getEnabled())
        .name(entity.getEntry().getName())
        .description(entity.getEntry().getDescription())
        .title(entity.getTitle())
        .body(entity.getBody())
        .type(EnumUtils.getEnum(SmsType.class, entity.getType()))
        .archived(entity.getArchived())
        .attachments(Streams.of(entity.getAttachments())
            .map(SmsTemplateService::toDetailDto)
            .toList())
        .sectors(Streams.of(entity.getEntry())
            .map(SmsTemplateEntryEntity::getSectors)
            .flatMap(List::stream)
            .map(SmsResourceSectorEntity::getName)
            .collect(Collectors.toSet()))
        .deliveryType(entity.getDeliveryType())
        .optOutSetting(Optional.ofNullable(entity.getOptOutSetting())
            .map(SmsAdvertisementOptOutSettingEntity::toDetailDto)
            .orElse(null))
        .createdAt(entity.getEntry().getCreatedAt())
        .createdBy(entity.getEntry().getCreatedBy())
        .updatedAt(entity.getCreatedAt())
        .updatedBy(entity.getCreatedBy())
        .build();
  }

  public static SmsPayloadAttachmentDetailDto toDetailDto(
      final SmsPayloadAttachmentEntity entity) {
    return SmsPayloadAttachmentDetailDto.builder()
        .productId(entity.getProductId())
        .payloadId(entity.getPayloadId())
        .attachmentId(entity.getId())
        .filename(entity.getFilename())
        .location(entity.getLocation())
        .size(entity.getSize())
        .cspAttachmentId(entity.getCspAttachmentId())
        .cspAttachedAt(entity.getCspAttachedAt())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .build();
  }

  public static SmsTemplateWithPayloadsDetailDto toDetailDto(
      SmsTemplateEntryWithPayloadEntity entryWithPayloads) {
    return SmsTemplateWithPayloadsDetailDto.builder()
        .productId(entryWithPayloads.getProductId())
        .entryId(entryWithPayloads.getId())
        .name(entryWithPayloads.getName())
        .description(entryWithPayloads.getDescription())
        .enabled(entryWithPayloads.getEnabled())
        .createdAt(entryWithPayloads.getCreatedAt())
        .createdBy(entryWithPayloads.getCreatedBy())
        .updatedAt(entryWithPayloads.getUpdatedAt())
        .updatedBy(entryWithPayloads.getUpdatedBy())
        .payloads(entryWithPayloads.getPayloads()
            .stream()
            .collect(Collectors.toMap(
                SmsTemplatePayloadEntity::getId,
                SmsTemplateService::toDetailDto,
                (dto1, dto2) -> dto1))) // FIXME identical objects can be collected
        .sectors(Streams.of(entryWithPayloads.getSectors())
            .map(SmsResourceSectorEntity::getName)
            .collect(Collectors.toSet()))
        .build();
  }

  @Transactional
  public SmsTemplateEntryDetailDto create(final CreateSmsTemplateDto createTemplateEntry) {
    try {
      var entity = SmsTemplateEntryEntity.builder()
          .productId(createTemplateEntry.productId())
          .name(createTemplateEntry.name())
          .description(createTemplateEntry.description())
          .enabled(true)
          .build();

      var insertedEntity = entryRepository.save(entity);

      return toDetailDto(insertedEntity);
    } catch (PersistenceException e) {
      log.debug("Failed to create template entry; createTemplateEntry: {}", createTemplateEntry, e);
      throw SmsException.of(
          "Template entry creation failure; " + createTemplateEntry,
          ErrorType.SMS_TEMPLATE_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public SmsTemplateEntryDetailDto updateTemplateEntryMeta(
      final UpdateSmsTemplateEntryMetaDto updateTemplateEntry) {
    try {
      var entity = entryRepository.findByIdAndProductIdAndEnabled(
          updateTemplateEntry.entryId(),
          updateTemplateEntry.productId(),
          true);

      if (StringUtils.isNotBlank(updateTemplateEntry.name())) {
        entity.setName(updateTemplateEntry.name());
      }
      if (Objects.nonNull(updateTemplateEntry.description())) {
        entity.setDescription(updateTemplateEntry.description());
      }

      var updatedEntity = entryRepository.save(entity);

      return toDetailDto(updatedEntity);
    } catch (PersistenceException e) {
      log.debug(
          "Template entry meta updating failure; updateTemplateEntry: {}",
          updateTemplateEntry,
          e);
      throw SmsException.of(
          "Failed to update template entry meta; " + updateTemplateEntry,
          ErrorType.SMS_TEMPLATE_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public SmsTemplatePayloadDetailDto createPayload(
      final CreateSmsTemplatePayloadDto createTemplatePayload) {
    try {
      var previousEntity = payloadRepository.findByEntryIdAndProductIdAndArchived(
          createTemplatePayload.entryId(),
          createTemplatePayload.productId(),
          false);
      if (previousEntity != null) {
        previousEntity.setArchived(true);

        payloadRepository.save(previousEntity);
      }

      SmsAdvertisementOptOutSettingEntity optOutSetting = null;
      if (createTemplatePayload.deliveryType() == SmsDeliveryType.ADVERTISEMENT) {
        optOutSetting = optOutSettingRepository.findByIdAndProductId(
            createTemplatePayload.advertisementOptOutSettingId(),
            createTemplatePayload.productId());

        if (optOutSetting == null) {
          throw SmsException.of(
              "Get opt-out setting failed; " + createTemplatePayload,
              ErrorType.SMS_SETTINGS_ADVERTISEMENT_OPT_OUT_LOAD_ERROR);
        }
      }

      var entity = SmsTemplatePayloadEntity.builder()
          .productId(createTemplatePayload.productId())
          .entryId(createTemplatePayload.entryId())
          .title(createTemplatePayload.title())
          .body(createTemplatePayload.body())
          .type(createTemplatePayload.type().toString())
          .deliveryType(createTemplatePayload.deliveryType())
          .optOutSetting(optOutSetting)
          .archived(false)
          .build();

      var insertedEntity = payloadRepository.save(entity);

      return toDetailDto(insertedEntity);
    } catch (PersistenceException e) {
      log.debug(
          "Template payload creation failure; createTemplatePayload: {}",
          createTemplatePayload,
          e);
      throw SmsException.of(
          "Failed to create template payload; " + createTemplatePayload,
          ErrorType.SMS_TEMPLATE_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public SmsPayloadAttachmentDetailDto createAttachment(
      final CreateTemplateAttachmentDto createAttachment) {
    try {
      final var entity = SmsPayloadAttachmentEntity.builder()
          .productId(createAttachment.productId())
          .filename(createAttachment.filename())
          .size(createAttachment.size())
          .location(createAttachment.s3Location())
          .cspAttachmentId(createAttachment.cspAttachmentId())
          .cspAttachedAt(ZonedDateTime.now())
          .deleted(false)
          .build();

      final var newAttachmentEntity = attachmentRepository.save(entity);

      return toDetailDto(newAttachmentEntity);
    } catch (PersistenceException e) {
      log.debug("MMS template attachment uploading failed; createPayload: {}", createAttachment, e);
      throw SmsException.of(
          "Failed to upload MMS template attachment; " + createAttachment,
          ErrorType.SMS_ATTACHMENT_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public List<SmsPayloadAttachmentDetailDto> updateAttachments(
      final UUID productId,
      final UUID entryId,
      final Integer payloadId,
      final Set<Integer> attachmentIds) {
    try {
      final var entities = attachmentRepository.findAllByIdInAndProductId(attachmentIds, productId);

      if (attachmentIds.size() != entities.size()) {
        throw SmsException.of(
            "Failed to load the attachments of one or more given attachmentIds: " + attachmentIds,
            ErrorType.SMS_ATTACHMENTS_NOT_FOUND_ERROR);
      }

      final var wrongTargetedEntities = entities.stream()
          .filter(entity -> entity.getEntryId() != null && !entity.getEntryId().equals(entryId))
          .toList();
      if (!wrongTargetedEntities.isEmpty()) {
        throw SmsException.of(
            "Some attachments attached in other template is trying to updated; " +
                wrongTargetedEntities,
            ErrorType.SMS_ATTACHMENTS_INVALID_UPDATING_ERROR);
      }

      final var originalEntities = attachmentRepository.findByEntryIdAndDeleted(entryId, false);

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

      return updatedEntities.stream().map(SmsTemplateService::toDetailDto).toList();
    } catch (PersistenceException e) {
      log.debug(
          "Sms template attachment updating failed; entryId: {}, payloadId: {}, attachmentIds: {}",
          entryId,
          payloadId,
          attachmentIds,
          e);
      throw SmsException.of(
          "Failed to update sms template attachment; " + entryId + ", " + attachmentIds,
          ErrorType.SMS_ATTACHMENT_UPDATING_ERROR,
          e);
    }
  }

  public SmsPayloadAttachmentDetailDto updateAttachmentCspAttachmentId(
      final UUID productId,
      final Integer attachmentId,
      final String cspAttachmentId) {
    try {
      final var entity = attachmentRepository.findByIdAndProductId(attachmentId, productId);
      if (entity == null) {
        throw SmsException.of(
            "Sms template attachment not found",
            ErrorType.SMS_ATTACHMENT_NOT_FOUND_ERROR);
      }
      entity.setCspAttachmentId(cspAttachmentId);
      entity.setCspAttachedAt(ZonedDateTime.now());
      final var updatedEntity = attachmentRepository.save(entity);

      return toDetailDto(updatedEntity);
    } catch (PersistenceException e) {
      throw SmsException.of(
          "Failed update sms attachment cspAttachmentId; attachmentId: " + attachmentId +
              " cspAttachmentId: " + cspAttachmentId,
          ErrorType.SMS_ATTACHMENT_UPDATING_ERROR,
          e);
    }
  }

  public SmsPayloadAttachmentDetailDto findAttachment(
      final UUID productId,
      final Integer attachmentId) {
    try {
      final var entity = attachmentRepository.findByIdAndProductId(attachmentId, productId);
      if (entity == null) {
        throw SmsException.of(
            "Sms template attachment not found",
            ErrorType.SMS_ATTACHMENT_NOT_FOUND_ERROR);
      }
      return toDetailDto(entity);
    } catch (PersistenceException e) {
      throw SmsException.of(
          MessageFormat.format(
              "Failed to find attachment with productId={0} attachmentId={1}",
              productId,
              attachmentId),
          ErrorType.SMS_ATTACHMENT_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public SmsTemplatePayloadDetailDto getPayload(final SafeSearchTemplatePayloadDto safeSearch) {
    try {
      var entity = payloadRepository.findByEntryIdAndProductIdAndArchived(
          safeSearch.entryId(),
          safeSearch.productId(),
          false);

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      log.debug("Sms template payload load failure; safeSearch: {}", safeSearch, e);
      throw SmsException.of(
          "Failed to get sms template payload; " + safeSearch,
          ErrorType.SMS_TEMPLATE_PAYLOAD_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public SmsTemplatePayloadDetailDto getPayload(final Integer payloadId) {
    try {
      var entity = payloadRepository.findById(payloadId);

      if (entity.isEmpty()) {
        log.debug("Sms template payload not found; payloadId: {}", payloadId);
        throw SmsException.of(
            "Failed to get sms template payload; " + payloadId,
            ErrorType.SMS_TEMPLATE_PAYLOAD_LOAD_ERROR);
      }

      return toDetailDto(entity.get());
    } catch (PersistenceException e) {
      log.debug("Sms template payload load failure; payloadId: {}", payloadId, e);
      throw SmsException.of(
          "Failed to get sms template payload; " + payloadId,
          ErrorType.SMS_TEMPLATE_PAYLOAD_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public List<SmsTemplateWithPayloadDetailDto> getAll(final UUID productId) {
    try {
      final var entities = payloadWithEntryRepository.findByProductIdAndEntryEnabledAndArchived(
          productId,
          true,
          false);

      return entities.stream().map(SmsTemplateService::toDetailDto).toList();
    } catch (PersistenceException e) {
      log.debug("SMS templates loading failed; productId: {}", productId, e);
      throw SmsException.of(
          "Failed to load all sms templates; " + productId,
          ErrorType.SMS_TEMPLATES_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public SmsTemplateWithPayloadsDetailDto getWithPayloads(
      final SafeSearchTemplatePayloadDto safeSearch) {
    try {
      var entity = entryWithPayloadRepository.findByAndProductIdEntryIdAndEnabledAndPayload_Archived(
          safeSearch.productId(),
          safeSearch.entryId(),
          true,
          false);

      if (entity == null) {
        throw SmsException.of(
            "Failed to get template payload with entry; Empty payload with given templateEntryId; "
                + safeSearch.entryId(),
            ErrorType.SMS_TEMPLATE_PAYLOAD_WITH_ENTRY_LOAD_ERROR);
      }

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      log.debug("Template payload with entry load failure; safeSearch: {}", safeSearch, e);
      throw SmsException.of(
          "Failed to get template payload with entry; " + safeSearch,
          ErrorType.SMS_TEMPLATE_PAYLOAD_WITH_ENTRY_LOAD_ERROR,
          e);
    }
  }

  @Transactional
  public void disableEntry(final SafeSearchByTemplateEntryIdsDto safeSearch) {
    try {
      var entities = entryRepository.findByIdInAndProductIdAndEnabled(
          safeSearch.entryIds(),
          safeSearch.productId(),
          true);

      entities.forEach(entity -> entity.setEnabled(false));
      entryRepository.saveAll(entities);
    } catch (PersistenceException e) {
      log.debug("SMS template entries disabling failed; safeSearch: {}", safeSearch, e);
      throw SmsException.of(
          "Failed to delete sms template entry; " + safeSearch,
          ErrorType.SMS_TEMPLATE_DISABLING_ERROR,
          e);
    }
  }

  @Transactional
  public void archivePayload(final SafeSearchByTemplateEntryIdsDto safeSearch) {
    try {
      var entities = payloadRepository.findByEntryIdInAndProductIdAndArchived(
          safeSearch.entryIds(),
          safeSearch.productId(),
          false);

      entities.forEach(entity -> entity.setArchived(true));
      payloadRepository.saveAll(entities);
    } catch (PersistenceException e) {
      log.debug("SMS template payload archiving failed; safeSearch: {}", safeSearch, e);
      throw SmsException.of(
          "Failed to delete sms template payload; " + safeSearch,
          ErrorType.SMS_TEMPLATE_DISABLING_ERROR,
          e);
    }
  }

  public Boolean checkIfTemplateExistsOfDeliveryType(
      final UUID productId,
      final SmsDeliveryType deliveryType) {
    try {
      return payloadRepository.existsByProductIdAndDeliveryTypeAndArchivedIsFalse(
          productId,
          deliveryType);
    } catch (PersistenceException e) {
      log.debug(
          "Check if template exists of deliveryType failed; productId: {} deliveryType: {}",
          productId,
          deliveryType,
          e);
      throw SmsException.of(
          "Failed to check if template exists of deliveryType; productId: " + productId +
              " deliveryType: " + deliveryType,
          ErrorType.SMS_TEMPLATE_PAYLOAD_LOAD_ERROR,
          e);
    }
  }

  public Boolean checkIfPayloadExistsOfDeliveryTypeAndOptOutSetting(
      final UUID productId,
      final SmsDeliveryType deliveryType,
      final Long advertisementOptOutSettingId) {
    try {
      return payloadRepository.existsByProductIdAndDeliveryTypeAndOptOutSetting_IdAndArchivedIsFalse(
          productId,
          deliveryType,
          advertisementOptOutSettingId);
    } catch (PersistenceException e) {
      log.debug(
          "Check if template payload exists of deliverType and advertisementOptOutSettingId; productId: {} deliveryType: {} optOutSettingId: {}",
          productId,
          deliveryType,
          advertisementOptOutSettingId);
      throw SmsException.of(
          "Failed to check if template payload exists of deliverType and advertisementOptOutSettingId; productId: " +
              productId + " deliveryType: " + deliveryType + " optOutSettingId: " +
              advertisementOptOutSettingId,
          ErrorType.SMS_TEMPLATE_PAYLOAD_LOAD_ERROR,
          e);
    }
  }
}
