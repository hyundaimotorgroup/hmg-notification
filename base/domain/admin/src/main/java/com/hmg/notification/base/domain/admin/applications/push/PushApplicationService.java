package com.hmg.notification.base.domain.admin.applications.push;

import com.hmg.notification.base.domain.admin.payer.VendorPayerService;
import com.hmg.notification.infra.datasource.redis.aop.cache.RedisCacheable;
import com.hmg.notification.infra.datasource.redis.aop.cache.enumerate.EvictionMode;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.model.applications.CreateApplication;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.PushException;
import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.domain.admin.applications.model.dto.UpdateApplicationMetaDto;
import com.hmg.notification.base.domain.admin.applications.push.model.dto.PushApplicationDetailDto;
import com.hmg.notification.base.domain.admin.resource.sector.AdminResourceSectorEntity;
import jakarta.persistence.PersistenceException;
import jakarta.validation.Valid;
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
public class PushApplicationService {

  private final PushApplicationRepository pushApplicationRepository;

  PushApplicationService(
      @NonNull final PushApplicationRepository pushApplicationRepository) {
    this.pushApplicationRepository = pushApplicationRepository;
  }

  @Valid
  private static PushApplicationDetailDto toDetailDto(final PushApplicationEntity entity) {
    return PushApplicationDetailDto.builder()
        .applicationId(entity.getId())
        .productId(entity.getProductId())
        .name(entity.getName())
        .description(entity.getDescription())
        .applicationRegion(entity.getRegion()) // TODO: need to be changed into using 'getApplicationRegion'
        .vendorRegion(entity.getVendorRegion())
        .apnsAwsPlatformApplicationArn(entity.getApnsAwsPlatformApplicationArn())
        .gcmAwsPlatformApplicationArn(entity.getGcmAwsPlatformApplicationArn())
        .sectors(Streams.of(entity.getSectors())
            .map(AdminResourceSectorEntity::getName)
            .collect(Collectors.toSet()))
        .apnsSandbox(StringUtils.containsAny(entity.getApnsAwsPlatformApplicationArn(),
            PlatformType.IOS_SANDBOX.getArnKeyword()))
        .vendorPayer(VendorPayerService.toDetailDto(entity.getVendorPayer()))
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .build();
  }

