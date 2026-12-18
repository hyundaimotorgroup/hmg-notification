package com.hmg.notification.base.domain.kakaotalk.record.model.entity;

import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkRecordStatusType;
import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedColumnConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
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
@Table(name = "kakaotalk_records")
@EntityListeners(AuditingEntityListener.class)
@Data
public class KakaotalkRecordEntitySimpleImpl implements KakaotalkRecordEntitySimple {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Integer id;

  @Column(name = "product_id")
  private UUID productId;

  @Column(name = "application_id")
  private UUID applicationId;

  @Column(name = "entry_id")
  private UUID entryId;

  @Column(name = "template_id")
  private UUID templateId;

  @Column(name = "template_name")
  private String templateName;

  @Convert(converter = EncryptedColumnConverter.class)
  @Column(name = "receiver_number", nullable = false)
  private String receiverNumber;

  @Column(name = "billing_key")
  protected String billingKey;

  @Column(name = "template_code", nullable = false)
  private String templateCode;

  @Column(name = "channel_id", nullable = false)
  private String channelId;

  @Column(name = "message_type", nullable = false)
  private String messageType;

  @Column(name = "emphasize_type", nullable = false)
  private String emphasizeType;

  @Column(name = "status")
  @Enumerated(EnumType.STRING)
  private KakaotalkRecordStatusType status;

  @Column(name = "requested_at")
  private ZonedDateTime requestedAt;

  @Column(name = "submitted_at")
  private ZonedDateTime submittedAt;

  @Column(name = "delivered_at")
  private ZonedDateTime deliveredAt;

  @Column(name = "failed_at")
  private ZonedDateTime failedAt;

  @Column(name = "failed_reason", columnDefinition = "TEXT")
  private String failedReason;

  @Column(name = "csp_result_code")
  private String cspResultCode;

  @Column(name = "nhn_request_id")
  private String requestId;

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
}
