package com.hmg.notification.base.domain.push.schedule;

import com.hmg.notification.base.common.dto.push.enumerate.PushScheduledStatusType;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface PushMessageScheduleRepository extends JpaRepository<PushMessageScheduleEntity, UUID> {

  @Modifying
  @Query("""
    UPDATE PushMessageScheduleEntity schedule
    SET schedule.status = :afterStatus, schedule.updatedAt = NOW()
    WHERE schedule.entryId = :entryId
    AND schedule.status IN :beforeStatus
  """)
  int updateStatusByEntryId(
      UUID entryId,
      List<PushScheduledStatusType> beforeStatus,
      PushScheduledStatusType afterStatus);
}
