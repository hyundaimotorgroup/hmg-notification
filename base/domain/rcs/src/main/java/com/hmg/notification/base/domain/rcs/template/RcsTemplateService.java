package com.hmg.notification.base.domain.rcs.template;

import tools.jackson.core.type.TypeReference;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsTemplateResult;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.RcsException;
import com.hmg.notification.base.common.utils.ObjectMapperUtils;
import com.hmg.notification.base.domain.rcs.sector.model.entity.RcsResourceSectorEntity;
import com.hmg.notification.base.domain.rcs.template.model.dto.CreateRcsTemplateDto;
import com.hmg.notification.base.domain.rcs.template.model.dto.RcsTemplateDetailDto;
import com.hmg.notification.base.domain.rcs.template.model.dto.SearchRcsTemplateDto;
import com.hmg.notification.base.domain.rcs.template.model.dto.UpdateRcsTemplateDto;
import com.hmg.notification.base.domain.rcs.template.model.entity.RcsTemplateEntity;
import com.hmg.notification.base.domain.rcs.template.model.entity.RcsTemplatePayloadEntity;
import com.hmg.notification.base.domain.rcs.template.model.entity.RcsTemplateSpecs;
import com.hmg.notification.infra.datasource.rdbms.utils.SpecBuilder;
import jakarta.persistence.PersistenceException;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Service
public class RcsTemplateService {

  public static final TypeReference<RcsContent> RCS_CONTENT_TYPE_REFERENCE = new TypeReference<>() {
  };

  private static final String TEMPLATE_ORDER_PROPERTY = "updatedAt";

  private final RcsTemplateEntityRepository rcsTemplateEntityRepository;
  private final RcsTemplatePayloadRepository rcsTemplatePayloadRepository;


