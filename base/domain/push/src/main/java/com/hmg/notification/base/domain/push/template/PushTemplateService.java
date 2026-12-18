package com.hmg.notification.base.domain.push.template;

import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.PushException;
import com.hmg.notification.base.common.dto.push.model.template.PushTemplateEntryResult;
import com.hmg.notification.base.common.dto.push.model.template.PushTemplatePayload;
import com.hmg.notification.infra.datasource.rdbms.utils.SpecBuilder;
import com.hmg.notification.base.domain.push.sector.PushResourceSectorEntity;
import com.hmg.notification.base.domain.push.template.PushTemplateTagEntity.Key;
import com.hmg.notification.base.domain.push.template.dto.TemplateSearchOptions;
import com.hmg.notification.base.domain.push.template.model.dto.CreatePushTemplateDto;
import com.hmg.notification.base.domain.push.template.model.dto.CreatePushTemplatePayloadDto;
import com.hmg.notification.base.domain.push.template.model.dto.PushTemplateDetailDto;
import com.hmg.notification.base.domain.push.template.model.dto.PushTemplateEntryDetailDto;
import com.hmg.notification.base.domain.push.template.model.dto.PushTemplatePayloadDetailDto;
import com.hmg.notification.base.domain.push.template.model.dto.SafeSearchTemplateEntryIdsDto;
import com.hmg.notification.base.domain.push.template.model.dto.SafeSearchTemplatePayloadDto;
import com.hmg.notification.base.domain.push.template.model.dto.UpdatePushTemplateEntryMetaDto;
import jakarta.persistence.PersistenceException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class PushTemplateService {

  private final PushTemplateEntryRepository entryRepository;
  private final PushTemplatePayloadRepository payloadRepository;
  private final PushTemplateTagRepository tagRepository;
  private final PushTemplateEntryWithPayloadsEntityRepository entryWithPayloadRepository;

  PushTemplateService(
      @NonNull final PushTemplateEntryRepository pushTemplateEntryRepository,
      @NonNull final PushTemplatePayloadRepository pushTemplatePayloadRepository,
      @NonNull final PushTemplateTagRepository pushTemplateTagRepository,
      @NonNull final PushTemplateEntryWithPayloadsEntityRepository entryWithPayloadRepository) {
    this.entryRepository = pushTemplateEntryRepository;
    this.payloadRepository = pushTemplatePayloadRepository;
    this.tagRepository = pushTemplateTagRepository;
    this.entryWithPayloadRepository = entryWithPayloadRepository;
  }

  private static PushTemplateDetailDto toDetailDto(
      final PushTemplateEntryEntity entryEntity,
      final List<PushTemplatePayloadEntity> payloadEntities) {
    return PushTemplateDetailDto.builder()
        .productId(entryEntity.getProductId())
        .entryId(entryEntity.getId())
        .applicationId(entryEntity.getApplicationId())
        .name(entryEntity.getName())
        .description(entryEntity.getDescription())
        .defaultLocale(entryEntity.getDefaultLocale())
        .isBasicMode(entryEntity.getIsBasicMode())
        .localizedPayloads(payloadEntities.stream()
            .collect(Collectors.toMap(
                PushTemplatePayloadEntity::getLocale,
                PushTemplateService::toDetailDto)))
        .tags(Stream.ofNullable(entryEntity.getTags())
            .flatMap(Set::stream)
            .map(PushTemplateTagEntity::getId)
            .map(Key::getName)
            .collect(Collectors.toSet()))
        .sectors(Streams.of(entryEntity.getSectors())
            .map(PushResourceSectorEntity::getName)
            .collect(Collectors.toSet()))
        .createdAt(entryEntity.getCreatedAt())
        .createdBy(entryEntity.getCreatedBy())
        .updatedAt(entryEntity.getUpdatedAt())
        .updatedBy(entryEntity.getUpdatedBy())
        .build();
  }

  public static PushTemplateDetailDto toDetailDto(
      final PushTemplateEntryWithPayloadsEntity entity) {
    return PushTemplateDetailDto.builder()
        .productId(entity.getProductId())
        .entryId(entity.getId())
        .applicationId(entity.getApplicationId())
        .name(entity.getName())
        .enabled(entity.getEnabled())
        .description(entity.getDescription())
        .defaultLocale(entity.getDefaultLocale())
        .isBasicMode(entity.getIsBasicMode())
        .localizedPayloads(entity.getPayloads()
            .stream()
            .collect(Collectors.toMap(
                PushTemplatePayloadEntity::getLocale,
                PushTemplateService::toDetailDto)))
        .sectors(Streams.of(entity.getSectors())
            .map(PushResourceSectorEntity::getName)
            .collect(Collectors.toSet()))
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .build();
  }

  private static PushTemplateEntryDetailDto toDetailDto(final PushTemplateEntryEntity entity) {
    return PushTemplateEntryDetailDto.builder()
        .productId(entity.getProductId())
        .entryId(entity.getId())
        .name(entity.getName())
        .description(entity.getDescription())
        .applicationId(entity.getApplicationId())
        .name(entity.getName())
        .description(entity.getDescription())
        .defaultLocale(entity.getDefaultLocale())
        .isBasicMode(entity.getIsBasicMode())
        .tags(Stream.ofNullable(entity.getTags())
            .flatMap(Set::stream)
            .map(PushTemplateTagEntity::getId)
            .map(Key::getName)
            .collect(Collectors.toSet()))
        .sectors(Streams.of(entity.getSectors())
            .map(PushResourceSectorEntity::getName)
            .collect(Collectors.toSet()))
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .build();
  }

  public static PushTemplatePayloadDetailDto toDetailDto(final PushTemplatePayloadEntity entity) {
    return PushTemplatePayloadDetailDto.builder()
        .productId(entity.getProductId())
        .entryId(entity.getEntryId())
        .payloadId(entity.getId())
        .locale(entity.getLocale())
        .apnsPayload(entity.getApnsPayload())
        .gcmPayload(entity.getGcmPayload())
        .defaultPayload(entity.getDefaultPayload())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .build();
  }

  public static PushTemplatePayloadDetailDto toDetailDto(
      final PushTemplatePayloadWithEntryEntity entity) {
    return PushTemplatePayloadDetailDto.builder()
        .entryId(entity.getEntry().getId())
        .payloadId(entity.getId())
        .locale(entity.getLocale())
        .apnsPayload(entity.getApnsPayload())
        .gcmPayload(entity.getGcmPayload())
        .defaultPayload(entity.getDefaultPayload())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .build();
  }

  @Transactional
  public PushTemplateEntryDetailDto create(final CreatePushTemplateDto createTemplate) {
    try {
      final var entryEntity = PushTemplateEntryEntity.builder()
          .name(createTemplate.name())
          .description(createTemplate.description())
          .applicationId(createTemplate.applicationId())
          .productId(createTemplate.productId())
          .defaultLocale(createTemplate.defaultLocale())
          .isBasicMode(createTemplate.isBasicMode())
          .enabled(true)
          .build();

      final Set<PushTemplateTagEntity> tagEntities;
      if (Objects.nonNull(createTemplate.tags())) {
        tagEntities = Stream.ofNullable(createTemplate.tags())
            .flatMap(Set::stream)
            .map(tag -> PushTemplateTagEntity.builder()
                .id(Key.builder().applicationId(createTemplate.applicationId()).name(tag).build())
                .entry(entryEntity)
                .build())
            .collect(Collectors.toSet());
//            .toList();
      } else {
        tagEntities = null;
      }

      entryEntity.setTags(tagEntities);

      var insertedEntryEntity = entryRepository.save(entryEntity);

      return toDetailDto(insertedEntryEntity);
    } catch (PersistenceException e) {
      log.debug(
          "Push template entry creation failed; createPushTemplateEntry: {}",
          createTemplate,
          e);
      throw PushException.of(
          "Failed to create push template entry; " + createTemplate,
          ErrorType.PUSH_TEMPLATE_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public PushTemplateEntryDetailDto disable(final UUID templateId, final UUID applicationId) {
    try {
      var entryEntity = entryRepository.findByIdAndApplicationId(templateId, applicationId);
      entryEntity.setEnabled(false);

      var updatedEntryEntity = entryRepository.save(entryEntity);

      return toDetailDto(updatedEntryEntity);
    } catch (PersistenceException e) {
      log.debug("Push template disable failed; entryId: {}", templateId, e);
      throw PushException.of(
          "Failed to disable push template; " + templateId,
          ErrorType.PUSH_TEMPLATE_DISABLING_ERROR,
          e);
    }
  }

  @Transactional
  public void disable(final SafeSearchTemplateEntryIdsDto safeSearch) {
    try {
      var entryEntities = entryRepository.findByIdInAndProductIdAndEnabled(
          safeSearch.entryIds(),
          safeSearch.productId(),
          true);

      entryEntities.forEach(entity -> entity.setEnabled(false));
      entryRepository.saveAll(entryEntities);
      tagRepository.deleteAllByEntryIdIn(safeSearch.entryIds());
    } catch (PersistenceException e) {
      log.debug("Push template disable failed; safeSearch: {}", safeSearch, e);
      throw PushException.of(
          "Failed to disable push templates; " + safeSearch,
          ErrorType.PUSH_TEMPLATE_DISABLING_ERROR,
          e);
    }
  }

  @Transactional
  public void archivePayload(final SafeSearchTemplateEntryIdsDto safeSearch) {
    try {
      var payloadEntities = payloadRepository.findByEntryIdInAndProductIdAndArchived(
          safeSearch.entryIds(),
          safeSearch.productId(),
          false);

      payloadEntities.forEach(entity -> entity.setArchived(true));
      payloadRepository.saveAll(payloadEntities);
    } catch (PersistenceException e) {
      log.debug("Push template payload archiving failed; safeSearch: {}", safeSearch, e);
      throw PushException.of(
          "Failed to delete push template payload; " + safeSearch,
          ErrorType.PUSH_TEMPLATE_DISABLING_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public Slice<PushTemplateDetailDto> getAll(
      final TemplateSearchOptions searchOptions,
      final Set<String> sectors,
      final PageRequest pageRequest) {
    try {
      var specs = SpecBuilder.builder(PushTemplateEntryEntity.class)
          .ifNonNull(searchOptions.applicationId(), PushTemplateEntrySpecs::equalApplicationId)
          .ifNonNull(searchOptions.templateId(), PushTemplateEntrySpecs::equalTemplateId)
          .ifNonNull(searchOptions.templateName(), PushTemplateEntrySpecs::equalTemplateName)
          .build();

      var entryIds = entryRepository.findIdsWithLocaleAndEnabledTrue(specs, searchOptions.locale(), sectors, pageRequest);

      var entries = entryWithPayloadRepository.findAllByIdInArchivedFalseOrderByCreatedAtDesc(entryIds.getContent());
      var result = entries.stream()
          .map(PushTemplateService::toDetailDto)
          .toList();

      return new SliceImpl<>(result, entryIds.getPageable(), entryIds.hasNext());
    } catch (PersistenceException e) {
      log.debug("Push template entry load page failed; searchOptions: {}; pageRequest: {}", searchOptions, pageRequest, e);
      throw PushException.of(
          "Failed to load push template entry page; " + searchOptions,
          ErrorType.PUSH_TEMPLATES_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public List<PushTemplateEntryDetailDto> getAll(final UUID applicationId) {
    try {
      var entryEntities = entryRepository.findAllByApplicationIdAndEnabledIsTrueOrderByCreatedAtDesc(
          applicationId);

      return Streams.of(entryEntities).map(PushTemplateService::toDetailDto).toList();
    } catch (PersistenceException e) {
      log.debug("Push template entry load page failed; applicationId: {}", applicationId, e);
      throw PushException.of(
          "Failed to load push template entry page; " + applicationId,
          ErrorType.PUSH_TEMPLATES_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public PushTemplateDetailDto get(final SafeSearchTemplatePayloadDto safeSearch) {
    try {
      var entryEntity = entryRepository.findByIdAndApplicationIdAndEnabledIsTrue(
          safeSearch.entryId(),
          safeSearch.applicationId());

      var payloadEntities = payloadRepository.findAllByEntryIdAndApplicationIdAndArchived(
          safeSearch.entryId(),
          safeSearch.applicationId(),
          false);

      return toDetailDto(entryEntity, payloadEntities);
    } catch (PersistenceException e) {
      log.debug("Push template load failed; safeSearch: {}", safeSearch, e);
      throw PushException.of(
          "Failed to load push template by safeSearch; " + safeSearch,
          ErrorType.PUSH_TEMPLATE_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public PushTemplateDetailDto get(
      final UUID applicationId,
      final UUID entryId,
      final Integer payloadId) {
    try {
      var payloadEntity = payloadRepository.findFirstByIdAndApplicationIdAndEntryId(
          payloadId,
          applicationId,
          entryId);
      var entryEntity = entryRepository.findByIdAndApplicationIdAndEnabledIsTrue(
          entryId,
          applicationId);

      return toDetailDto(entryEntity, List.of(payloadEntity));
    } catch (PersistenceException e) {
      log.debug("Push template load failed; payloadId: {}", payloadId, e);
      throw PushException.of(
          "Failed to load push template by payloadId; " + payloadId,
          ErrorType.PUSH_TEMPLATE_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public PushTemplateEntryResult getEntry(
      final UUID applicationId,
      final UUID entryId
  ) {
    try {
      var entry = entryRepository.findByIdAndApplicationId(entryId, applicationId);

      return toDetailDto(entry);
    } catch (PersistenceException e) {
      log.debug("Push template load failed; applicationId: {} entryId: {}", applicationId, entryId,
          e);
      throw PushException.of(
          "Failed to load push template by entryId; " + entryId,
          ErrorType.PUSH_TEMPLATE_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public PushTemplatePayloadDetailDto getPayload(
      final UUID applicationId,
      final UUID entryId,
      final String locale) {
    try {
      var payloadEntity = payloadRepository.findFirstByEntryIdAndApplicationIdAndLocaleAndArchived(
          entryId,
          applicationId,
          locale,
          false);
      if (Objects.isNull(payloadEntity)) {
        var entryEntity = entryRepository.findByIdAndApplicationId(entryId, applicationId);
        payloadEntity = payloadRepository.findFirstByEntryIdAndApplicationIdAndLocaleAndArchived(
            entryId,
            applicationId,
            entryEntity.getDefaultLocale(),
            false);
      }

      return toDetailDto(payloadEntity);
    } catch (PersistenceException e) {
      log.debug(
          "Push template payload load failed; applicationId: {} entryId: {} locale: {}",
          applicationId,
          entryId,
          locale);
      throw PushException.of(
          "Failed to load push template payload by applicationId, entryId, locale; "
          + StringUtils.join(List.of(applicationId, entryId, locale), ", "),
          ErrorType.PUSH_TEMPLATE_PAYLOAD_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public PushTemplatePayloadDetailDto getPayload(
      final UUID applicationId,
      final Integer payloadId,
      final String locale) {
    try {
      var payloadEntity = payloadRepository.findFirstByIdAndApplicationIdAndLocale(
          payloadId,
          applicationId,
          locale);

      if (payloadEntity == null) {
        throw PushException.of(
            "Failed to load push template payload with attachments;"
            + "applicationId: " + applicationId +
                "; payloadId: " + payloadId +
                "; locale: " + locale,
            ErrorType.PUSH_TEMPLATE_PAYLOAD_LOAD_ERROR
        );
      }

      return toDetailDto(payloadEntity);
    } catch (PersistenceException e) {
      log.debug(
          "Push template payload load failed; applicationId: {} payloadId: {} locale: {}",
          applicationId,
          payloadId,
          locale);
      throw PushException.of(
          "Failed to load push template payload by applicationId, payloadId, locale; "
              + StringUtils.join(List.of(applicationId, payloadId, locale), ", "),
          ErrorType.PUSH_TEMPLATE_PAYLOAD_LOAD_ERROR,
          e);
    }
  }

  private void archivePayload(final UUID applicationId, final UUID entryId, final String locale) {
    var payloadEntity = payloadRepository.findFirstByEntryIdAndApplicationIdAndLocaleAndArchived(
        entryId,
        applicationId,
        locale,
        false);
    if (Objects.isNull(payloadEntity)) {
      return;
    }
    payloadEntity.setArchived(true);
    payloadRepository.save(payloadEntity);
  }

  private void archiveAllPayloads(final UUID applicationId, final UUID entryId) {
    var payloads = payloadRepository.findByEntryIdAndApplicationIdAndArchived(
        entryId, applicationId, false);

    if (CollectionUtils.isEmpty(payloads))
      return;

    payloads
        .forEach(entity -> entity.setArchived(true));

    payloadRepository.saveAll(payloads);
  }

  @Transactional
  public PushTemplatePayloadDetailDto createPayload(
      final CreatePushTemplatePayloadDto createPayload) {
    try {
      archivePayload(
          createPayload.applicationId(),
          createPayload.entryId(),
          createPayload.locale());

      var payloadEntity = PushTemplatePayloadEntity.builder()
          .productId(createPayload.productId())
          .applicationId(createPayload.applicationId())
          .entryId(createPayload.entryId())
          .locale(createPayload.locale())
          .apnsPayload(createPayload.apnsPayload())
          .gcmPayload(createPayload.gcmPayload())
          .defaultPayload(createPayload.defaultPayload())
          .archived(false)
          .build();

      var insertedPayloadEntity = payloadRepository.save(payloadEntity);

      return toDetailDto(insertedPayloadEntity);
    } catch (PersistenceException e) {
      log.debug("Push template payload creation failed; createPayload: {}", createPayload);
      throw PushException.of(
          "Failed to create push template payload; " + createPayload,
          ErrorType.PUSH_TEMPLATE_PAYLOAD_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public List<PushTemplatePayloadDetailDto> createPayloads(
      final UUID productId,
      final UUID applicationId,
      final UUID templateId,
      final List<? extends PushTemplatePayload> createPayloads) {
    try {
      var locales = createPayloads.stream()
              .map(PushTemplatePayload::locale)
              .toList();

      archiveAllPayloads(applicationId, templateId);

      var entities = createPayloads.stream()
          .map(payload -> PushTemplatePayloadEntity.builder()
              .productId(productId)
              .applicationId(applicationId)
              .entryId(templateId)
              .locale(payload.locale())
              .apnsPayload(payload.apnsPayload())
              .gcmPayload(payload.gcmPayload())
              .defaultPayload(payload.defaultPayload())
              .archived(false)
              .build())
          .toList();

      var insertedPayloadEntity = payloadRepository.saveAll(entities);

      return insertedPayloadEntity.stream()
          .map(PushTemplateService::toDetailDto)
          .toList();
    } catch (PersistenceException e) {
      log.debug("Push template payload creation failed; createPayloads: {}", createPayloads);
      throw PushException.of(
          "Failed to create push template payloads; " + createPayloads,
          ErrorType.PUSH_TEMPLATE_PAYLOADS_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public PushTemplateEntryDetailDto updateTemplateEntryMeta(
      final UpdatePushTemplateEntryMetaDto updateEntry) {
    try {
      final var entryEntity = entryRepository.findByIdAndApplicationId(
          updateEntry.entryId(),
          updateEntry.applicationId());

      if (Objects.isNull(entryEntity)) {
        throw PushException.of(
            "Failed to load push template; " + updateEntry.entryId(),
            ErrorType.PUSH_TEMPLATE_LOAD_ERROR);
      }

      Optional.ofNullable(updateEntry.name()).ifPresent(entryEntity::setName);
      Optional.ofNullable(updateEntry.description()).ifPresent(entryEntity::setDescription);
      Optional.ofNullable(updateEntry.defaultLocale()).ifPresent(entryEntity::setDefaultLocale);
      Optional.ofNullable(updateEntry.isBasicMode()).ifPresent(entryEntity::setIsBasicMode);
      if (Objects.nonNull(updateEntry.tags())) {
        final var originalTagEntities = entryEntity.getTags();
        final var filteredOriginalTagEntities = new HashSet<>(entryEntity.getTags());
        final var remainingTagEntities = new HashSet<>(entryEntity.getTags());
        final var candidatesToBeSavedTags = new ArrayList<String>();
        if (CollectionUtils.isNotEmpty(originalTagEntities)) {
          for (final var tagName : updateEntry.tags()) {
            final var tagEntity = IterableUtils.find(
                originalTagEntities,
                entity -> StringUtils.equalsIgnoreCase(entity.getId().getName(), tagName));
            if (Objects.isNull(tagEntity)) {
              candidatesToBeSavedTags.add(tagName);
            } else {
              filteredOriginalTagEntities.remove(tagEntity);
            }
          }
          tagRepository.deleteAll(filteredOriginalTagEntities);
        } else {
          candidatesToBeSavedTags.addAll(updateEntry.tags());
        }
        remainingTagEntities.removeAll(filteredOriginalTagEntities);

        final var tagEntities = Stream.ofNullable(candidatesToBeSavedTags)
            .flatMap(List::stream)
            .map(tag -> PushTemplateTagEntity.builder()
                .id(Key.builder().applicationId(updateEntry.applicationId()).name(tag).build())
                .entry(entryEntity)
                .build())
            .collect(Collectors.toSet());

        remainingTagEntities.addAll(tagEntities);

        entryEntity.setTags(remainingTagEntities);
      }

      var updatedEntity = entryRepository.saveAndFlush(entryEntity);

      return toDetailDto(updatedEntity);
    } catch (PersistenceException e) {
      log.debug("Push template entry updating failed; updateEntry: {}", updateEntry, e);
      throw PushException.of(
          "Failed to update push template payload; " + updateEntry,
          ErrorType.PUSH_TEMPLATE_UPDATING_ERROR,
          e);
    }
  }
}
