package com.hmg.notification.base.domain.pipeline.record;

import com.hmg.notification.base.domain.pipeline.record.entity.PipelineRecordStepEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PipelineRecordStepRepository extends JpaRepository<PipelineRecordStepEntity, Integer> {

  PipelineRecordStepEntity findByNotificationRecordIdAndNotificationType(UUID recordId, String notificationType);

  PipelineRecordStepEntity findByPipelineRecordIdAndNotificationType(UUID pipelineRecordId, String notificationType);

  List<PipelineRecordStepEntity> findByPipelineRecordId(UUID recordId);

  @Query("SELECT s FROM PipelineRecordStepEntity s WHERE s.pipelineRecordId IN :recordIds ORDER BY s.order ASC")
  List<PipelineRecordStepEntity> findByPipelineRecordIdIn(@Param("recordIds") List<UUID> recordIds);

  @Modifying
  @Query("UPDATE PipelineRecordStepEntity step "
      + " SET step.pipelineStepStatus = :afterStatus "
      + " WHERE step.notificationRecordId = :notificationRecordId "
      + " AND step.notificationType = :notificationType "
      + " AND step.pipelineStepStatus = :beforeStatus ")
  int updateStepStatusByNotificationRecordId(String notificationType, UUID notificationRecordId, String beforeStatus, String afterStatus);

  @Modifying
  @Query("UPDATE PipelineRecordStepEntity step "
      + " SET step.pipelineStepStatus = :afterStatus "
      + " , step.notificationRecordId = :notificationRecordId "
      + " WHERE step.pipelineRecordId = :pipelineRecordId "
      + " AND step.notificationType = :notificationType "
      + " AND step.pipelineStepStatus = :beforeStatus ")
  int updateStepStatusByRecordId(String notificationType, UUID pipelineRecordId, UUID notificationRecordId, String beforeStatus, String afterStatus);
}
