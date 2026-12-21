package com.hmg.notification.base.domain.pipeline.spec;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.pipeline.model.spec.UpsertPipelineStep;
import com.hmg.notification.base.domain.pipeline.spec.model.PipelineStepDetailDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "pipeline_steps")
@EntityListeners(AuditingEntityListener.class)
@Data
class PipelineStepEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Long id;

  @Column(name = "product_id")
  private UUID productId;

  @Column(name = "pipeline_id")
  private UUID pipelineId;

  @Column(name = "notification_type")
  @Enumerated(EnumType.STRING)
  private NotificationType notificationType;

  @Column(name = "application_id")
  private UUID applicationId;

  @Column(name = "template_entry_id")
  private UUID templateEntryId;

  @Column(name = "`order`")
  private Long order;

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

  public static PipelineStepEntity of(final long order, final UUID pipelineId, final UpsertPipelineStep step) {
    return PipelineStepEntity.builder()
        .productId(step.productId())
        .pipelineId(pipelineId)
        .notificationType(step.notificationType())
        .applicationId(step.applicationId())
        .templateEntryId(step.templateId())
        .order(order)
        .build();
  }

  public static PipelineStepDetailDto toDto(final PipelineStepEntity entity) {
    return PipelineStepDetailDto.builder()
        .pipelineStepId(entity.id)
        .productId(entity.productId)
        .pipelineId(entity.pipelineId)
        .notificationType(entity.notificationType)
        .applicationId(entity.applicationId)
        .templateId(entity.templateEntryId)
        .order(entity.order)
        .createdAt(entity.createdAt)
        .createdBy(entity.createdBy)
        .updatedAt(entity.updatedAt)
        .updatedBy(entity.updatedBy)
        .build();
  }

}
