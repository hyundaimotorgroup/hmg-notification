package com.hmg.notification.base.domain.push.record.model.dto;

import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordResult;
import com.hmg.notification.base.domain.push.record.PushRecordSearchEntity;
import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;
import lombok.With;

@With
@Builder
public record PushRecordDetailDto(
    Integer recordId,
    Long collectorId,
    Long recordSequence,
    UUID productId,
    UUID applicationId,
    UUID entryId,

    String methodKey,

    PushRecordStatusType status,
    ZonedDateTime requestedAt,
    ZonedDateTime submittedAt,
    ZonedDateTime deliveredAt,
    ZonedDateTime failedAt,
    String failedReason,

    UUID deviceId,
    String alias,
    String token,
    String locale,
    PlatformType platform,
    String deviceUuid,
    String model,
    String os,
    String osVersion,
    String appVersion,

    UUID templateId,
    Integer payloadId,
    String templateName,
    String payload,
    Set<String> tags,

    String awsMessageId,

    Boolean ableToResend,

    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy)
    implements PushRecordResult {

  public PushRecordSearchEntity toSearchEntity() {
    return PushRecordSearchEntity.builder()
        .recordId(recordId.longValue())
        .collectorId(collectorId)
        .recordSequence(recordSequence)
        .applicationId(applicationId)
        .entryId(entryId)
        .deviceId(deviceId)
        .token(token)
        .alias(alias)
        .locale(locale)
        .platform(platform)
        .payload(payload)
        .delivered(deliveredAt != null)
        .read(false)
        .opened(false)
        .deliveredAt(deliveredAt)
        .tags(tags)
        .build();
  }
}
