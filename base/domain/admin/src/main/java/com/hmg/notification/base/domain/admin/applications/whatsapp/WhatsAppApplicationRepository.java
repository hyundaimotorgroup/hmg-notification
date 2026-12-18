package com.hmg.notification.base.domain.admin.applications.whatsapp;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.domain.admin.applications.whatsapp.model.entity.WhatsAppApplicationEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;

interface WhatsAppApplicationRepository extends JpaRepository<WhatsAppApplicationEntity, UUID> {

  WhatsAppApplicationEntity findByIdAndEnabled(UUID id, Boolean enabled);

  List<WhatsAppApplicationEntity> findByProductIdAndEnabledIsTrue(UUID productId);

  List<WhatsAppApplicationEntity> findByProductIdAndRegionAndEnabledIsTrue(UUID productId, ApplicationRegion region);

  List<WhatsAppApplicationEntity> findAll(Specification<WhatsAppApplicationEntity> spec);
}
