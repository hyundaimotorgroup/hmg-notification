package com.hmg.notification.base.domain.admin.applications.whatsapp;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.model.applications.CreateApplication;
import com.hmg.notification.base.common.dto.admin.model.applications.whatsapp.WhatsAppApplicationResult;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.domain.admin.applications.model.dto.UpdateApplicationMetaDto;
import com.hmg.notification.base.domain.admin.applications.whatsapp.model.dto.WhatsAppApplicationDetailDto;
import com.hmg.notification.base.domain.admin.applications.whatsapp.model.entity.WhatsAppApplicationEntity;
import com.hmg.notification.base.domain.admin.applications.whatsapp.model.entity.WhatsAppApplicationSpecs;
import com.hmg.notification.base.domain.admin.payer.VendorPayerService;
import com.hmg.notification.base.domain.admin.resource.sector.AdminResourceSectorEntity;
import com.hmg.notification.infra.datasource.rdbms.utils.SpecBuilder;
import jakarta.persistence.PersistenceException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Service
public class WhatsAppApplicationService {

  private final WhatsAppApplicationRepository repository;

  private static WhatsAppApplicationDetailDto toDetailDto(final WhatsAppApplicationEntity entity) {
    return WhatsAppApplicationDetailDto.builder()
        .productId(entity.getProductId())
        .applicationId(entity.getId())
        .name(entity.getName())
        .description(entity.getDescription())
        .applicationRegion(entity.getRegion()) // TODO: need to be changed into using 'getApplicationRegion'
        .vendorRegion(entity.getVendorRegion())
        .businessAccountId(entity.getBusinessAccountId())
        .sender(entity.getSender())
        .businessAccountId(entity.getBusinessAccountId())
        .vendorPayer(VendorPayerService.toDetailDto(entity.getVendorPayer()))
        .sectors(Streams.of(entity.getSectors())
            .map(AdminResourceSectorEntity::getName)
            .collect(Collectors.toSet()))
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .build();
  }

  @Transactional
  public WhatsAppApplicationDetailDto create(
      final CreateApplication createApplication,
      final Long businessAccountId,
      final String sender) {
    try {
      var entity =
          WhatsAppApplicationEntity.builder()
              .productId(createApplication.productId())
              .name(createApplication.name())
              .description(createApplication.description())
              .region(createApplication.applicationRegion()) // TODO: need to be deleted
              .applicationRegion(createApplication.applicationRegion())
              .vendorRegion(createApplication.vendorRegion())
              .enabled(true)
              .businessAccountId(businessAccountId)
              .sender(sender)
              .vendorPayer(VendorPayerService.toEntity(createApplication.vendorPayer().payerId(), createApplication.vendorPayer()))
              .build();

      var insertedEntity = repository.save(entity);

      return toDetailDto(insertedEntity);
    } catch (PersistenceException e) {
      log.debug("WhatsApp application creation failed; createApplication: {}", createApplication, e);
      throw AdminException.of(
          "Failed to create WhatsApp application; " + createApplication,
          ErrorType.WHATSAPP_APPLICATION_CREATING_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  @Cacheable(key = "#applicationId", value = "whatsAppApplication", cacheManager = "longTermCacheManager")
  public WhatsAppApplicationResult getFromId(final UUID applicationId) {
    try {
      var entity = repository.findByIdAndEnabled(applicationId, true);

      if (entity == null) {
        throw AdminException.of(
            "Failed to load WhatsApp application; " + applicationId,
            ErrorType.WHATSAPP_APPLICATION_LOAD_ERROR);
      }

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      log.debug("WhatsApp application load failed ; applicationId: {}", applicationId, e);
      throw AdminException.of(
          "Failed to load WhatsApp application; " + applicationId,
          ErrorType.WHATSAPP_APPLICATION_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public List<WhatsAppApplicationDetailDto> getFromProductId(
      final UUID productId,
      final String businessAccountId,
      final ApplicationRegion region) {
    try {
      final var spec = SpecBuilder.builder(WhatsAppApplicationEntity.class)
          .ifNonNull(productId, WhatsAppApplicationSpecs::equalProductId)
          .ifNonNull(businessAccountId, WhatsAppApplicationSpecs::equalBusinessAccountId)
          .ifNonNull(region, WhatsAppApplicationSpecs::equalRegion)
          .ifNonNull(true, WhatsAppApplicationSpecs::equalEnabled)
          .build();

      var entities = repository.findAll(spec);
      if (entities == null) {
        entities = List.of();
      }

      return entities.stream().map(WhatsAppApplicationService::toDetailDto).toList();
    } catch (PersistenceException e) {
      log.debug("WhatsApp application load failed ; applicationId: {}", productId, e);
      throw AdminException.of(
          "Failed to load WhatsApp application; " + productId,
          ErrorType.WHATSAPP_APPLICATION_LOAD_ERROR,
          e);
    }
  }

  @Transactional
  @CacheEvict(key = "#applicationId", value = "whatsAppApplication", cacheManager = "longTermCacheManager")
  public WhatsAppApplicationResult disable(final UUID applicationId) {
    try {
      var entity = repository.findById(applicationId).orElse(null);

      if (entity == null) {
        throw AdminException.of(ErrorType.ADMIN_PRODUCT_LOAD_ERROR.getMessage(), ErrorType.ADMIN_PRODUCT_LOAD_ERROR);
      }

      entity.setEnabled(false);
      var updatedEntity = repository.save(entity);

      return toDetailDto(updatedEntity);
    } catch (PersistenceException e) {
      log.debug("WhatsApp application disabling failed; applicationId: {}", applicationId, e);
      throw AdminException.of(
          "Failed to disable WhatsApp application; " + applicationId,
          ErrorType.WHATSAPP_APPLICATION_DISABLING_ERROR,
          e);
    }
  }

  @Transactional
  @CachePut(key = "#applicationId", value = "whatsAppApplication", cacheManager = "longTermCacheManager")
  public WhatsAppApplicationDetailDto updateMeta(
      final UUID applicationId, final UpdateApplicationMetaDto updateMeta) {
    try {
      var entity = repository.findById(applicationId).orElse(null);

      if (entity == null) {
        throw AdminException.of(ErrorType.ADMIN_PRODUCT_LOAD_ERROR.getMessage(), ErrorType.ADMIN_PRODUCT_LOAD_ERROR);
      }

      if (StringUtils.isNotBlank(updateMeta.name())) {
        entity.setName(updateMeta.name());
      }

      if (StringUtils.isNotBlank(updateMeta.description())) {
        entity.setDescription(updateMeta.description());
      }

      if (updateMeta.region() != null) {
        entity.setRegion(updateMeta.region()); // TODO: need to be deleted
        entity.setApplicationRegion(updateMeta.region());
      }

      var updatedEntity = repository.save(entity);

      return toDetailDto(updatedEntity);
    } catch (PersistenceException e) {
      log.debug(
          "WhatsApp application update meta failed; applicationId: {}, updateMeta: {}",
          applicationId,
          updateMeta,
          e);
      throw AdminException.of(
          "Failed to update WhatsApp application meta; " + applicationId + ", " + updateMeta,
          ErrorType.WHATSAPP_APPLICATION_UPDATING_ERROR,
          e);
    }
  }
}
