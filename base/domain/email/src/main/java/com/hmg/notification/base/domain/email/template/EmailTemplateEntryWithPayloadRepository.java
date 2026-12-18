package com.hmg.notification.base.domain.email.template;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface EmailTemplateEntryWithPayloadRepository
    extends JpaRepository<EmailTemplateEntryWithPayloadEntity, UUID> {

  @Query("SELECT ep FROM EmailTemplateEntryWithPayloadEntity ep JOIN FETCH ep.payloads p "
      + "WHERE ep.productId = :productId AND ep.enabled = :enabled AND p.archived = :archived")
  List<EmailTemplateEntryWithPayloadEntity> findByProductIdAndEnabledAndPayloads_Archived(
      @Param("productId") UUID productId, @Param("enabled") Boolean enabled,
      @Param("archived") Boolean archived);

  @Query("SELECT ep FROM EmailTemplateEntryWithPayloadEntity ep JOIN FETCH ep.payloads p "
      + "WHERE ep.productId = :productId AND ep.id = :entryId "
      + "AND ep.enabled = :enabled AND p.archived = :archived")
  EmailTemplateEntryWithPayloadEntity findByProductIdAndEntryIdAndEnabledAndPayloads_Archived(
      @Param("productId") UUID productId, @Param("entryId") UUID entryId,
      @Param("enabled") Boolean enabled,
      @Param("archived") Boolean archived
  );

}
