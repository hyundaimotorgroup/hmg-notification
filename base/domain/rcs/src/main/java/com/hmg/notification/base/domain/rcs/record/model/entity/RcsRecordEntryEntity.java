package com.hmg.notification.base.domain.rcs.record.model.entity;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsMessageMode;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsVendorTarget;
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
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "rcs_record_entries")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
public class RcsRecordEntryEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id")
  private UUID id;

  @Column(name = "product_id")
  private UUID productId;

  @Column(name = "application_id")
  private UUID applicationId;

  @Column(name = "template_id")
  private UUID templateId;

  @Column(name = "template_name")
  private String templateName;

  @Column(name = "tracking_key")
  private String trackingKey;

  @Column(name = "message_mode")
  @Enumerated(EnumType.STRING)
  private RcsMessageMode messageMode;

  @Column(name = "vendor_target")
  @Enumerated(EnumType.STRING)
  private RcsVendorTarget vendorTarget;

  @Column(name = "send_type")
  @Enumerated(EnumType.STRING)
  private SendType sendType;

  @Column(name = "request_closed_at")
  private ZonedDateTime requestClosedAt;

  @Column(name = "submit_closed_at")
  private ZonedDateTime submitClosedAt;

  @Column(name = "scheduled_at")
  private ZonedDateTime scheduledAt;

  @Column(name = "canceled_at")
  private ZonedDateTime canceledAt;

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
