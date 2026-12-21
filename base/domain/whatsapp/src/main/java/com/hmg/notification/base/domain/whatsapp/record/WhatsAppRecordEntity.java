package com.hmg.notification.base.domain.whatsapp.record;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppMessageMode;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTargetType;
import com.hmg.notification.base.common.dto.whatsapp.model.record.crud.CreateWhatsAppRecord;
import com.hmg.notification.base.common.utils.ObjectMapperUtils;
import com.hmg.notification.base.domain.whatsapp.record.model.dto.WhatsAppRecordDetailDto;
import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedColumnConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Converts;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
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
@Table(name = "whatsapp_records")
@EntityListeners(AuditingEntityListener.class)
@Data
@Converts(
    {
        @Convert(converter = EncryptedColumnConverter.class, attributeName = "recipientNumber"),
        @Convert(converter = EncryptedColumnConverter.class, attributeName = "parameter"),
    })
class WhatsAppRecordEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Long id;

  @Column(name = "product_id")
  private UUID productId;

  @Column(name = "application_id")
  private UUID applicationId;

  @Column(name = "entry_id")
  private UUID entryId;

  @Column(name = "tracking_key")
  private String trackingKey;

  @Column(name = "idempotency_key")
  private String idempotencyKey;

  @Column(name = "global_unique_id")
  private Long globalUniqueId;

  @Column(name = "template_id")
  private UUID templateId;

  @Column(name = "template_name")
  private String templateName;

  @Column(name = "message_mode")
  @Enumerated(EnumType.STRING)
  private WhatsAppMessageMode messageMode;

  @Column(name = "send_type")
  @Enumerated(EnumType.STRING)
  private SendType sendType;

  @Column(name = "sender")
  private String sender;

  @Column(name = "recipient_number")
  private String recipientNumber;

  @Column(name = "country_code")
  private Integer countryCode;

  @Column(name = "status")
  @Enumerated(EnumType.STRING)
  private WhatsAppRecordStatusType status;

  @Column(name = "vendor_target")
  @Enumerated(EnumType.STRING)
  private WhatsAppTargetType vendorTarget;

  @Column(name = "language")
  private String language;

  @Column(name = "parameter")
  private String parameter;

  @Column(name = "vendor_request_id")
  private String vendorRequestId;

  @Column(name = "vendor_message_id")
  private String vendorMessageId;

  @Column(name = "requested_at")
  private ZonedDateTime requestedAt;

  @Column(name = "submitted_at")
  private ZonedDateTime submittedAt;

  @Column(name = "delivered_at")
  private ZonedDateTime deliveredAt;

  @Column(name = "failed_at")
  private ZonedDateTime failedAt;

  @Column(name = "seen_at")
  private ZonedDateTime seenAt;

  @Column(name = "vendor_send_result_code")
  private String vendorSendResultCode;

  @Column(name = "vendor_send_result_status")
  private String vendorSendResultStatus;

  @Column(name = "vendor_delivery_result_code")
  private String vendorDeliveryResultCode;

  @Column(name = "vendor_delivery_result_status")
  private String vendorDeliveryResultStatus;

  @Column(name = "vendor_delivery_error_code")
  private String vendorDeliveryErrorCode;

  @Column(name = "vendor_delivery_error_status")
  private String vendorDeliveryErrorStatus;

  @Column(name = "total_message_parts")
  private Long totalMessageParts;

  @Column(name = "total_message_price")
  private BigDecimal totalMessagePrice;

  @Column(name = "currency")
  private String currency;

  @Column(name = "failed_reason")
  private String failedReason;

  @Column(name = "able_to_resend")
  private Boolean ableToResend;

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

  WhatsAppRecordDetailDto toDetailDto() {
    return new WhatsAppRecordDetailDto(
        id,
        productId,
        applicationId,
        trackingKey,
        idempotencyKey,
        entryId,
        globalUniqueId,
        templateId,
        templateName,
        messageMode,
        sender,
        recipientNumber,
        countryCode,
        status,
        vendorTarget,
        vendorRequestId,
        vendorMessageId,
        requestedAt,
        submittedAt,
        deliveredAt,
        failedAt,
        seenAt,
        vendorSendResultCode,
        vendorSendResultStatus,
        totalMessageParts,
        totalMessagePrice,
        failedReason,
        ableToResend,
        createdAt,
        createdBy,
        updatedAt,
        updatedBy
    );
  }

  static WhatsAppRecordEntity initializeWithRequestAccepted(final CreateWhatsAppRecord record) {
    return WhatsAppRecordEntity.builder()
        .productId(record.productId())
        .applicationId(record.applicationId())
        .entryId(record.entryId())
        .trackingKey(record.trackingKey())
        .idempotencyKey(record.idempotencyKey())
        .globalUniqueId(record.globalUniqueId())
        .templateId(record.templateId())
        .templateName(record.templateName())
        .language(record.language().code())
        .parameter(ObjectMapperUtils.serializedToString(record.parameter()))
        .sender(record.sender())
        .vendorTarget(record.vendorTarget())
        .messageMode(record.messageMode())
        .sendType(record.sendType())
        .recipientNumber(record.recipientNumber())
        .countryCode(record.countryCode())
        .requestedAt(ZonedDateTime.now())
        .status(WhatsAppRecordStatusType.REQUEST_ACCEPTED)
        .build();
  }

}
