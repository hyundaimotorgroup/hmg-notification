package com.hmg.notification.base.domain.push.record;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.domain.push.record.model.dto.PushRecordEntryDetailDto;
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
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Builder(access = AccessLevel.PROTECTED)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "push_record_entries")
@EntityListeners(AuditingEntityListener.class)
@Data
class PushRecordEntryEntity {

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

  @Column(name = "request_closed_at")
  private ZonedDateTime requestClosedAt;

  @Column(name = "submit_closed_at")
  private ZonedDateTime submitClosedAt;

  @Column(name = "scheduled_at")
  private ZonedDateTime scheduledAt;

  @Column(name = "canceled_at")
  private ZonedDateTime canceledAt;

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

  @PrePersist
  public void prePersist() {
    if (this.id == null) {
      this.id = UUID.randomUUID();
    }
  }

  public PushRecordEntryDetailDto toDetailDto() {
    return PushRecordEntryDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .entryId(id)
        .sendType(sendType)
        .templateId(templateId)
        .templateName(templateName)
        .publishedAt(createdAt)
        .publishedBy(createdBy)
        .requestClosedAt(requestClosedAt)
        .submitClosedAt(submitClosedAt)
        .scheduledAt(scheduledAt)
        .canceledAt(canceledAt)
        .resentByRecordId(resentByRecordId)
        .resendStatus(resendStatus)
        .build();
  }
}
