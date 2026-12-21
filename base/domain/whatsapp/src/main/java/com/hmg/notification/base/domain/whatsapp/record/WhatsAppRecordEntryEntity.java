package com.hmg.notification.base.domain.whatsapp.record;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppMessageMode;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTargetType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import com.hmg.notification.base.common.dto.whatsapp.model.record.crud.CreateWhatsAppRecordEntry;
import com.hmg.notification.base.domain.whatsapp.record.model.dto.WhatsAppRecordEntryDetailDto;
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
@Table(name = "whatsapp_record_entries")
@EntityListeners(AuditingEntityListener.class)
@Data
class WhatsAppRecordEntryEntity {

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

  @Column(name = "tracking_key")
  private String trackingKey;

  @Column(name = "language")
  private String language;

  @Column(name = "message_mode")
  @Enumerated(EnumType.STRING)
  private WhatsAppMessageMode messageMode;

  @Column(name = "vendor_target")
  @Enumerated(EnumType.STRING)
  private WhatsAppTargetType vendorTarget;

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

  public WhatsAppRecordEntryDetailDto toDetailDto() {
    return WhatsAppRecordEntryDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .trackingKey(trackingKey)
        .entryId(id)
        .templateId(templateId)
        .language(WhatsAppTemplateLanguage.fromCode(language))
        .messageMode(messageMode)
        .vendorTarget(vendorTarget)
        .sendType(sendType)
        .publishedAt(createdAt)
        .publishedBy(createdBy)
        .canceledAt(canceledAt)
        .requestClosedAt(requestClosedAt)
        .submitClosedAt(submitClosedAt)
        .scheduledAt(scheduledAt)
        .build();
  }

  static WhatsAppRecordEntryEntity of(final CreateWhatsAppRecordEntry recordEntry) {
    return WhatsAppRecordEntryEntity.builder()
        .productId(recordEntry.productId())
        .applicationId(recordEntry.applicationId())
        .trackingKey(recordEntry.trackingKey())
        .templateId(recordEntry.templateId())
        .language(recordEntry.language().code())
        .messageMode(recordEntry.messageMode())
        .vendorTarget(recordEntry.vendorTarget())
        .sendType(recordEntry.sendType())
        .requestClosedAt(recordEntry.requestClosedAt())
        .submitClosedAt(recordEntry.submitClosedAt())
        .scheduledAt(recordEntry.scheduledAt())
        .build();
  }
}
