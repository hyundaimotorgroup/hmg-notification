package com.hmg.notification.base.domain.whatsapp.template;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import com.hmg.notification.base.common.dto.whatsapp.model.template.WhatsAppTemplateEntry;
import com.hmg.notification.base.common.dto.whatsapp.model.template.WhatsAppTemplatePayloadResult;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.domain.whatsapp.sector.model.entity.WhatsAppResourceSectorEntity;
import com.hmg.notification.base.domain.whatsapp.template.model.dto.CreateWhatsAppTemplateDto;
import com.hmg.notification.base.domain.whatsapp.template.model.dto.SearchWhatsAppTemplateDto;
import com.hmg.notification.base.domain.whatsapp.template.model.dto.UpdateWhatsAppTemplateDto;
import com.hmg.notification.base.domain.whatsapp.template.model.dto.UpdateWhatsAppTemplateStatusDto;
import com.hmg.notification.base.domain.whatsapp.template.model.dto.WhatsAppTemplateDto;
import com.hmg.notification.base.domain.whatsapp.template.model.dto.WhatsAppTemplateEntryDto;
import com.hmg.notification.base.domain.whatsapp.template.model.entity.WhatsAppTemplateEntryEntity;
import com.hmg.notification.base.domain.whatsapp.template.model.entity.WhatsAppTemplatePayloadEntity;
import com.hmg.notification.base.domain.whatsapp.template.model.entity.WhatsAppTemplatePayloadEntity.TemplateUniqueKey;
import com.hmg.notification.base.domain.whatsapp.template.model.entity.WhatsAppTemplatePayloadWithEntryEntity;
import com.hmg.notification.base.domain.whatsapp.template.model.entity.WhatsAppTemplateSpecs;
import com.hmg.notification.infra.datasource.rdbms.utils.SpecBuilder;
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
public class WhatsAppTemplateService {

  private final WhatsAppTemplateEntryRepository whatsAppTemplateEntryRepository;
  private final WhatsAppTemplatePayloadRepository whatsAppTemplatePayloadRepository;
  private static final String TEMPLATE_ORDER_PROPERTY = "updatedAt";

  @Transactional
  public WhatsAppTemplateEntry createTemplateEntity(
      final UUID productId,
      final UUID applicationId,
      final String sender,
      final Long businessAccountId,
      final CreateWhatsAppTemplateDto createWhatsAppTemplateDto) {
    var entryEntity = whatsAppTemplateEntryRepository.findByProductIdAndApplicationIdAndName(productId, applicationId, createWhatsAppTemplateDto.name());

    if (Objects.isNull(entryEntity)) {
      entryEntity = toTemplateEntryEntity(productId, applicationId, sender, businessAccountId, createWhatsAppTemplateDto);

      whatsAppTemplateEntryRepository.save(entryEntity);
    }
    return toWhatsAppTemplateEntryDto(entryEntity);
  }

  @Transactional
  public WhatsAppTemplatePayloadResult createTemplatePayloadEntity(
      final WhatsAppTemplateEntry entryDto,
      final String vendorTemplateId,
      final String status,
      final CreateWhatsAppTemplateDto createWhatsAppTemplateDto) {
    var payloadEntity = whatsAppTemplatePayloadRepository.findByUniqueKeyAndProductIdAndApplicationId(TemplateUniqueKey.builder()
        .id(entryDto.id())
        .language(createWhatsAppTemplateDto.language().code())
        .build(), entryDto.productId(), entryDto.applicationId());

    if (Objects.nonNull(payloadEntity)) {
      throw AdminException.of(ErrorType.WHATSAPP_TEMPLATE_ALREADY_REGISTERED.getMessage(), ErrorType.WHATSAPP_TEMPLATE_ALREADY_REGISTERED);
    }

    var payload = toTemplatePayloadEntity(entryDto, createWhatsAppTemplateDto, vendorTemplateId, status);

    var savedPayload = whatsAppTemplatePayloadRepository.save(payload);

    return toWhatsAppTemplateDto(savedPayload);
  }

