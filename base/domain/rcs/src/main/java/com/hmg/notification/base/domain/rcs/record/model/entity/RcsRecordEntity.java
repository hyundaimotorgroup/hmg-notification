package com.hmg.notification.base.domain.rcs.record.model.entity;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsMessageMode;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsRecordStatusType;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsVendorTarget;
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
@Table(name = "rcs_records")
@EntityListeners(AuditingEntityListener.class)
@Converts({
    @Convert(converter = EncryptedColumnConverter.class, attributeName = "recipientNumber"),
    @Convert(converter = EncryptedColumnConverter.class, attributeName = "parameter"),
})
@Getter
@Setter
public class RcsRecordEntity {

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

  @Column(name = "global_unique_id")
  private Long globalUniqueId;

  @Column(name = "template_id")
  private UUID templateId;

  @Column(name = "template_name")
  private String templateName;

  @Column(name = "payload_id")
  private Long payloadId;

  @Column(name = "parameter")
  private String parameter;

  @Column(name = "message_mode")
  @Enumerated(EnumType.STRING)
  private RcsMessageMode messageMode;

  @Column(name = "sender")
  private String sender;

  @Column(name = "tracking_key")
  private String trackingKey;

  @Column(name = "idempotency_key")
  private String idempotencyKey;

  @Column(name = "send_type")
  @Enumerated(EnumType.STRING)
  private SendType sendType;

  @Column(name = "recipient_number")
  private String recipientNumber;

  @Column(name = "country_code")
  private Integer countryCode;

  @Column(name = "status")
  @Enumerated(EnumType.STRING)
  private RcsRecordStatusType status;

  @Column(name = "vendor_target")
  @Enumerated(EnumType.STRING)
  private RcsVendorTarget vendorTarget;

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

  @Column(name = "traffic_type")
  private String trafficType;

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
}
