package com.hmg.notification.base.domain.whatsapp.schedule;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppScheduledStatusType;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface WhatsAppMessageScheduleRepository extends
    JpaRepository<WhatsAppMessageScheduleEntity, UUID> {

  WhatsAppMessageScheduleEntity findByProductIdAndApplicationIdAndEntryId(
      UUID productId,
      UUID applicationId,
      UUID entryId);

  @Modifying
  @Query(
      "UPDATE WhatsAppMessageScheduleEntity schedule"
          + " SET schedule.status = :afterStatus, schedule.updatedAt = NOW()"
          + " WHERE schedule.entryId = :entryId AND schedule.status = :beforeStatus")
  int updateStatusByEntryId(
      UUID entryId,
      WhatsAppScheduledStatusType beforeStatus,
      WhatsAppScheduledStatusType afterStatus);

}
