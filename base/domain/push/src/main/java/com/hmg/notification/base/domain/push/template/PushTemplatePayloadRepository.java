package com.hmg.notification.base.domain.push.template;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface PushTemplatePayloadRepository extends JpaRepository<PushTemplatePayloadEntity, Integer> {

  PushTemplatePayloadEntity findFirstByEntryIdAndApplicationIdAndLocaleAndArchived(
      UUID entryId, UUID applicationId, String locale, Boolean archived);

  PushTemplatePayloadEntity findFirstByIdAndApplicationIdAndEntryId(
      Integer id, UUID applicationId, UUID entryId);

  List<PushTemplatePayloadEntity> findAllByEntryIdAndApplicationIdAndArchived(
      UUID entryId, UUID applicationId, Boolean archived);

  List<PushTemplatePayloadEntity> findByEntryIdInAndProductIdAndArchived(
      Collection<UUID> entryIds, UUID productId, Boolean archived);

  List<PushTemplatePayloadEntity> findByEntryIdAndApplicationIdAndArchived(
      UUID entryId, UUID applicationId, Boolean archived);

  PushTemplatePayloadEntity findFirstByIdAndApplicationIdAndLocale(
     Integer id, UUID applicationId, String locale);
}