  @Transactional
  public PushApplicationDetailDto create(final CreateApplication createApplication) {
    try {
      var pushApplicationEntity =
          PushApplicationEntity.builder()
              .productId(createApplication.productId())
              .region(createApplication.applicationRegion()) // TODO: need to be deleted
              .applicationRegion(createApplication.applicationRegion())
              .vendorRegion(createApplication.vendorRegion())
              .name(createApplication.name())
              .description(createApplication.description())
              .region(ApplicationRegion.KR) // Initially hard coded
              .enabled(true)
              .vendorPayer(VendorPayerService.toEntity(createApplication.vendorPayer().payerId(), createApplication.vendorPayer()))
              .build();

      var insertedPushApplicationEntity = pushApplicationRepository.save(pushApplicationEntity);

      return toDetailDto(insertedPushApplicationEntity);
    } catch (PersistenceException e) {
      log.debug("Push application creation failed; createApplication: {}", createApplication, e);
      throw PushException.of(
          "Failed to create push application; " + createApplication,
          ErrorType.PUSH_APPLICATION_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public PushApplicationDetailDto disable(final UUID pushApplicationId) {
    try {
      var pushApplicationEntity = pushApplicationRepository.findById(pushApplicationId).orElse(null);

      if (pushApplicationEntity == null) {
        throw PushException.of(ErrorType.PUSH_APPLICATION_LOAD_ERROR.getMessage(), ErrorType.PUSH_APPLICATION_LOAD_ERROR);
      }

      pushApplicationEntity.setEnabled(false);
      var updatedPushApplicationEntity = pushApplicationRepository.save(pushApplicationEntity);

      return toDetailDto(updatedPushApplicationEntity);
    } catch (PersistenceException e) {
      log.debug("Push application disabling failed; applicationId: {}", pushApplicationId, e);
      throw PushException.of(
          "Failed to disable push application; " + pushApplicationId,
          ErrorType.PUSH_APPLICATION_DISABLING_ERROR,
          e);
    }
  }

  @Transactional
  public PushApplicationDetailDto updateMeta(
      final UUID applicationId, final UpdateApplicationMetaDto updatePushApplication) {
    try {
      var pushApplicationEntity = pushApplicationRepository.findById(applicationId).orElse(null);

      if (pushApplicationEntity == null) {
        throw PushException.of(ErrorType.PUSH_APPLICATION_LOAD_ERROR.getMessage(), ErrorType.PUSH_APPLICATION_LOAD_ERROR);
      }

      if (StringUtils.isNotBlank(updatePushApplication.name())) {
        pushApplicationEntity.setName(updatePushApplication.name());
      }
      if (StringUtils.isNotBlank(updatePushApplication.description())) {
        pushApplicationEntity.setDescription(updatePushApplication.description());
      }
      if (updatePushApplication.region() != null) {
        pushApplicationEntity.setRegion(updatePushApplication.region()); // TODO: need to be deleted
        pushApplicationEntity.setApplicationRegion(updatePushApplication.region());
      }

      var updatedPushApplicationEntity = pushApplicationRepository.save(pushApplicationEntity);
      return toDetailDto(updatedPushApplicationEntity);
    } catch (PersistenceException e) {
      log.debug(
          "Push application update failed; applicationId: {} updatePushApplication: {}",
          applicationId,
          updatePushApplication,
          e);
      throw PushException.of(
          "Failed to update push application; " + applicationId + ", " + updatePushApplication,
          ErrorType.PUSH_APPLICATION_UPDATING_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public PushApplicationDetailDto getFromId(final UUID applicationId) {
    try {
      var entity = pushApplicationRepository.findByIdAndEnabled(applicationId, true);
      return toDetailDto(entity);
    } catch (PersistenceException e) {
      log.debug("Push application load failed; applicationId: {}", applicationId, e);
      throw PushException.of(
          "Failed to load push application; " + applicationId,
          ErrorType.PUSH_APPLICATION_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public List<PushApplicationDetailDto> getFromProductId(final UUID productId) {
    try {
      var entities = pushApplicationRepository.findByProductIdAndEnabledIsTrue(productId);
      if (entities == null) {
        entities = List.of();
      }
      return entities.stream().map(PushApplicationService::toDetailDto).toList();
    } catch (PersistenceException e) {
      log.debug("Push application load failed; productId: {}", productId, e);
      throw PushException.of(
          "Failed to load push application; " + productId,
          ErrorType.PUSH_APPLICATION_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public List<PushApplicationDetailDto> getFromProductId(
      final UUID productId,
      final ApplicationRegion region) {
    try {
      var entities = pushApplicationRepository.findByProductIdAndRegionAndEnabledIsTrue(productId, region);
      if (entities == null) {
        entities = List.of();
      }
      return entities.stream().map(PushApplicationService::toDetailDto).toList();
    } catch (PersistenceException e) {
      log.debug("Push application load failed; productId: {}; region: {}", productId, region, e);
      throw PushException.of(
          "Failed to load push application; " + productId + ", " + region,
          ErrorType.PUSH_APPLICATION_LOAD_ERROR,
          e);
    }
  }

  @Transactional
  @RedisCacheable(key = /*language=SpEL*/ "'application:push:' + #applicationId", returnType = PushApplicationDetailDto.class, global = true, eviction = EvictionMode.REFRESH)
  public PushApplicationDetailDto updatePushApplicationApns(
      final UUID applicationId, final String updateArn) {
    try {
      var pushApplicationEntity = pushApplicationRepository.findByIdAndEnabled(applicationId, true);
      pushApplicationEntity.setApnsAwsPlatformApplicationArn(updateArn);
      var savedPushApplicationEntity = pushApplicationRepository.save(pushApplicationEntity);
      return toDetailDto(savedPushApplicationEntity);
    } catch (PersistenceException e) {
      log.debug(
          "Push application update APNS failed; applicationId: {} updateArn: {}",
          applicationId,
          updateArn);
      throw PushException.of(
          "Failed to update APNS ARN; " + applicationId + ", " + updateArn,
          ErrorType.PUSH_APPLICATION_UPDATING_APNS_ERROR,
          e);
    }
  }

  @Transactional
  @RedisCacheable(key = /*language=SpEL*/ "'application:push:' + #applicationId", returnType = PushApplicationDetailDto.class, global = true, eviction = EvictionMode.REFRESH)
  public PushApplicationDetailDto updatePushApplicationGcm(
      final UUID applicationId, final String updateArn) {
    try {
      var pushApplicationEntity = pushApplicationRepository.findByIdAndEnabled(applicationId, true);
      pushApplicationEntity.setGcmAwsPlatformApplicationArn(updateArn);
      var savedPushApplicationEntity = pushApplicationRepository.save(pushApplicationEntity);
      return toDetailDto(savedPushApplicationEntity);
    } catch (PersistenceException e) {
      log.debug(
          "Push application update GCM failed; applicationId: {} updateArn: {}",
          applicationId,
          updateArn);
      throw PushException.of(
          "Failed to update GCM ARN; " + applicationId + ", " + updateArn,
          ErrorType.PUSH_APPLICATION_UPDATING_GCM_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public List<PushApplicationDetailDto> getFromIds(List<UUID> applicationIds) {
    try {
      var entities = pushApplicationRepository.findByIdInAndEnabled(applicationIds, true);
      return entities.stream()
          .map(PushApplicationService::toDetailDto)
          .toList();
    } catch (PersistenceException e) {
      log.debug("Push applications load failed; applicationIds: {}", applicationIds, e);
      throw PushException.of(
          "Failed to load push applications; " + applicationIds,
          ErrorType.PUSH_APPLICATION_LOAD_ERROR,
          e);
    }
  }
}
