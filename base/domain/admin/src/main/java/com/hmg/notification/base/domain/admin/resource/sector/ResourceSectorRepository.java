package com.hmg.notification.base.domain.admin.resource.sector;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import java.util.Collection;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

interface ResourceSectorRepository extends JpaRepository<AdminResourceSectorEntity, Long> {

  @Modifying
  @Transactional
  void deleteByProductIdAndApplicationTypeAndResourceTypeAndResourceId(UUID productId,
      ApplicationType applicationType, SectoredResourceType resourceType, UUID resourceId);

  @Modifying
  @Transactional
  void deleteByProductIdAndApplicationTypeAndResourceTypeAndResourceIdIn(UUID productId,
      ApplicationType applicationType, SectoredResourceType resourceType, Collection<UUID> resourceIds);
}
