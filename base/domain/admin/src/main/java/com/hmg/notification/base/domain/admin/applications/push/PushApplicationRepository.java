package com.hmg.notification.base.domain.admin.applications.push;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface PushApplicationRepository extends JpaRepository<PushApplicationEntity, UUID> {

  PushApplicationEntity findByIdAndEnabled(UUID id, Boolean enabled);

  List<PushApplicationEntity> findByProductIdAndEnabledIsTrue(UUID productId);

  List<PushApplicationEntity> findByProductIdAndRegionAndEnabledIsTrue(UUID productId, ApplicationRegion region);

  List<PushApplicationEntity> findByIdInAndEnabled(List<UUID> applicationIds, Boolean enabled);
}
