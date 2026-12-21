package com.hmg.notification.base.domain.rcs.template;

import com.hmg.notification.base.domain.rcs.template.model.entity.RcsTemplateEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RcsTemplateEntityRepository extends JpaRepository<RcsTemplateEntity, UUID> {

  RcsTemplateEntity findByIdAndProductIdAndEnabledIsTrue(UUID templateId, UUID productId);

  RcsTemplateEntity findByIdAndProductId(UUID templateId, UUID productId);
}