  @Transactional
  public WhatsAppTemplatePayloadResult updateTemplate(
      final UUID productId,
      final UUID applicationId,
      final UUID templateId,
      final WhatsAppTemplateLanguage language,
      final UpdateWhatsAppTemplateDto updateWhatsAppTemplateDto) {
    var payloadEntity = whatsAppTemplatePayloadRepository.findByUniqueKeyAndProductIdAndApplicationId(TemplateUniqueKey.builder()
        .id(templateId)
        .language(language.code())
        .build(), productId, applicationId);

    if (Objects.isNull(payloadEntity)) {
      throw AdminException.of(ErrorType.WHATSAPP_TEMPLATE_LOAD_ERROR.getMessage(), ErrorType.WHATSAPP_TEMPLATE_LOAD_ERROR);
    }

    payloadEntity.setCategory(updateWhatsAppTemplateDto.category());
    payloadEntity.setLabel(updateWhatsAppTemplateDto.label());

    var savedPayloadEntity = whatsAppTemplatePayloadRepository.save(payloadEntity);

    return toWhatsAppTemplateDto(savedPayloadEntity);
  }

  @Transactional
  public WhatsAppTemplatePayloadResult updateTemplateStatus(
      final String vendorTemplateId,
      final UpdateWhatsAppTemplateStatusDto whatsAppTemplateStatusDto) {
    var payloadEntity = whatsAppTemplatePayloadRepository.findByVendorTemplateId(vendorTemplateId);

    // Skip updating if entity does not exist
    if (Objects.isNull(payloadEntity)) {
      log.warn("Failed to update WhatsApp template status because not exist payload. vendorTemplateId: {}, whatsAppTemplateStatusDto: {}", vendorTemplateId, whatsAppTemplateStatusDto);
      return null;
    }

    var entity = whatsAppTemplateEntryRepository.findByIdAndProductIdAndApplicationId(payloadEntity.getUniqueKey().getId(), payloadEntity.getProductId(), payloadEntity.getApplicationId());

    switch (whatsAppTemplateStatusDto.type()) {
      case TEMPLATE_STATUS_UPDATE -> {
        payloadEntity.setStatus(whatsAppTemplateStatusDto.newStatus());
        payloadEntity.setStatusReason(whatsAppTemplateStatusDto.reason());
      }
      case TEMPLATE_CATEGORY_UPDATE -> {
        payloadEntity.setCategory(whatsAppTemplateStatusDto.newCategory());
        entity.setCategory(whatsAppTemplateStatusDto.newCategory());
      }
      case TEMPLATE_QUALITY_UPDATE -> payloadEntity.setQuality(whatsAppTemplateStatusDto.newQualityScore());
    }

    whatsAppTemplatePayloadRepository.save(payloadEntity);
    whatsAppTemplateEntryRepository.save(entity);

    return toWhatsAppTemplateDto(payloadEntity);
  }

  @Transactional(readOnly = true)
  public WhatsAppTemplateEntry getTemplateEntity(
      final UUID productId,
      final UUID applicationId,
      final UUID templateId) {
    var entryEntity = whatsAppTemplateEntryRepository.findByIdAndProductIdAndApplicationId(templateId, productId, applicationId);

    if (Objects.isNull(entryEntity)) {
      throw AdminException.of(ErrorType.WHATSAPP_TEMPLATE_LOAD_ERROR.getMessage(), ErrorType.WHATSAPP_TEMPLATE_LOAD_ERROR);
    }

    return toWhatsAppTemplateEntryDto(entryEntity);
  }

