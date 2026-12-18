package com.hmg.notification.base.domain.push.record;

import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedColumnConverter;
import com.hmg.notification.base.domain.push.record.PushRecordTagEntity.Key;
import com.hmg.notification.base.domain.push.record.model.dto.PushRecordDetailDto;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embedded;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.OneToMany;
import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@SuperBuilder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
@MappedSuperclass
@Data
class PushRecord {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Integer id;

  @Column(name = "aws_message_id")
  private String awsMessageId;

  @Convert(converter = EncryptedColumnConverter.class)
  @Column(name = "aws_payload_encrypted")
  private String awsPayload;

  @Embedded
  private RecordUniqueKey uniqueKey;

  @Column(name = "product_id")
  private UUID productId;

  @Column(name = "application_id")
  private UUID applicationId;

  @Column(name = "device_id")
  private UUID deviceId;

  @Column(name = "template_id")
  private UUID templateId;

  @Column(name = "payload_id")
  private Integer payloadId;

  @Column(name = "template_name")
  private String templateName;

  @Column(name = "alias")
  private String alias;

  @Column(name = "token")
  private String token;

  @Column(name = "method_key")
  private String methodKey;

  @Column(name = "device_uuid")
  private String deviceUuid;

  @Column(name = "platform")
  private String platform;

  @Column(name = "locale")
  private String locale;

  @Column(name = "model")
  private String model;

  @Column(name = "os")
  private String os;

  @Column(name = "os_version")
  private String osVersion;

  @Column(name = "app_version")
  private String appVersion;

  @Column(name = "status")
  private String status;

  @Column(name = "requested_at")
  private ZonedDateTime requestedAt;

  @Column(name = "submitted_at")
  private ZonedDateTime submittedAt;

  @Column(name = "delivered_at")
  private ZonedDateTime deliveredAt;

  @Column(name = "read_at")
  private ZonedDateTime readAt;

  @Column(name = "clicked_at")
  private ZonedDateTime clickedAt;

  @Column(name = "failed_at")
  private ZonedDateTime failedAt;

  @Column(name = "failed_reason")
  private String failedReason;

  @Column(name = "able_to_resend")
  private Boolean ableToResend;

  @JoinColumn(
      referencedColumnName = "id",
      name = "record_id",
      updatable = false)
  @OneToMany(
      fetch = FetchType.LAZY,
      targetEntity = PushRecordTagEntity.class,
      cascade = {CascadeType.ALL})
  private Set<PushRecordTagEntity> tags;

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

  public static PushRecordDetailDto toDetailDto(final PushRecord entity) {

    return PushRecordDetailDto.builder()
        .recordId(entity.id)
        .productId(entity.productId)
        .applicationId(entity.applicationId)
        .entryId(entity.uniqueKey.getEntryId())
        .collectorId(entity.uniqueKey.getCollectorId())
        .recordSequence(entity.uniqueKey.getRecordSequence())

        .methodKey(entity.methodKey)

        .status(EnumUtils.getEnumIgnoreCase(PushRecordStatusType.class, entity.status))
        .requestedAt(entity.requestedAt)
        .submittedAt(entity.submittedAt)
        .failedAt(entity.failedAt)
        .failedReason(entity.failedReason)

        .deviceId(entity.deviceId)
        .alias(entity.alias)
        .token(entity.token)
        .locale(entity.locale)
        .platform(EnumUtils.getEnumIgnoreCase(PlatformType.class, entity.platform))
        .deviceUuid(entity.deviceUuid)
        .model(entity.model)
        .os(entity.os)
        .osVersion(entity.osVersion)
        .appVersion(entity.appVersion)

        .templateId(entity.templateId)
        .payloadId(entity.payloadId)
        .templateName(entity.templateName)
        .payload(entity.awsPayload)
        .tags(Streams.of(entity.tags)
            .map(PushRecordTagEntity::getId)
            .map(Key::getName)
            .collect(Collectors.toSet()))

        .awsMessageId(entity.awsMessageId)

        .ableToResend(entity.ableToResend)

        .createdAt(entity.createdAt)
        .createdBy(entity.createdBy)
        .updatedAt(entity.updatedAt)
        .updatedBy(entity.updatedBy)

        .build();
  }
}
