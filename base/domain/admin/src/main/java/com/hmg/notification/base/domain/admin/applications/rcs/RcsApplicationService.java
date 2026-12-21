package com.hmg.notification.base.domain.admin.applications.rcs;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.model.applications.CreateApplication;
import com.hmg.notification.base.common.dto.admin.model.applications.rcs.RcsApplicationResult;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsSenderUseCase;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.domain.admin.applications.model.dto.UpdateApplicationMetaDto;
import com.hmg.notification.base.domain.admin.applications.rcs.model.RcsApplicationRepository;
import com.hmg.notification.base.domain.admin.applications.rcs.model.dto.RcsApplicationDetailDto;
import com.hmg.notification.base.domain.admin.applications.rcs.model.entity.RcsApplicationEntity;
import com.hmg.notification.base.domain.admin.applications.rcs.model.entity.RcsApplicationSpecs;
import com.hmg.notification.base.domain.admin.payer.VendorPayerService;
import com.hmg.notification.base.domain.admin.resource.sector.AdminResourceSectorEntity;
import com.hmg.notification.infra.datasource.rdbms.utils.SpecBuilder;
import io.micrometer.common.util.StringUtils;
import jakarta.persistence.PersistenceException;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.DefaultTransactionDefinition;

@Slf4j
@Service
@RequiredArgsConstructor
public class RcsApplicationService {

  private final RcsApplicationRepository repository;
  private final DefaultTransactionDefinition defaultTransactionDefinition;

  private static RcsApplicationDetailDto toDetailDto(final RcsApplicationEntity entity) {
    return RcsApplicationDetailDto.builder()
        .productId(entity.getProductId())
        .applicationId(entity.getId())
        .name(entity.getName())
        .description(entity.getDescription())
        .enabled(entity.getEnabled())
        .sender(entity.getSender())
        .brand(entity.getBrand())
        .applicationRegion(entity.getRegion()) // TODO: need to be changed into using 'getApplicationRegion'
        .vendorRegion(entity.getVendorRegion())
        .useCase(entity.getUseCase())
        .sectors(Stream.ofNullable(entity.getSectors())
            .flatMap(Collection::stream)
            .map(AdminResourceSectorEntity::getName)
            .collect(Collectors.toSet()))
        .vendorPayer(VendorPayerService.toDetailDto(entity.getVendorPayer()))
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .build();
  }

  @Transactional
  public RcsApplicationDetailDto create(
      final CreateApplication createApplication,
      final String sender,
      final String brand,
      final RcsSenderUseCase useCase) {
    try {
      var entity = RcsApplicationEntity.builder()
          .productId(createApplication.productId())
          .name(createApplication.name())
          .description(createApplication.description())
          .enabled(true)
          .region(createApplication.applicationRegion()) // TODO: need to be deleted
          .applicationRegion(createApplication.applicationRegion())
          .vendorRegion(createApplication.vendorRegion())
          .sender(sender)
          .brand(brand)
          .useCase(useCase)
          .vendorPayer(VendorPayerService.toEntity(createApplication.vendorPayer().payerId(), createApplication.vendorPayer()))
          .build();

      var insertedEntity = repository.save(entity);

      return toDetailDto(insertedEntity);
    } catch (PersistenceException e) {
      log.debug("Rcs application creation failed; createApplication: {}", createApplication, e);
      throw AdminException.of(
          "Failed to create RCS application; " + createApplication,
          ErrorType.RCS_APPLICATION_CREATING_ERROR,
          e
      );
    }
  }

  @Transactional(readOnly = true)
  @Cacheable(key = "#applicationId", value = "rcsApplication", cacheManager = "longTermCacheManager")
  public RcsApplicationResult getFromId(
      final UUID applicationId
  ) {
    try {
      var entity = repository.findByIdAndEnabled(applicationId, true);

      if (entity == null) {
        throw AdminException.of(
            "Failed to load RCS application; " + applicationId,
            ErrorType.RCS_APPLICATION_LOAD_ERROR);
      }

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      log.debug("Rcs application load failed; applicationId : {}", applicationId, e);
      throw AdminException.of(
          "Failed to load RCS application; " + applicationId,
          ErrorType.RCS_APPLICATION_LOAD_ERROR,
          e
      );
    }
  }

  @Transactional(readOnly = true)
  public List<? extends RcsApplicationResult> getSenderList(
      final UUID productId,
      final ApplicationRegion region,
      final Set<String> sectors,
      final String sender,
      final String brand
  ) {
    try {
      final var specs = SpecBuilder.builder(RcsApplicationEntity.class)
          .ifNonNull(productId, RcsApplicationSpecs::equalProductId)
          .ifNonNull(region, RcsApplicationSpecs::equalRegion)
          .ifNonNull(sender, RcsApplicationSpecs::equalSender)
          .ifNonNull(brand, RcsApplicationSpecs::equalBrand)
          .build();

      var entities = repository.findAll(specs, sectors);

      if (entities == null) {
        entities = List.of();
      }

      return entities.stream()
          .map(RcsApplicationService::toDetailDto)
          .toList();
    } catch (PersistenceException e) {
      log.debug("Rcs application load failed; productId : {}", productId, e);
      throw AdminException.of(
          "Failed to load RCS application; " + productId,
          ErrorType.RCS_APPLICATION_LOAD_ERROR,
          e
      );
    }
  }

  @Transactional
  @CachePut(key = "#applicationId", value = "rcsApplication", cacheManager = "longTermCacheManager")
  public RcsApplicationDetailDto updateMeta(
      final UUID applicationId,
      final UpdateApplicationMetaDto updateMeta) {
    try {
      var entity = repository.findById(applicationId).orElse(null);

      if (entity == null) {
        throw AdminException.of(
            ErrorType.RCS_APPLICATION_LOAD_ERROR.getMessage(), ErrorType.RCS_APPLICATION_LOAD_ERROR);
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
      log.debug("Rcs application update meta failed; applicationId: {}, updateMeta: {}"
          , applicationId, updateMeta, e);
      throw AdminException.of(
          "Failed to update RCS application meta; " + applicationId + ", " + updateMeta,
          ErrorType.RCS_APPLICATION_UPDATING_ERROR,
          e
      );
    }
  }

  @Transactional
  @CacheEvict(key = "#applicationId", value = "rcsApplication", cacheManager = "longTermCacheManager")
  public RcsApplicationResult disable(UUID applicationId) {
    try {
      var entity = repository.findById(applicationId).orElse(null);

      if (entity == null) {
        throw AdminException.of(
            ErrorType.RCS_APPLICATION_LOAD_ERROR.getMessage(),
            ErrorType.RCS_APPLICATION_LOAD_ERROR);
      }

      entity.setEnabled(false);
      var updatedEntity = repository.save(entity);

      return toDetailDto(updatedEntity);
    } catch (PersistenceException e) {
      log.debug("Rcs application disabling failed; applicationId: {}", applicationId, e);
      throw AdminException.of(
          "Failed to disabled Rcs application; " + applicationId,
          ErrorType.RCS_APPLICATION_DISABLING_ERROR,
          e
      );
    }
  }
}
