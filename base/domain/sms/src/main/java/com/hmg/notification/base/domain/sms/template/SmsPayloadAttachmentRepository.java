package com.hmg.notification.base.domain.sms.template;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SmsPayloadAttachmentRepository extends
    JpaRepository<SmsPayloadAttachmentEntity, Integer> {

  SmsPayloadAttachmentEntity findByIdAndProductId(Integer id, UUID productId);

  List<SmsPayloadAttachmentEntity> findByEntryIdAndDeleted(UUID entryId, Boolean deleted);

  List<SmsPayloadAttachmentEntity> findAllByIdInAndProductId(Set<Integer> ids, UUID productId);
}
