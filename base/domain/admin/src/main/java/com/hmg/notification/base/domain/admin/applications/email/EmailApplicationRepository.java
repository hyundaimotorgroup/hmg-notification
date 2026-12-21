package com.hmg.notification.base.domain.admin.applications.email;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface EmailApplicationRepository extends JpaRepository<EmailApplicationEntity, UUID> {

  EmailApplicationEntity findByIdAndEnabled(UUID id, Boolean enabled);

  List<EmailApplicationEntity> findByProductIdAndEnabledIsTrue(UUID productId);

  List<EmailApplicationEntity> findByProductIdAndRegionAndEnabledIsTrue(UUID productId, ApplicationRegion region);
}
