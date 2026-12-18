package com.hmg.notification.base.domain.email.template;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface EmailTemplatePayloadRepository
    extends JpaRepository<EmailTemplatePayloadEntity, Integer> {

  EmailTemplatePayloadEntity findByProductIdAndEntryIdAndLocaleAndArchived(
      UUID productId, UUID entryId, String locale, Boolean archived);

  EmailTemplatePayloadEntity findByEntryIdAndProductIdAndArchived(
      UUID entryId, UUID productId, Boolean archived);

  EmailTemplatePayloadEntity findByIdAndProductId(Integer id, UUID productId);
}
