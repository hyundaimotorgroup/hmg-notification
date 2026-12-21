package com.hmg.notification.base.domain.admin.resource.owner;

import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.resource.owner.enumerate.ResourceType;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.domain.admin.resource.owner.model.dto.ResourceOwnerDetailDto;
import jakarta.persistence.PersistenceException;
import java.util.List;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.stereotype.Service;

@Service
public class ResourceOwnerService {

  private final ResourceOwnerRepository repository;

  ResourceOwnerService(ResourceOwnerRepository repository) {
    this.repository = repository;
  }

  public List<ResourceOwnerDetailDto> get(
      final ResourceType resourceType,
      final VendorType vendor) {
    try {
      final var entities = repository.findByResourceTypeAndVendor(resourceType, vendor);

      return Streams.of(entities)
          .map(ResourceOwnerEntity::toDetailDto)
          .toList();
    } catch (final PersistenceException e) {
      throw AdminException.of(
          "Failed to get resource owners",
          ErrorType.RESOURCE_OWNER_LOAD_ERROR,
          e);
    }
  }

}
