package com.hmg.notification.base.domain.pipeline.record.entity;

import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStatus;
import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedColumnConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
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
@Table(name = "pipeline_record_entries")
@EntityListeners(AuditingEntityListener.class)
@Data
public class PipelineRecordEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id")
  private UUID id;

  @Column(name = "product_id")
  private UUID productId;

  @Column(name = "api_key_id")
  private UUID apiKeyId;

  @Column(name = "pipeline_id")
  private UUID pipelineId;

  @Column(name = "pipeline_name")
  private String pipelineName;

  @Column(name = "billing_key")
  private String billingKey;

  @Convert(converter = EncryptedColumnConverter.class)
  @Column(name = "receiver_number")
  private String receiverNumber;

  @Convert(converter = EncryptedColumnConverter.class)
  @Column(name = "parameters")
  private String parameters;

  @Column(name = "pipeline_status")
  private String pipelineStatus;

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

  public static PipelineRecordEntity of(
      UUID productId,
      UUID apiKeyId,
      UUID pipelineId,
      String pipelineName,
      String billingKey,
      String receiverNumber,
      String parameters,
      PipelineRecordStatus pipelineStatus
  ) {
    return PipelineRecordEntity.builder()
        .productId(productId)
        .apiKeyId(apiKeyId)
        .pipelineId(pipelineId)
        .pipelineName(pipelineName)
        .billingKey(billingKey)
        .receiverNumber(receiverNumber)
        .parameters(parameters)
        .pipelineStatus(pipelineStatus.toString())
        .build();
  }
}