  @Transactional
  public RcsTemplateResult createTemplate(
      final UUID productId,
      final UUID applicationId,
      final CreateRcsTemplateDto createTemplate) {
    try {
      var entryEntity = toEntryEntity(productId, applicationId, createTemplate);
      var savedEntry = rcsTemplateEntityRepository.save(entryEntity);

      var payloadEntity = toPayloadEntity(savedEntry.getId(), createTemplate);
      var savedPayload = rcsTemplatePayloadRepository.save(payloadEntity);

      return toDetailDto(savedEntry, savedPayload);
    } catch (PersistenceException e) {
      log.debug(
          "Failed to create template; createTemplate: {}",
          createTemplate,
          e);
      throw RcsException.of(
          "Failed to create template; " + createTemplate,
          ErrorType.RCS_TEMPLATE_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public RcsTemplateResult updateTemplate(
      final UUID productId,
      final UUID templateId,
      final UpdateRcsTemplateDto updateRcsTemplateDto) {
    try {
      var entryEntity = rcsTemplateEntityRepository.findByIdAndProductIdAndEnabledIsTrue(templateId, productId);

      if (Objects.isNull(entryEntity)) {
        throw RcsException.of(ErrorType.RCS_TEMPLATE_LOAD_ERROR.getMessage(), ErrorType.RCS_TEMPLATE_LOAD_ERROR);
      }

      entryEntity.setName(updateRcsTemplateDto.name());
      entryEntity.setLabel(updateRcsTemplateDto.label());
      entryEntity.setDescription(updateRcsTemplateDto.description());
      rcsTemplateEntityRepository.save(entryEntity);

      var previousPayload = rcsTemplatePayloadRepository.findByEntryIdAndArchived(templateId, false);
      if (previousPayload != null) {
        previousPayload.setArchived(true);
        rcsTemplatePayloadRepository.save(previousPayload);
      }

      var newPayload = RcsTemplatePayloadEntity.of(
          templateId,
          ObjectMapperUtils.serializedToString(updateRcsTemplateDto.content()),
          updateRcsTemplateDto.contentType());
      var savedPayload = rcsTemplatePayloadRepository.save(newPayload);

      return toDetailDto(entryEntity, savedPayload);
    } catch (PersistenceException e) {
      log.debug("Failed to update template; templateId: {}", templateId, e);
      throw RcsException.of(
          "Failed to update template; " + templateId,
          ErrorType.RCS_TEMPLATE_UPDATING_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public Slice<RcsTemplateDetailDto> getTemplates(
      final UUID productId,
      final SearchRcsTemplateDto searchDto) {
    try {
      final var pageRequest = PageRequest.of(
          searchDto.page(),
          searchDto.size(),
          Sort.by(Sort.Order.desc(TEMPLATE_ORDER_PROPERTY)));

      final var spec = SpecBuilder.builder(RcsTemplatePayloadEntity.class)
          .and(RcsTemplateSpecs.archivedIsFalse())
          .and(RcsTemplateSpecs.enabledIsTrue())
          .ifNonNull(productId, RcsTemplateSpecs::equalProductId)
          .ifNonNull(searchDto.name(), RcsTemplateSpecs::equalName)
          .ifNonNull(searchDto.label(), RcsTemplateSpecs::equalLabel)
          .ifNonNull(searchDto.contentType(), RcsTemplateSpecs::equalContentType)
          .build();

      return rcsTemplatePayloadRepository
          .findAll(spec, searchDto.sectors(), pageRequest)
          .map(RcsTemplateService::toDetailDto);
    } catch (PersistenceException e) {
      log.debug("Rcs template list load failed; productId: {}", productId, e);
      throw RcsException.of(
          "Failed to load RCS template list; " + productId,
          ErrorType.RCS_TEMPLATES_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public long getTemplatesCount(
      final UUID productId,
      final SearchRcsTemplateDto searchDto) {
    final var spec = SpecBuilder.builder(RcsTemplatePayloadEntity.class)
        .and(RcsTemplateSpecs.archivedIsFalse())
        .and(RcsTemplateSpecs.enabledIsTrue())
        .ifNonNull(productId, RcsTemplateSpecs::equalProductId)
        .ifNonNull(searchDto.name(), RcsTemplateSpecs::equalName)
        .ifNonNull(searchDto.label(), RcsTemplateSpecs::equalLabel)
        .ifNonNull(searchDto.contentType(), RcsTemplateSpecs::equalContentType)
        .build();

    return rcsTemplatePayloadRepository.countAll(spec, searchDto.sectors());
  }

  @Transactional(readOnly = true)
  @Cacheable(
      key = "#productId + '-' + #templateId",
      value = "rcsTemplate",
      cacheManager = "cacheManager"
  )
  public RcsTemplateDetailDto getTemplate(UUID productId, UUID templateId) {
    try {
      var entryEntity = rcsTemplateEntityRepository.findByIdAndProductIdAndEnabledIsTrue(templateId, productId);
      var payloadEntity = rcsTemplatePayloadRepository.findByEntryIdAndArchived(templateId, false);

      if (Objects.isNull(entryEntity) || Objects.isNull(payloadEntity)) {
        throw RcsException.of(
            "Active payload not found for template; " + templateId,
            ErrorType.RCS_TEMPLATE_LOAD_ERROR);
      }

      return toDetailDto(entryEntity, payloadEntity);
    } catch (PersistenceException e) {
      log.debug("RCS template load failed; safeSearch: {}", templateId, e);
      throw RcsException.of(
          "Failed to load RCS template; " + templateId,
          ErrorType.RCS_TEMPLATE_LOAD_ERROR,
          e);
    }
  }

  @Transactional
  public void deleteTemplate(
      final UUID productId,
      final UUID templateId) {
    var entryEntity = rcsTemplateEntityRepository.findByIdAndProductId(templateId, productId);

    if (Objects.isNull(entryEntity)) {
      throw RcsException.of(ErrorType.RCS_TEMPLATE_LOAD_ERROR.getMessage(), ErrorType.RCS_TEMPLATE_LOAD_ERROR);
    }

    entryEntity.setEnabled(false);

    rcsTemplateEntityRepository.save(entryEntity);
  }


  public static RcsTemplateEntity toEntryEntity(
      final UUID productId,
      final UUID applicationId,
      final CreateRcsTemplateDto createRcsTemplateDto) {
    return RcsTemplateEntity.of(
        productId,
        applicationId,
        createRcsTemplateDto.name(),
        createRcsTemplateDto.label(),
        createRcsTemplateDto.description(),
        true);
  }

  public static RcsTemplatePayloadEntity toPayloadEntity(
      final UUID entryId,
      final CreateRcsTemplateDto createRcsTemplateDto) {
    return RcsTemplatePayloadEntity.of(
        entryId,
        ObjectMapperUtils.serializedToString(createRcsTemplateDto.content()),
        createRcsTemplateDto.contentType());
  }

  public static RcsTemplateDetailDto toDetailDto(
      final RcsTemplateEntity entry,
      final RcsTemplatePayloadEntity payload) {
    return RcsTemplateDetailDto.of(
        payload.getId(),
        entry.getId(),
        entry.getProductId(),
        entry.getApplicationId(),
        entry.getName(),
        entry.getLabel(),
        entry.getDescription(),
        ObjectMapperUtils.deserialize(RCS_CONTENT_TYPE_REFERENCE, payload.getContentJson()),
        entry.getEnabled(),
        Streams.of(entry.getSectors())
            .map(RcsResourceSectorEntity::getName)
            .collect(Collectors.toSet()),
        entry.getCreatedAt(),
        entry.getCreatedBy(),
        entry.getUpdatedAt(),
        entry.getUpdatedBy()
    );
  }

  public static RcsTemplateDetailDto toDetailDto(
      final RcsTemplatePayloadEntity entity) {
    return toDetailDto(entity.getEntry(), entity);
  }
}