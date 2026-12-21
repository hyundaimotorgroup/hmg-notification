package com.hmg.notification.base.domain.push.template;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface PushTemplateEntryRepository extends JpaRepository<PushTemplateEntryEntity, UUID>, PushTemplateCustomRepository {

  PushTemplateEntryEntity findByIdAndApplicationIdAndEnabledIsTrue(
      UUID id, UUID applicationId);

  PushTemplateEntryEntity findByIdAndApplicationId(UUID id, UUID applicationId);

  List<PushTemplateEntryEntity> findAllByApplicationIdAndEnabledIsTrueOrderByCreatedAtDesc(
      UUID applicationId);

  List<PushTemplateEntryEntity> findByIdInAndProductIdAndEnabled(
      Collection<UUID> ids, UUID productId, Boolean enabled);
}
