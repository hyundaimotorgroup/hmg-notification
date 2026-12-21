package com.hmg.notification.base.domain.push.device;

import com.hmg.notification.base.common.dto.push.enumerate.PushCredentialType;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.PushException;
import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.common.dto.push.model.device.PushDeviceWithAliasesResult;
import com.hmg.notification.base.domain.push.device.model.dto.CreatePushDeviceDto;
import com.hmg.notification.base.domain.push.device.model.dto.PushDeviceDetailDto;
import com.hmg.notification.base.domain.push.device.model.dto.PushDeviceWithAliasDetailDto;
import com.hmg.notification.base.domain.push.device.model.dto.SafeSearchByAliasDto;
import com.hmg.notification.base.domain.push.device.model.dto.SafeSearchByApplicationIdDto;
import com.hmg.notification.base.domain.push.device.model.dto.SafeSearchByDeviceIdAndAliasDto;
import com.hmg.notification.base.domain.push.device.model.dto.SafeSearchByDeviceIdDto;
import com.hmg.notification.base.domain.push.device.model.dto.SafeSearchByTokenDto;
import com.hmg.notification.base.domain.push.device.model.dto.UpdateDeviceDto;
import jakarta.persistence.PersistenceException;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class PushDeviceService {

  private final PushDeviceRepository deviceRepository;
  private final PushAliasRepository aliasRepository;
  private final PushMappingRepository mappingRepository;

  PushDeviceService(
      @NonNull final PushDeviceRepository pushDeviceRepository,
      @NonNull final PushAliasRepository pushAliasRepository,
      @NonNull final PushMappingRepository pushMappingRepository) {
    this.deviceRepository = pushDeviceRepository;
    this.aliasRepository = pushAliasRepository;
    this.mappingRepository = pushMappingRepository;
  }

  private static PushDeviceDetailDto toDetailDto(@NonNull final PushDeviceEntity entity) {
    return PushDeviceDetailDto.builder()
        .token(entity.getToken())
        .applicationId(entity.getApplicationId())
        .awsEndpointArn(entity.getAwsEndpointArn())
        .platform(EnumUtils.getEnumIgnoreCase(PlatformType.class, entity.getPlatform()))
        .pushCredential(EnumUtils.getEnumIgnoreCase(PushCredentialType.class, entity.getPushCredential()))
        .locale(entity.getLocale())
        .deviceId(entity.getDeviceId())
        .token(entity.getToken())
        .deviceUuid(entity.getDeviceUuid())
        .os(entity.getOs())
        .osVersion(entity.getOsVersion())
        .appVersion(entity.getAppVersion())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .build();
  }

  private static PushDeviceWithAliasDetailDto toDetailDto(@NonNull final PushDeviceEntity entity, @NonNull final List<PushMappingEntity> mappings) {
    return PushDeviceWithAliasDetailDto.builder()
        .token(entity.getToken())
        .applicationId(entity.getApplicationId())
        .awsEndpointArn(entity.getAwsEndpointArn())
        .platform(EnumUtils.getEnumIgnoreCase(PlatformType.class, entity.getPlatform()))
        .locale(entity.getLocale())
        .deviceId(entity.getDeviceId())
        .token(entity.getToken())
        .deviceUuid(entity.getDeviceUuid())
        .os(entity.getOs())
        .osVersion(entity.getOsVersion())
        .appVersion(entity.getAppVersion())
        .aliases(mappings.stream()
            .map(PushMappingEntity::getAlias)
            .map(PushAliasEntity::getName)
            .toList()
        )
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .build();
  }

  @Transactional
  public PushDeviceDetailDto saveDevice(final CreatePushDeviceDto createDevice) {
    try {
      var deviceEntity =
          deviceRepository.findByTokenAndApplicationId(
              createDevice.token(), createDevice.applicationId());
      if (Objects.isNull(deviceEntity)) {
        deviceEntity =
            PushDeviceEntity.builder()
                .token(createDevice.token())
                .applicationId(createDevice.applicationId())
                .locale(createDevice.locale())
                .platform(createDevice.platform().name())
                .pushCredential(createDevice.pushCredential() == null ? null : createDevice.pushCredential().name())
                .deviceUuid(createDevice.deviceUuid())
                .os(createDevice.os())
                .osVersion(createDevice.osVersion())
                .appVersion(createDevice.appVersion())
                .awsEndpointArn(createDevice.awsEndpointArn())
                .build();
      } else {
        deviceEntity.setLocale(createDevice.locale());
        deviceEntity.setOsVersion(createDevice.osVersion());
        deviceEntity.setAppVersion(createDevice.appVersion());
      }

      var insertedDeviceEntity = deviceRepository.save(deviceEntity);
      return toDetailDto(insertedDeviceEntity);
    } catch (PersistenceException e) {
      log.debug("Push device saving failed; DB Error; createDevice: {}", createDevice, e);
      throw PushException.of(
          "Failed to save push device; DB error; " + createDevice,
          ErrorType.PUSH_DEVICE_SAVING_ERROR,
          e);
    }
  }

  @Transactional
  public PushDeviceDetailDto saveDevice(
      final UUID applicationId, final UUID deviceId, final UpdateDeviceDto updateDevice) {
    try {
      var deviceEntity = deviceRepository.findByDeviceIdAndApplicationId(deviceId, applicationId);
      if (Objects.isNull(deviceEntity)) {
        log.debug("Push device updating failed; deviceId not found; updateDevice={}", updateDevice);
        throw PushException.of(
            "Failed to update push device; deviceId not found; " + updateDevice,
            ErrorType.PUSH_DEVICE_LOAD_ERROR);
      }
      deviceEntity.setLocale(updateDevice.locale());
      deviceEntity.setOsVersion(updateDevice.osVersion());
      deviceEntity.setAppVersion(updateDevice.appVersion());

      var updatedDeviceEntity = deviceRepository.save(deviceEntity);
      return toDetailDto(updatedDeviceEntity);
    } catch (PersistenceException e) {
      log.debug("Push device saving failed; updateDevice: {}", updateDevice, e);
      throw PushException.of(
          "Failed to save push device; " + updateDevice, ErrorType.PUSH_DEVICE_SAVING_ERROR, e);
    } catch (DataIntegrityViolationException e) {
      log.error(
          "Push device saving failed; Duplicate push token; updateDevice: {}", updateDevice, e);
      throw PushException.of(
          "Failed to save push device; Duplicate push token; " + updateDevice,
          ErrorType.PUSH_DEVICE_SAVING_DUPLICATE_INFORMATION_ERROR,
          e);
    }
  }

  @Transactional
  public PushDeviceDetailDto deleteDevice(final SafeSearchByDeviceIdDto safeSearch) {
    try {
      var pushDeviceEntity =
          deviceRepository.findByDeviceIdAndApplicationId(
              safeSearch.deviceId(), safeSearch.applicationId());
      deviceRepository.deleteByDeviceIdAndApplicationId(
          safeSearch.deviceId(), safeSearch.applicationId());

      return toDetailDto(pushDeviceEntity);
    } catch (PersistenceException e) {
      log.debug("Push device deleting failed; safeSearch: {}", safeSearch, e);
      throw PushException.of(
          "Failed to delete push token; " + safeSearch, ErrorType.PUSH_DEVICE_DELETING_ERROR, e);
    }
  }

  @Transactional(readOnly = true)
  public PushDeviceDetailDto getDevice(final SafeSearchByDeviceIdDto safeSearch) {
    log.debug("safesearch: {}", safeSearch);
    try {
      var pushDeviceEntity =
          deviceRepository.findByDeviceIdAndApplicationId(
              safeSearch.deviceId(), safeSearch.applicationId());
      if (Objects.isNull(pushDeviceEntity)) {
        throw PushException.of("Push device not found", ErrorType.PUSH_DEVICE_NOT_FOUND_ERROR);
      }
      return toDetailDto(pushDeviceEntity);
    } catch (PersistenceException e) {
      log.debug("Push device load failed; safeSearch: {}", safeSearch, e);
      throw PushException.of(
          "Failed to load push device; " + safeSearch, ErrorType.PUSH_DEVICE_LOAD_ERROR, e);
    }
  }

  @Transactional(readOnly = true)
  public PushDeviceDetailDto getDevice(final SafeSearchByTokenDto safeSearch) {
    try {
      var pushDeviceEntity =
          deviceRepository.findByTokenAndApplicationId(
              safeSearch.token(), safeSearch.applicationId());

      return toDetailDto(pushDeviceEntity);
    } catch (PersistenceException e) {
      log.debug("Push device load failed; safeSearch: {}", safeSearch, e);
      throw PushException.of(
          "Failed to load push device; " + safeSearch, ErrorType.PUSH_DEVICE_LOAD_ERROR, e);
    }
  }

  @Transactional(readOnly = true)
  public Slice<PushDeviceWithAliasesResult> getDevicesWithAliases(final SafeSearchByApplicationIdDto safeSearch) {
    try {
      var deviceEntities = deviceRepository.findAllByApplicationId(safeSearch.applicationId(), safeSearch.pageRequest());
      var deviceIds = deviceEntities.stream()
          .map(PushDeviceEntity::getDeviceId)
          .toList();
      var mappingEntities = mappingRepository.findByApplicationIdAndDeviceIdIn(safeSearch.applicationId(), deviceIds);
      var mappingEntitiesByDevice = mappingEntities.stream()
          .collect(Collectors.groupingBy(PushMappingEntity::getDevice));
      return deviceEntities.map(
          deviceEntity -> {
            var deviceMappingEntities = mappingEntitiesByDevice.getOrDefault(deviceEntity, List.of());
            return toDetailDto(deviceEntity, deviceMappingEntities);
          });
    } catch (PersistenceException e) {
      log.debug("Push devices load failed; safeSearch: {}", safeSearch, e);
      throw PushException.of(
          "Failed to load push devices: " + safeSearch, ErrorType.PUSH_DEVICES_LOAD_ERROR, e);
    }
  }

  @Transactional(readOnly = true)
  public PushDeviceWithAliasDetailDto getDeviceWithAliases(final SafeSearchByDeviceIdDto safeSearch) {
    try {
      var deviceEntity = deviceRepository.findByDeviceIdAndApplicationId(safeSearch.deviceId(), safeSearch.applicationId());
      if (deviceEntity == null) {
        return null;
      }
      var deviceMappingEntities = mappingRepository.findByApplicationIdAndDeviceIdIn(safeSearch.applicationId(), List.of(safeSearch.deviceId()));
      return toDetailDto(deviceEntity, deviceMappingEntities);
    } catch (PersistenceException e) {
      log.debug("Push device load failed; safeSearch: {}", safeSearch, e);
      throw PushException.of(
          "Failed to load push device: " + safeSearch, ErrorType.PUSH_DEVICE_LOAD_ERROR, e);
    }
  }

  @Transactional(readOnly = true)
  public Slice<PushDeviceWithAliasesResult> getDevicesWithAliases(final SafeSearchByAliasDto safeSearch) {
    try {
      var aliasEntity = aliasRepository.findByApplicationIdAndName(safeSearch.applicationId(), safeSearch.alias());
      var matchedMappingEntities = mappingRepository.findByApplicationIdAndAliasId(
          safeSearch.applicationId(),
          aliasEntity.getAliasId(),
          safeSearch.pageRequest());
      var deviceEntities = matchedMappingEntities.map(PushMappingEntity::getDevice);
      var fullMappingEntities = mappingRepository.findByApplicationIdAndDeviceIdIn(
          safeSearch.applicationId(),
          deviceEntities.map(PushDeviceEntity::getDeviceId).toList());
      var mappingEntitiesByDevice = fullMappingEntities.stream()
          .collect(Collectors.groupingBy(PushMappingEntity::getDevice));
      return deviceEntities.map(
          deviceEntity -> {
            var deviceMappingEntities = mappingEntitiesByDevice.getOrDefault(deviceEntity, List.of());
            return toDetailDto(deviceEntity, deviceMappingEntities);
          });
    } catch (PersistenceException e) {
      log.debug("Push device load failed; safeSearch: {}", safeSearch, e);
      throw PushException.of(
          "Failed to load push device: " + safeSearch, ErrorType.PUSH_DEVICE_LOAD_ERROR, e);
    }
  }

  @Transactional(readOnly = true)
  public List<PushDeviceDetailDto> getDeviceOfAlias(final SafeSearchByAliasDto safeSearch) {
    try {
      var mappingEntities = mappingRepository.findByApplicationIdAndAlias(
          safeSearch.applicationId(),
          safeSearch.alias());
      var pushDeviceEntities = Streams.of(mappingEntities)
          .map(PushMappingEntity::getDevice)
          .toList();

      return pushDeviceEntities.stream().map(PushDeviceService::toDetailDto).toList();
    } catch (PersistenceException e) {
      log.debug("Push devices load failed; safeSearch: {}", safeSearch, e);
      throw PushException.of(
          "Failed to load push devices: " + safeSearch, ErrorType.PUSH_DEVICES_LOAD_ERROR, e);
    }
  }

  public Set<String> getMappingOfDevice(final UUID applicationId, final UUID deviceId) {
    try {
      final var entities = mappingRepository.findByApplicationIdAndDeviceId(
          applicationId, deviceId);
      return Streams.of(entities)
          .map(PushMappingEntity::getAlias)
          .map(PushAliasEntity::getName)
          .collect(Collectors.toSet());
    } catch (PersistenceException e) {
      log.debug(
          "Push mapping load failed; applicationId: {} deviceId: {}", applicationId,
          deviceId);
      throw PushException.of(
          "Failed to load push mapping: " + applicationId + ", " + deviceId,
          ErrorType.PUSH_DEVICE_MAPPING_ERROR, e);
    }
  }

  @Transactional
  public void createMapping(
      final UUID productId, final UUID applicationId, final UUID deviceId,
      final String alias) {
    try {
      final var deviceEntity =
          deviceRepository.findByDeviceIdAndApplicationId(deviceId, applicationId);
      if (Objects.isNull(deviceEntity)) {
        log.debug(
            "Push device load failed; applicationId: {} deviceId: {}", applicationId,
            deviceId);
        throw PushException.of(
            "Failed to load push device: " + applicationId + ", " + deviceId,
            ErrorType.PUSH_DEVICE_LOAD_ERROR);
      }

      PushAliasEntity aliasEntity = aliasRepository.findByApplicationIdAndName(
          applicationId,
          alias);
      if (Objects.isNull(aliasEntity)) {
        try {
          aliasEntity = aliasRepository.saveAndFlush(
              PushAliasEntity.builder()
                  .name(alias)
                  .productId(productId)
                  .applicationId(applicationId)
                  .build());
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
          log.debug(
              "Push alias is already defined; applicationId: {} alias: {}",
              applicationId,
              alias);
          throw PushException.of(
              "Failed to insert alias; applicationId: " + applicationId + ", " + alias,
              ErrorType.PUSH_DEVICE_MAPPING_ERROR,
              e);
        }
      }

      if (!mappingRepository.existsByApplicationIdAndAliasAndDevice(applicationId, aliasEntity, deviceEntity)) {
        try {
          mappingRepository.save(PushMappingEntity.builder()
              .productId(productId)
              .applicationId(applicationId)
              .device(deviceEntity)
              .alias(aliasEntity)
              .build());
        } catch (ConstraintViolationException | DataIntegrityViolationException e) {
          log.debug(
              "Push mapping is already defined; applicationId: {} deviceId: {} aliasId: {}",
              applicationId, deviceId, aliasEntity.getAliasId(), e);
          throw PushException.of(
              "Failed to insert alias; applicationId: " + applicationId + ", " + alias,
              ErrorType.PUSH_DEVICE_MAPPING_ERROR,
              e);
        }
      }
    } catch (PersistenceException e) {
      log.debug(
          "Push alias mapping failed; applicationId: {} deviceId: {} alias: {}",
          applicationId, deviceId, alias);
      throw PushException.of(
          "Failed to map device and alias: " + deviceId + ", " + alias,
          ErrorType.PUSH_DEVICE_MAPPING_ERROR, e);
    }
  }

  @Transactional
  public void deleteMapping(final SafeSearchByDeviceIdDto safeSearch) {
    try {
      var mappingEntities = mappingRepository.findByApplicationIdAndDeviceId(
          safeSearch.applicationId(), safeSearch.deviceId());
      mappingRepository.deleteAll(mappingEntities);
    } catch (PersistenceException e) {
      log.debug("Push mapping delete failed; safeSearch: {}", safeSearch, e);
      throw PushException.of(
          "Failed to delete push mapping: " + safeSearch, ErrorType.PUSH_DEVICE_UNMAPPING_ERROR, e);
    }
  }

  @Transactional
  public void deleteMapping(final SafeSearchByAliasDto safeSearch) {
    try {
      var mappingEntities = mappingRepository.findByApplicationIdAndAlias(
          safeSearch.applicationId(), safeSearch.alias());
      mappingRepository.deleteAll(mappingEntities);
    } catch (PersistenceException e) {
      log.debug("Push mapping delete failed; safeSearch: {}", safeSearch, e);
      throw PushException.of(
          "Failed to delete push mapping: " + safeSearch, ErrorType.PUSH_DEVICE_UNMAPPING_ERROR, e);
    }
  }

  @Transactional
  public void deleteMapping(final SafeSearchByDeviceIdAndAliasDto safeSearch) {
    try {
      var mappingEntities = mappingRepository.findByApplicationIdAndDeviceIdAndAlias(
          safeSearch.applicationId(), safeSearch.deviceId());
      mappingRepository.deleteAll(mappingEntities);
    } catch (PersistenceException e) {
      log.debug("Push mapping delete failed; safeSearch: {}", safeSearch, e);
      throw PushException.of(
          "Failed to delete push mapping: " + safeSearch, ErrorType.PUSH_DEVICE_UNMAPPING_ERROR, e);
    }
  }
}
