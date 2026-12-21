package com.hmg.notification.base.domain.sms.record;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.sms.enumerate.MessageSizeLimitPolicy;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsOptOutType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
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
@Table(name = "sms_record_entries")
@EntityListeners(AuditingEntityListener.class)
@Data
public class SmsRecordEntryEntity {

  @Id
  @Column(name = "id")
  private UUID id;

  @Column(name = "product_id")
  private UUID productId;

  @Column(name = "application_id")
  private UUID applicationId;

  @Column(name = "send_type")
  @Enumerated(EnumType.STRING)
  private SendType sendType;

  @Column(name = "template_id")
  private UUID templateId;

  @Column(name = "template_name")
  private String templateName;

  @Column(name = "type")
  private String type;

  @Column(name = "delivery_type")
  @Enumerated(EnumType.STRING)
  private SmsDeliveryType deliveryType;

  @Column(name = "sender_number")
  private String senderNumber;

  @Column(name = "opt_out_number")
  private String optOutNumber;

  @Column(name = "opt_out_type")
  @Enumerated(EnumType.STRING)
  private SmsOptOutType optOutType;

  @Column(name = "limit_policy")
  @Enumerated(EnumType.STRING)
  private MessageSizeLimitPolicy messageSizeLimitPolicy;

  @Column(name = "published_at")
  private ZonedDateTime publishedAt;

  @Column(name = "request_closed_at")
  private ZonedDateTime requestClosedAt;

  @Column(name = "submit_closed_at")
  private ZonedDateTime submitClosedAt;

  @Column(name = "canceled_at")
  private ZonedDateTime canceledAt;

  @Column(name = "scheduled_at")
  private ZonedDateTime scheduledAt;

  @Column(name = "resent_by_record_id")
  private UUID resentByRecordId;

  @Column(name = "resend_status")
  private String resendStatus;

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

  @PrePersist
  public void prePersist() {
    if (this.id == null) {
      this.id = UUID.randomUUID();
    }
  }
}