  @Transactional(readOnly = true)
  public Slice<WhatsAppTemplateDto> getTemplateList(final UUID productId, final SearchWhatsAppTemplateDto searchWhatsAppTemplate) {
    final var pageRequest = PageRequest.of(searchWhatsAppTemplate.page(), searchWhatsAppTemplate.size(), Sort.by(Sort.Order.desc(TEMPLATE_ORDER_PROPERTY)));
    final var spec = SpecBuilder.builder(WhatsAppTemplatePayloadWithEntryEntity.class)
        .ifNonNull(productId, WhatsAppTemplateSpecs::equalProductId)
        .ifNonNull(searchWhatsAppTemplate.businessAccountId(), WhatsAppTemplateSpecs::equalBusinessAccountId)
        .ifNonNull(searchWhatsAppTemplate.sender(), WhatsAppTemplateSpecs::equalSender)
        .ifNonNull(searchWhatsAppTemplate.name(), WhatsAppTemplateSpecs::equalName)
        .ifNonNull(searchWhatsAppTemplate.status(), WhatsAppTemplateSpecs::equalStatus)
        .ifNonNull(searchWhatsAppTemplate.label(), WhatsAppTemplateSpecs::equalLabel)
        .build();

    var entryEntities = whatsAppTemplatePayloadRepository.findAll(spec, searchWhatsAppTemplate.sectors(), pageRequest);

    return entryEntities.map(
        WhatsAppTemplateService::toWhatsAppTemplateDto
    );
  }

  @Transactional(readOnly = true)
  public long getTemplatesCount(final UUID productId, final SearchWhatsAppTemplateDto searchWhatsAppTemplate) {
    final var spec = SpecBuilder.builder(WhatsAppTemplatePayloadWithEntryEntity.class)
        .ifNonNull(productId, WhatsAppTemplateSpecs::equalProductId)
        .ifNonNull(searchWhatsAppTemplate.businessAccountId(), WhatsAppTemplateSpecs::equalBusinessAccountId)
        .ifNonNull(searchWhatsAppTemplate.sender(), WhatsAppTemplateSpecs::equalSender)
        .ifNonNull(searchWhatsAppTemplate.name(), WhatsAppTemplateSpecs::equalName)
        .ifNonNull(searchWhatsAppTemplate.status(), WhatsAppTemplateSpecs::equalStatus)
        .ifNonNull(searchWhatsAppTemplate.label(), WhatsAppTemplateSpecs::equalLabel)
        .build();

    return whatsAppTemplatePayloadRepository.countAll(spec, searchWhatsAppTemplate.sectors());
  }

  @Transactional(readOnly = true)
  @Cacheable(value = "whatsAppTemplate", cacheManager = "cacheManager")
  public WhatsAppTemplatePayloadResult getTemplate(
      final UUID productId,
      final UUID applicationId,
      final UUID templateId,
      final WhatsAppTemplateLanguage language) {
    var payloadEntity = whatsAppTemplatePayloadRepository.findByUniqueKeyAndProductIdAndApplicationId(TemplateUniqueKey.builder()
        .id(templateId)
        .language(language.code())
        .build(), productId, applicationId);

    if (Objects.isNull(payloadEntity)) {
      throw AdminException.of(ErrorType.WHATSAPP_TEMPLATE_LOAD_ERROR.getMessage(), ErrorType.WHATSAPP_TEMPLATE_LOAD_ERROR);
    }

    return toWhatsAppTemplateDto(payloadEntity);
  }

  @Transactional
  public void deleteTemplate(
      final UUID productId,
      final UUID applicationId,
      final UUID templateId) {
    var entryEntity = whatsAppTemplateEntryRepository.findByIdAndProductIdAndApplicationId(templateId, productId, applicationId);

    if (Objects.isNull(entryEntity)) {
      throw AdminException.of(ErrorType.WHATSAPP_TEMPLATE_LOAD_ERROR.getMessage(), ErrorType.WHATSAPP_TEMPLATE_LOAD_ERROR);
    }

    whatsAppTemplateEntryRepository.delete(entryEntity);
    whatsAppTemplatePayloadRepository.deleteAllByTemplateId(templateId);
  }

  public static WhatsAppTemplateEntryEntity toTemplateEntryEntity(final UUID productId,
      final UUID applicationId,
      final String sender,
      final Long businessAccountId,
      final CreateWhatsAppTemplateDto createWhatsAppTemplateDto) {
    return WhatsAppTemplateEntryEntity.builder()
        .productId(productId)
        .applicationId(applicationId)
        .sender(sender)
        .name(createWhatsAppTemplateDto.name())
        .category(createWhatsAppTemplateDto.category())
        .businessAccountId(businessAccountId)
        .build();
  }

