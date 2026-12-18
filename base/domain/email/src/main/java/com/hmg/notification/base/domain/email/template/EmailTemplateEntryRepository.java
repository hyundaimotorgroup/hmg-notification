package com.hmg.notification.base.domain.email.template;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface EmailTemplateEntryRepository extends JpaRepository<EmailTemplateEntryEntity, UUID> {

  EmailTemplateEntryEntity findByIdAndProductIdAndEnabled(UUID entryId, UUID productId,
      boolean enabled);

  List<EmailTemplateEntryEntity> findAllByProductIdAndEnabled(UUID productId, boolean enabled);
}
