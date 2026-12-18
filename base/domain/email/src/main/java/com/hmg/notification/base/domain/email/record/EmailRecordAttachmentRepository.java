package com.hmg.notification.base.domain.email.record;

import java.util.Set;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface EmailRecordAttachmentRepository
    extends JpaRepository<EmailRecordAttachmentEntity, Integer> {

  Set<EmailRecordAttachmentEntity> findByProductIdAndApplicationIdAndRecordEntryIdAndRecordId(
      UUID productId,
      UUID applicationId,
      UUID recordEntryId,
      Integer recordId);

}
