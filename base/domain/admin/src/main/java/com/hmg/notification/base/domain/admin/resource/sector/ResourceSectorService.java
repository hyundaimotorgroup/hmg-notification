package com.hmg.notification.base.domain.admin.resource.sector;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.SectorException;
import com.hmg.notification.base.common.dto.sector.SectoredResource;
import com.hmg.notification.base.domain.admin.resource.sector.model.dto.ResourceSectorDetailDto;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ResourceSectorService {

  private final ResourceSectorRepository repository;

  ResourceSectorService(@NonNull final ResourceSectorRepository repository) {
    this.repository = repository;
  }

  public ResourceSectorDetailDto save(
      final SectoredResource resource,
      final String sector) {
    try {
      final var entity = AdminResourceSectorEntity.of(sector, resource);

      final var storedEntity = repository.saveAndFlush(entity);
      
      return AdminResourceSectorEntity.toDetailDto(storedEntity);
    } catch (PersistenceException e) {
      log.debug("Resource sector creation failed; resource: {}", resource, e);
      throw SectorException.of(
          "Failed to create resource sector; " + resource,
          ErrorType.RESOURCE_SECTOR_CREATING_ERROR,
          e
      );
    }
  }

  @Transactional
  public List<ResourceSectorDetailDto> replaceAll(
      final SectoredResource resource,
      final Set<String> sectors) {
    try {
      repository.deleteByProductIdAndApplicationTypeAndResourceTypeAndResourceId(
          resource.productId(),
          resource.applicationType(),
          resource.resourceType(),
          resource.resourceId()
      );

      final var entities = AdminResourceSectorEntity.of(sectors, resource);
  
      final var storedEntities = repository.saveAll(entities);
  
      return AdminResourceSectorEntity.toDetailDtos(storedEntities);
    } catch (PersistenceException e) {
      log.debug("Resource sector replace all failed; resource: {}, sectors: {}",
                resource, sectors, e);
      throw SectorException.of(
          "Failed to replace all resource sectors; " + resource + ", " + sectors,
          ErrorType.RESOURCE_SECTORS_UPDATING_ERROR,
          e
      );
    }
  }

  public void disable(
      final UUID productId,
      final ApplicationType applicationType,
      final SectoredResourceType resourceType,
      final UUID resourceId) {
    try {
      repository.deleteByProductIdAndApplicationTypeAndResourceTypeAndResourceId(
          productId, applicationType, resourceType, resourceId);
    } catch (PersistenceException e) {
      log.debug(
          "Resource sector update as deleted failed; productId: {}, applicationType: {}, resourceType: {}, resourceId: {}",
          productId, applicationType, resourceType, resourceId, e);
      throw SectorException.of(
          "Failed to update resource sector as deleted; " + productId + ", "
              + applicationType + ", " + resourceType + ", " + resourceId,
          ErrorType.RESOURCE_SECTOR_UPDATING_ERROR,
          e
      );
    }
  }

  public void disable(
      final UUID productId,
      final ApplicationType applicationType,
      final SectoredResourceType resourceType,
      final Collection<UUID> resourceIds) {
    try {
      repository.deleteByProductIdAndApplicationTypeAndResourceTypeAndResourceIdIn(
          productId, applicationType, resourceType, resourceIds);
    } catch (PersistenceException e) {
      log.debug(
          "Resource sectors update as deleted failed; productId: {}, applicationType: {}, resourceType: {}, resourceId: {}",
          productId, applicationType, resourceType, resourceIds, e);
      throw SectorException.of(
          "Failed to update multiple resource sector as deleted; " + productId + ", "
              + applicationType + ", " + resourceType + ", " + resourceIds,
          ErrorType.RESOURCE_SECTOR_UPDATING_ERROR,
          e
      );
    }
  }
}
