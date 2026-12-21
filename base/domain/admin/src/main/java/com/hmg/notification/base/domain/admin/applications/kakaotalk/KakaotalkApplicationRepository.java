package com.hmg.notification.base.domain.admin.applications.kakaotalk;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KakaotalkApplicationRepository extends
    JpaRepository<KakaotalkApplicationEntity, UUID> {

  KakaotalkApplicationEntity findByIdAndEnabled(UUID applicationId, Boolean enabled);

  List<KakaotalkApplicationEntity> findByProductIdAndEnabledIsTrue(UUID productId);

  List<KakaotalkApplicationEntity> findByProductIdAndRegionAndEnabledIsTrue(UUID productId, ApplicationRegion region);
}
