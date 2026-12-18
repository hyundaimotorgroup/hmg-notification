package com.hmg.notification.base.domain.push.template;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PushTemplateEntryWithPayloadsEntityRepository extends JpaRepository<PushTemplateEntryWithPayloadsEntity, UUID> {

  @Query("""
    SELECT pe FROM PushTemplateEntryWithPayloadsEntity pe 
      LEFT JOIN FETCH pe.payloads as p
      LEFT JOIN FETCH pe.tags
      WHERE pe.id in (:entryIds) and p.archived = false
      ORDER BY pe.createdAt desc
""")
  List<PushTemplateEntryWithPayloadsEntity> findAllByIdInArchivedFalseOrderByCreatedAtDesc(@Param("entryIds") List<UUID> entryIds);
}
