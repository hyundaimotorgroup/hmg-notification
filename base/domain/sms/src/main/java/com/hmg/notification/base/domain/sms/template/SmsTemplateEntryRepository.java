package com.hmg.notification.base.domain.sms.template;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SmsTemplateEntryRepository extends JpaRepository<SmsTemplateEntryEntity, UUID> {

  SmsTemplateEntryEntity findByIdAndProductIdAndEnabled(
      UUID entryId, UUID productId, Boolean enabled);

  List<SmsTemplateEntryEntity> findByIdInAndProductIdAndEnabled(
      List<UUID> entryIds, UUID productId, Boolean enabled);

  List<SmsTemplateEntryEntity> findAllByProductIdAndEnabled(UUID productId, Boolean enabled);
}
