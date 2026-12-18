package com.hmg.notification.base.domain.email.template;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmailPayloadAttachmentRepository extends
    JpaRepository<EmailPayloadAttachmentEntity, Integer> {

  EmailPayloadAttachmentEntity findByIdAndProductId(Integer id, UUID productId);

  List<EmailPayloadAttachmentEntity> findByProductIdAndEntryIdAndDeleted(UUID productId, UUID entryId, Boolean deleted);

  List<EmailPayloadAttachmentEntity> findByProductIdAndEntryIdAndContentAndDeleted(UUID productId, UUID entryId, Boolean content, Boolean deleted);

  List<EmailPayloadAttachmentEntity> findAllByIdInAndProductId(Set<Integer> ids, UUID productId);
}
