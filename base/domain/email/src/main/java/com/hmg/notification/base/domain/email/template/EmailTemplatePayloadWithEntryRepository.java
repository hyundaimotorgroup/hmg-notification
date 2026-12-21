package com.hmg.notification.base.domain.email.template;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface EmailTemplatePayloadWithEntryRepository
    extends JpaRepository<EmailTemplatePayloadWithEntryEntity, Integer> {

  List<EmailTemplatePayloadWithEntryEntity> findByProductIdAndEntryEnabledAndArchived(UUID productId,
      boolean enabled, boolean archived);

}
