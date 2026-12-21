package com.hmg.notification.base.domain.pipeline.record.entity;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStepStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Builder(access = AccessLevel.PROTECTED)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "pipeline_record_steps")
@EntityListeners(AuditingEntityListener.class)
@Data
public class PipelineRecordStepEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Integer id;

  @Column(name = "pipeline_record_id")
  private UUID pipelineRecordId;

  @Column(name = "product_id")
  private UUID productId;

  @Column(name = "pipeline_id")
  private UUID pipelineId;

  @Column(name = "pipeline_step_id")
  private Long pipelineStepId;

  @Column(name = "notification_record_id")
  private UUID notificationRecordId;

  @Column(name = "notification_type")
  private String notificationType;

  @Column(name = "application_id")
  private UUID applicationId;

  @Column(name = "template_entry_id")
  private UUID templateId;

  @Column(name = "`order`")
  private Long order;

  @Column(name = "step_status")
  private String pipelineStepStatus;

  @CreatedDate
  @Column(name = "created_at")
  private ZonedDateTime createdAt;

  @CreatedBy
  @Column(name = "created_by")
  private String createdBy;

  @LastModifiedDate
  @Column(name = "updated_at")
  private ZonedDateTime updatedAt;

  @LastModifiedBy
  @Column(name = "updated_by")
  private String updatedBy;

  public static PipelineRecordStepEntity of(
      UUID pipelineRecordId,
      UUID productId,
      UUID pipelineId,
      Long pipelineStepId,
      UUID notificationRecordId,
      NotificationType notificationType,
      UUID applicationId,
      UUID templateId,
      Long order,
      PipelineRecordStepStatus pipelineStepStatus
  ) {
    return PipelineRecordStepEntity.builder()
        .pipelineRecordId(pipelineRecordId)
        .productId(productId)
        .pipelineId(pipelineId)
        .pipelineStepId(pipelineStepId)
        .notificationRecordId(notificationRecordId)
        .notificationType(notificationType.toString())
        .applicationId(applicationId)
        .templateId(templateId)
        .order(order)
        .pipelineStepStatus(pipelineStepStatus.toString())
        .build();
  }
}
