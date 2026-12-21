package com.hmg.notification.base.domain.admin.applications.kakaotalk;

import com.hmg.notification.base.domain.admin.payer.VendorPayerService;
import com.hmg.notification.infra.datasource.redis.aop.cache.RedisCacheable;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.model.applications.CreateApplication;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.KakaotalkException;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkChannelRegistrationStatus;
import com.hmg.notification.base.domain.admin.applications.kakaotalk.model.dto.KakaotalkApplicationDetailDto;
import com.hmg.notification.base.domain.admin.applications.model.dto.UpdateApplicationMetaDto;
import com.hmg.notification.base.domain.admin.resource.sector.AdminResourceSectorEntity;
import jakarta.persistence.PersistenceException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class KakaotalkApplicationService {

  private final KakaotalkApplicationRepository kakaotalkApplicationRepository;

  KakaotalkApplicationService(
      @NonNull final KakaotalkApplicationRepository kakaotalkApplicationRepository) {
    this.kakaotalkApplicationRepository = kakaotalkApplicationRepository;
  }

  private static KakaotalkApplicationDetailDto toDetailDto(
      final KakaotalkApplicationEntity entity) {
    return KakaotalkApplicationDetailDto.builder()
        .productId(entity.getProductId())
        .applicationId(entity.getId())
        .name(entity.getName())
        .description(entity.getDescription())
        .applicationRegion(entity.getRegion()) // TODO: need to be changed into using 'getApplicationRegion'
        .vendorRegion(entity.getVendorRegion())
        .channelId(entity.getChannelId())
        .channelAdminPhoneNumber(entity.getChannelAdminPhoneNumber())
        .channelCategoryCode(entity.getChannelCategoryCode())
        .channelSenderKey(entity.getChannelSenderKey())
        .channelRegistrationStatus(entity.getChannelStatus())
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
  public KakaotalkApplicationDetailDto createApplication(
      final CreateApplication createApplication) {
    try {
      var entity =
          KakaotalkApplicationEntity.builder()
              .productId(createApplication.productId())
              .name(createApplication.name())
              .description(createApplication.description())
              .vendorPayer(VendorPayerService.toEntity(createApplication.vendorPayer().payerId(), createApplication.vendorPayer()))
              .region(createApplication.applicationRegion()) // TODO: need to be deleted
              .applicationRegion(createApplication.applicationRegion())
              .vendorRegion(createApplication.vendorRegion())
              .enabled(true)
              .build();
      var insertedEntity = kakaotalkApplicationRepository.save(entity);

      return toDetailDto(insertedEntity);
    } catch (PersistenceException e) {
      log.debug(
          "Kakaotalk application creation failed; createApplication: {}", createApplication,
          e);
      throw KakaotalkException.of(
          "Failed to create kakaotalk application; " + createApplication,
          ErrorType.KAKAOTALK_APPLICATION_CREATING_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public KakaotalkApplicationDetailDto getFromId(final UUID applicationId) {
    try {
      var entity = kakaotalkApplicationRepository.findByIdAndEnabled(applicationId, true);

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      log.debug("Kakaotalk application load failed; applicationId: {}", applicationId, e);
      throw KakaotalkException.of(
          "Failed to load kakaotalk application; " + applicationId,
          ErrorType.KAKAOTALK_APPLICATION_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public List<KakaotalkApplicationDetailDto> getFromProductId(final UUID productId) {
    try {
      var entities = kakaotalkApplicationRepository.findByProductIdAndEnabledIsTrue(productId);
      if (entities == null) {
        entities = List.of();
      }

      return entities.stream().map(KakaotalkApplicationService::toDetailDto).toList();
    } catch (PersistenceException e) {
      log.debug("Kakaotalk applications load failed; productId: {}", productId, e);
      throw KakaotalkException.of(
          "Failed to load kakaotalk application; " + productId,
          ErrorType.KAKAOTALK_APPLICATIONS_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public List<KakaotalkApplicationDetailDto> getFromProductId(
      final UUID productId,
      final ApplicationRegion region) {
    try {
      var entities = kakaotalkApplicationRepository.findByProductIdAndRegionAndEnabledIsTrue(
          productId,
          region);
      if (entities == null) {
        entities = List.of();
      }

      return entities.stream().map(KakaotalkApplicationService::toDetailDto).toList();
    } catch (PersistenceException e) {
      log.debug("Kakaotalk applications load failed; productId: {}", productId, e);
      throw KakaotalkException.of(
          "Failed to load kakaotalk application; " + productId,
          ErrorType.KAKAOTALK_APPLICATIONS_LOAD_ERROR,
          e);
    }
  }

  @RedisCacheable(key = /*language=SpEL*/ "'application:kakaotalk:' + #applicationId", returnType = KakaotalkApplicationDetailDto.class, readThrough = true)
  @Transactional(readOnly = true)
  public KakaotalkApplicationDetailDto getFromApplicationId(final UUID applicationId) {
    try {
      var entity = kakaotalkApplicationRepository.findById(applicationId).orElse(null);

      if (entity == null) {
        throw KakaotalkException.of(
            ErrorType.KAKAOTALK_APPLICATION_LOAD_ERROR.getMessage(),
            ErrorType.KAKAOTALK_APPLICATION_LOAD_ERROR);
      }

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      log.debug("Kakaotalk application load failed; applicationId: {}", applicationId, e);
      throw KakaotalkException.of(
          "Failed to load kakaotalk application; " + applicationId,
          ErrorType.KAKAOTALK_APPLICATION_LOAD_ERROR,
          e);
    }
  }

  @Transactional
  public KakaotalkApplicationDetailDto disable(final UUID applicationId) {
    try {
      var kakaotalkApplicationEntity = kakaotalkApplicationRepository.findById(applicationId)
          .orElse(null);

      if (kakaotalkApplicationEntity == null) {
        throw KakaotalkException.of(
            ErrorType.KAKAOTALK_APPLICATION_LOAD_ERROR.getMessage(),
            ErrorType.KAKAOTALK_APPLICATION_LOAD_ERROR);
      }

      kakaotalkApplicationEntity.setEnabled(false);
      var updatedKakaotalkApplicationEntity = kakaotalkApplicationRepository.save(
          kakaotalkApplicationEntity);

      return toDetailDto(updatedKakaotalkApplicationEntity);
    } catch (PersistenceException e) {
      log.debug(
          "Kakaotalk application disabling failed; applicationId: {}", applicationId,
          e);
      throw KakaotalkException.of(
          "Failed to disable kakaotalk application; " + applicationId,
          ErrorType.KAKAOTALK_APPLICATION_DISABLING_ERROR,
          e);
    }
  }

  @Transactional
  public KakaotalkApplicationDetailDto updateMeta(
      final UUID applicationId, final UpdateApplicationMetaDto updateMeta) {
    try {
      var entity = kakaotalkApplicationRepository.findById(applicationId).orElse(null);

      if (entity == null) {
        throw KakaotalkException.of(
            ErrorType.KAKAOTALK_APPLICATION_LOAD_ERROR.getMessage(),
            ErrorType.KAKAOTALK_APPLICATION_LOAD_ERROR);
      }

      if (StringUtils.isNotBlank(updateMeta.name())) {
        entity.setName(updateMeta.name());
      }
      if (StringUtils.isNotBlank(updateMeta.description())) {
        entity.setDescription(updateMeta.description());
      }

      var updatedEntity = kakaotalkApplicationRepository.save(entity);

      return toDetailDto(updatedEntity);
    } catch (PersistenceException e) {
      log.debug(
          "Kakaotalk application update failed; applicationId: {} updateMeta: {}",
          applicationId,
          updateMeta,
          e);
      throw KakaotalkException.of(
          "Failed to update kakaotalk application; " + applicationId + ", " + updateMeta,
          ErrorType.KAKAOTALK_APPLICATION_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public KakaotalkApplicationDetailDto updateChannelMeta(
      final UUID applicationId,
      final String channelId,
      final String adminPhoneNumber,
      final String categoryCode) {

    try {
      var entity = kakaotalkApplicationRepository.findById(applicationId).orElse(null);

      if (entity == null) {
        throw KakaotalkException.of(
            ErrorType.KAKAOTALK_APPLICATION_LOAD_ERROR.getMessage(),
            ErrorType.KAKAOTALK_APPLICATION_LOAD_ERROR);
      }

      entity.setChannelId(channelId);
      entity.setChannelAdminPhoneNumber(adminPhoneNumber);
      entity.setChannelCategoryCode(categoryCode);
      entity.setChannelStatus(KakaotalkChannelRegistrationStatus.WAITING_AUTHENTICATION);

      var updatedEntity = kakaotalkApplicationRepository.save(entity);
      return toDetailDto(updatedEntity);
    } catch (PersistenceException e) {
      log.debug(
          "Kakaotalk application update channel failed; applicationId: {} channelId: {} adminPhoneNumber: {} categoryCode: {}",
          applicationId,
          channelId,
          adminPhoneNumber,
          categoryCode,
          e);
      throw KakaotalkException.of(
          "Failed to update kakaotalk application; " + applicationId + ", " + channelId + ", "
          + adminPhoneNumber + ", " + categoryCode,
          ErrorType.KAKAOTALK_APPLICATION_UPDATING_CHANNEL_META_ERROR,
          e);
    }
  }

  @Transactional
  public KakaotalkApplicationDetailDto updateChannelSenderKey(
      final UUID applicationId,
      final String senderKey) {
    try {
      var entity = kakaotalkApplicationRepository.findById(applicationId).orElse(null);

      if (entity == null) {
        throw KakaotalkException.of(
            ErrorType.KAKAOTALK_APPLICATION_LOAD_ERROR.getMessage(),
            ErrorType.KAKAOTALK_APPLICATION_LOAD_ERROR);
      }

      entity.setChannelSenderKey(senderKey);
      entity.setChannelStatus(KakaotalkChannelRegistrationStatus.APPROVED);

      var updatedEntity = kakaotalkApplicationRepository.save(entity);
      return toDetailDto(updatedEntity);
    } catch (PersistenceException e) {
      log.debug(
          "Kakaotalk application update channel failed; applicationId: {} senderKey: {}",
          applicationId,
          senderKey,
          e);
      throw KakaotalkException.of(
          "Failed to update kakaotalk application; " + applicationId + ", " + senderKey,
          ErrorType.KAKAOTALK_APPLICATION_UPDATING_CHANNEL_SENDER_KEY_ERROR,
          e);
    }
  }
}
