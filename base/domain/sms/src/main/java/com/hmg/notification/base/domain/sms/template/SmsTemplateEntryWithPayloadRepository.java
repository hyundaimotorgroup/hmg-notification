package com.hmg.notification.base.domain.sms.template;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SmsTemplateEntryWithPayloadRepository
    extends JpaRepository<SmsTemplateEntryWithPayloadEntity, UUID> {

  @Query(
      "SELECT ep FROM SmsTemplateEntryWithPayloadEntity ep JOIN FETCH ep.payloads p WHERE ep.productId = :productId"
          + " AND ep.enabled = :enabled AND p.archived = :archived")
  List<SmsTemplateEntryWithPayloadEntity> findByProductIdAndEnabledAndPayload_Archived(
      @Param("productId") UUID productId, @Param("enabled") boolean enabled,
      @Param("archived") boolean archived);

  @Query(
      "SELECT ep FROM SmsTemplateEntryWithPayloadEntity ep "
          + " JOIN FETCH ep.payloads p "
          + " LEFT JOIN FETCH p.attachments a "
          + " LEFT JOIN FETCH ep.sectors s "
          + " LEFT JOIN FETCH p.optOutSetting o "
          + " WHERE ep.productId = :productId"
          + " AND ep.id = :entryId AND ep.enabled = :enabled AND p.archived = :archived"
  )
  SmsTemplateEntryWithPayloadEntity findByAndProductIdEntryIdAndEnabledAndPayload_Archived(
      @Param("productId") UUID productId, @Param("entryId") UUID entryId,
      @Param("enabled") Boolean enabled,
      @Param("archived") Boolean archived);
}
