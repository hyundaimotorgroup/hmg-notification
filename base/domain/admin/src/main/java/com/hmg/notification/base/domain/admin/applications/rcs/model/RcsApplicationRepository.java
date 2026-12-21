package com.hmg.notification.base.domain.admin.applications.rcs.model;

import com.hmg.notification.base.domain.admin.applications.rcs.model.entity.RcsApplicationEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RcsApplicationRepository extends JpaRepository<RcsApplicationEntity, UUID>, RcsApplicationCustomRepository {

  RcsApplicationEntity findByIdAndEnabled(UUID applicationId, boolean enabled);

}
