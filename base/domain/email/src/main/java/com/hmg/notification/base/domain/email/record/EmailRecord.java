package com.hmg.notification.base.domain.email.record;

import com.hmg.notification.base.common.dto.webhook.enumerate.AwsSesNotificationType;
import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedColumnConverter;
import jakarta.persistence.Column;
import jakarta.persistence.ConstraintMode;
import jakarta.persistence.Convert;
import jakarta.persistence.Embedded;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.OneToMany;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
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
class EmailRecord {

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

  @Column(name = "template_id")
  private UUID templateId;

  @Column(name = "payload_id")
  private Integer payloadId;

  @Column(name = "template_name")
  private String templateName;

//  @Column(name = "user_id")
//  private String userId;

  @Column(name = "sender_email")
  private String senderEmail;

  @Column(name = "sender_name")
  private String senderName;

  @Convert(converter = EncryptedColumnConverter.class)
  @Column(name = "recipient_email")
  private String recipientEmail;

  @Convert(converter = EncryptedColumnConverter.class)
  @Column(name = "recipient_name")
  private String recipientName;

  @Column(name = "locale")
  private String locale;

  @Convert(converter = EncryptedColumnConverter.class)
  @Column(name = "subject")
  private String subject;

  @Convert(converter = EncryptedColumnConverter.class)
  @Column(name = "text")
  private String text;

  @Convert(converter = EncryptedColumnConverter.class)
  @Column(name = "html")
  private String html;

  @Column(name = "status")
  private String status;

  @Column(name = "csp_result_code")
  private String cspResultCode;

  @Column(name = "delivery_type")
  private String deliveryType;

  @Column(name = "aws_message_id")
  private String awsMessageId;

  @JoinColumn(
      name = "record_id",
      referencedColumnName = "id",
      insertable = false,
      updatable = false,
      foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
  @OneToMany(fetch = FetchType.EAGER)
  private List<EmailRecordAttachmentEntity> attachments = new ArrayList<>();

  @Column(name = "requested_at")
  private ZonedDateTime requestedAt;

  @Column(name = "submitted_at")
  private ZonedDateTime submittedAt;

  @Column(name = "delivered_at")
  private ZonedDateTime deliveredAt;

  @Column(name = "failed_at")
  private ZonedDateTime failedAt;

  @Column(name = "opened_at")
  private ZonedDateTime openedAt;

  @Enumerated(EnumType.STRING)
  @Column(name = "event_type")
  private AwsSesNotificationType eventType;

  @Column(name = "bounce_type")
  private String primaryDeliveryFailedType;

  @Column(name = "bounce_sub_type")
  private String secondaryDeliveryFailedType;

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
