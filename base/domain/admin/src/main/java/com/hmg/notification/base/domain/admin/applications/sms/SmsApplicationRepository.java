package com.hmg.notification.base.domain.admin.applications.sms;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface SmsApplicationRepository extends JpaRepository<SmsApplicationEntity, UUID> {

  SmsApplicationEntity findByIdAndEnabled(UUID id, Boolean enabled);

  List<SmsApplicationEntity> findByProductIdAndEnabledIsTrue(UUID productId);

  List<SmsApplicationEntity> findByProductIdAndRegionAndEnabledIsTrue(UUID productId, ApplicationRegion region);
}
