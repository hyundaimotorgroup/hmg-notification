package com.hmg.notification.base.domain.sms.template;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SmsTemplatePayloadWithEntryRepository
    extends JpaRepository<SmsTemplatePayloadWithEntryEntity, Integer> {

  SmsTemplatePayloadWithEntryEntity findByEntryIdAndProductIdAndArchived(
      UUID entryId, UUID productId, Boolean archived);

  List<SmsTemplatePayloadWithEntryEntity> findByProductIdAndEntryEnabledAndArchived(
      UUID productId,
      boolean enabled,
      boolean archived);
}
