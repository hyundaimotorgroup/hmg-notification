package com.hmg.notification.base.domain.email.schedule;

import com.hmg.notification.base.common.dto.email.enumerate.EmailScheduledStatusType;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface EmailMessageScheduleRepository extends JpaRepository<EmailMessageScheduleEntity, UUID> {

  @Modifying
  @Query("UPDATE EmailMessageScheduleEntity schedule "
      + " SET schedule.status = :afterStatus,"
      + "     schedule.updatedAt = NOW() "
      + " WHERE schedule.entryId = :entryId "
      + " AND schedule.status = :beforeStatus ")
  int updateStatusByEntryId(UUID entryId, EmailScheduledStatusType beforeStatus, EmailScheduledStatusType afterStatus);

  @Modifying
  @Query("UPDATE EmailMessageScheduleEntity schedule "
      + " SET schedule.status = :afterStatus,"
      + "     schedule.updatedAt = NOW() "
      + " WHERE schedule.entryId = :entryId "
      + " AND schedule.status IN :beforeStatus ")
  int updateStatusByEntryId(UUID entryId, List<EmailScheduledStatusType> beforeStatus, EmailScheduledStatusType afterStatus);
}