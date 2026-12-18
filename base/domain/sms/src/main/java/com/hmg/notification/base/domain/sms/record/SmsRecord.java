package com.hmg.notification.base.domain.sms.record;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsOptOutType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Data
@SuperBuilder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PROTECTED)
public class SmsRecord {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Integer id;

  @Column(name = "product_id")
  private UUID productId;

  @Column(name = "application_id")
  private UUID applicationId;

  @Embedded
  private RecordUniqueKey uniqueKey;

  @Column(name = "billing_key")
  private String billingKey;

  @Column(name = "payload_id")
  private Integer payloadId;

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

  @Column(name = "recipient_number")
  private String recipientNumber;

  @Column(name = "opt_out_number")
  private String optOutNumber;

  @Column(name = "opt_out_type")
  @Enumerated(EnumType.STRING)
  private SmsOptOutType optOutType;

  @Column(name = "country_code")
  private Integer countryCode;

  @Column(name = "title")
  private String title;

  @Column(name = "body")
  private String body;

  @Column(name = "status")
  private String status;

  @Column(name = "request_target")
  private String requestTarget;

  @Column(name = "nhn_request_id")
  private String requestId;

  @Column(name = "nhn_recipient_seq")
  private Long recipientSeq;

  @Column(name = "csp_message_id")
  private String cspMessageId;

  @Column(name = "csp_recipient_seq")
  private Long cspRecipientSeq;

  @Column(name = "requested_at")
  private ZonedDateTime requestedAt;

  @Column(name = "submitted_at")
  private ZonedDateTime submittedAt;

  @Column(name = "delivered_at")
  private ZonedDateTime deliveredAt;

  @Column(name = "failed_at")
  private ZonedDateTime failedAt;

  @Column(name = "nhn_result_code")
  private String resultCode;

  @Column(name = "nhn_message_status")
  private String resultStatus;

  @Column(name = "csp_result_code")
  private String cspResultCode;

  @Column(name = "csp_message_status")
  private String cspMessageStatus;

  @Column(name = "total_message_parts")
  private Integer totalMessageParts;

  @Column(name = "total_message_price")
  private Double totalMessagePrice;

  @Column(name = "total_carrier_fee")
  private Double totalCarrierFee;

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
