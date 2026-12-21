package com.hmg.notification.base.domain.sms.schedule;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsScheduledStatusType;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface SmsMessageScheduleRepository extends JpaRepository<SmsMessageScheduleEntity, UUID> {

  @Modifying
  @Query("UPDATE SmsMessageScheduleEntity schedule "
      + " SET schedule.status = :afterStatus,"
      + "     schedule.updatedAt = NOW() "
      + " WHERE schedule.entryId = :entryId "
      + " AND schedule.status = :beforeStatus ")
  int updateStatusByEntryId(UUID entryId, SmsScheduledStatusType beforeStatus, SmsScheduledStatusType afterStatus);

  @Modifying
  @Query("UPDATE SmsMessageScheduleEntity schedule "
      + " SET schedule.status = :afterStatus,"
      + "     schedule.updatedAt = NOW() "
      + " WHERE schedule.entryId = :entryId "
      + " AND schedule.status IN :beforeStatus ")
  int updateStatusByEntryId(UUID entryId, List<SmsScheduledStatusType> beforeStatus, SmsScheduledStatusType afterStatus);
}