  public static WhatsAppTemplatePayloadEntity toTemplatePayloadEntity(
      final WhatsAppTemplateEntry entryDto,
      final CreateWhatsAppTemplateDto createWhatsAppTemplateDto,
      final String vendorTemplateId,
      final String status) {
    return WhatsAppTemplatePayloadEntity.builder()
        .uniqueKey(WhatsAppTemplatePayloadEntity.TemplateUniqueKey.builder()
            .id(entryDto.id())
            .language(createWhatsAppTemplateDto.language().code())
            .build())
        .productId(entryDto.productId())
        .applicationId(entryDto.applicationId())
        .sender(entryDto.sender())
        .name(createWhatsAppTemplateDto.name())
        .category(createWhatsAppTemplateDto.category())
        .label(createWhatsAppTemplateDto.label())
        .description(createWhatsAppTemplateDto.description())
        .vendorTemplateId(vendorTemplateId)
        .businessAccountId(entryDto.businessAccountId())
        .status(status)
        .build();
  }

  public static WhatsAppTemplateEntryDto toWhatsAppTemplateEntryDto(final WhatsAppTemplateEntryEntity entryEntity) {
    return WhatsAppTemplateEntryDto.builder()
        .id(entryEntity.getId())
        .productId(entryEntity.getProductId())
        .applicationId(entryEntity.getApplicationId())
        .sender(entryEntity.getSender())
        .name(entryEntity.getName())
        .category(entryEntity.getCategory())
        .businessAccountId(entryEntity.getBusinessAccountId())
        .sectors(Streams.of(entryEntity.getSectors())
            .map(WhatsAppResourceSectorEntity::getName)
            .collect(Collectors.toSet()))
        .createdAt(entryEntity.getCreatedAt())
        .createdBy(entryEntity.getCreatedBy())
        .updatedAt(entryEntity.getUpdatedAt())
        .updatedBy(entryEntity.getUpdatedBy())
        .build();
  }

  public static WhatsAppTemplateDto toWhatsAppTemplateDto(final WhatsAppTemplatePayloadWithEntryEntity payloadEntity) {
    return WhatsAppTemplateDto.builder()
        .productId(payloadEntity.getProductId())
        .entryId(payloadEntity.getUniqueKey().getId())
        .vendorTemplateId(payloadEntity.getVendorTemplateId())
        .sender(payloadEntity.getSender())
        .businessAccountId(payloadEntity.getBusinessAccountId())
        .name(payloadEntity.getName())
        .category(payloadEntity.getCategory())
        .language(WhatsAppTemplateLanguage.fromCode(payloadEntity.getUniqueKey().getLanguage()))
        .label(payloadEntity.getLabel())
        .description(payloadEntity.getDescription())
        .status(payloadEntity.getStatus())
        .createdAt(payloadEntity.getCreatedAt())
        .createdBy(payloadEntity.getCreatedBy())
        .updatedAt(payloadEntity.getUpdatedAt())
        .updatedBy(payloadEntity.getUpdatedBy())
        .build();
  }


  public static WhatsAppTemplateDto toWhatsAppTemplateDto(final WhatsAppTemplatePayloadEntity payloadEntity) {
    return WhatsAppTemplateDto.builder()
        .productId(payloadEntity.getProductId())
        .entryId(payloadEntity.getUniqueKey().getId())
        .vendorTemplateId(payloadEntity.getVendorTemplateId())
        .sender(payloadEntity.getSender())
        .businessAccountId(payloadEntity.getBusinessAccountId())
        .name(payloadEntity.getName())
        .category(payloadEntity.getCategory())
        .language(WhatsAppTemplateLanguage.fromCode(payloadEntity.getUniqueKey().getLanguage()))
        .label(payloadEntity.getLabel())
        .description(payloadEntity.getDescription())
        .status(payloadEntity.getStatus())
        .statusReason(payloadEntity.getStatusReason())
        .quality(payloadEntity.getQuality())
        .createdAt(payloadEntity.getCreatedAt())
        .createdBy(payloadEntity.getCreatedBy())
        .updatedAt(payloadEntity.getUpdatedAt())
        .updatedBy(payloadEntity.getUpdatedBy())
        .build();
  }
}
