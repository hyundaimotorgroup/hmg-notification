package com.hmg.notification.base.domain.kakaotalk.record.model.entity;

import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkRecordStatusType;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.KakaotalkRecordDetailDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.KakaotalkRecordExtra;
import jakarta.persistence.Column;
import jakarta.persistence.ConstraintMode;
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
import jakarta.persistence.OneToOne;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.apache.commons.lang3.stream.Streams;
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
public class KakaotalkRecord {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  protected Integer id;

  @Column(name = "application_id")
  protected UUID applicationId;

  @Column(name = "product_id")
  protected UUID productId;

  @Embedded
  protected RecordUniqueKey uniqueKey;

  @Column(name = "template_id")
  protected UUID templateId;

  @Column(name = "template_name")
  protected String templateName;

  @Column(name = "sender_key", nullable = false)
  protected String senderKey;

  @Column(name = "receiver_number", nullable = false)
  protected String receiverNumber;

  @Column(name = "billing_key")
  protected String billingKey;

  @Column(name = "template_code", nullable = false)
  protected String templateCode;

  @Column(name = "channel_id", nullable = false)
  protected String channelId;

  @Column(name = "content", nullable = false)
  protected String content;

  @Column(name = "image_url")
  protected String imageUrl;

  @Column(name = "message_type", nullable = false)
  protected String messageType;

  @Column(name = "emphasize_type", nullable = false)
  protected String emphasizeType;

  @Column(name = "security_flag", nullable = false)
  protected Boolean securityFlag;

  @Column(name = "category_code", nullable = false)
  protected String categoryCode;

  @JoinColumn(
      name = "record_id",
      referencedColumnName = "id",
      insertable = false,
      updatable = false,
      foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
  @OneToMany(fetch = FetchType.LAZY)
  protected List<KakaotalkRecordButtonEntity> buttons;

  @JoinColumn(
      name = "represent_link_id",
      referencedColumnName = "id",
      updatable = false,
      foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
  @OneToOne(fetch = FetchType.LAZY)
  protected KakaotalkRecordRepresentLinkEntity representLink;

  @Column(name = "status")
  @Enumerated(EnumType.STRING)
  protected KakaotalkRecordStatusType status;

  @Column(name = "requested_at")
  protected ZonedDateTime requestedAt;

  @Column(name = "submitted_at")
  protected ZonedDateTime submittedAt;

  @Column(name = "delivered_at")
  protected ZonedDateTime deliveredAt;

  @Column(name = "failed_at")
  protected ZonedDateTime failedAt;

  @Column(name = "failed_reason", columnDefinition = "TEXT")
  protected String failedReason;

  @Column(name = "nhn_request_id")
  protected String requestId;

  @Column(name = "nhn_recipient_seq")
  protected Long recipientSeq;

  @Column(name = "csp_result_code")
  protected String cspResultCode;

  @CreatedDate
  @Column(name = "created_at")
  protected ZonedDateTime createdAt;

  @CreatedBy
  @Column(name = "created_by")
  protected String createdBy;

  @LastModifiedDate
  @Column(name = "updated_at")
  protected ZonedDateTime updatedAt;

  @LastModifiedBy
  @Column(name = "updated_by")
  protected String updatedBy;

  public void setExtraFields(KakaotalkRecordExtra extra) {
    if (extra.nhnRequestId() != null) {
      requestId = extra.nhnRequestId();
    }
    if (extra.nhnRecipientSeq() != null) {
      recipientSeq = extra.nhnRecipientSeq();
    }
    if (extra.reason() != null) {
      failedReason = extra.reason();
    }
  }

  public KakaotalkRecordDetailDto toDetailDto() {
    return KakaotalkRecordDetailDto.detailed(
        productId,
        applicationId,
        uniqueKey.getEntryId(),
        templateId,
        templateName,
        id,
        senderKey,
        receiverNumber,
        billingKey,
        templateCode,
        channelId,
        content,
        imageUrl,
        messageType,
        emphasizeType,
        securityFlag,
        categoryCode,
        Streams.of(buttons)
            .map(KakaotalkRecordButtonEntity::toDetailDto)
            .toList(),
        representLink == null ?
            null
            : representLink.toDetailDto(),
        status,
        requestedAt,
        submittedAt,
        deliveredAt,
        failedAt,
        failedReason,
        cspResultCode,
        requestId,
        createdAt,
        createdBy,
        updatedAt,
        updatedBy);
  }
}
