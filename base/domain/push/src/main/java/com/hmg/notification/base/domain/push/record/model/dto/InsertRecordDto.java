package com.hmg.notification.base.domain.push.record.model.dto;

import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import com.hmg.notification.base.domain.push.record.RecordUniqueKey;
import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;

@Builder(toBuilder = true)
public record InsertRecordDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    Long recordId,
    Long collectorId,
    Long recordSequence,
    Integer payloadId,
    UUID templateId,
    String templateName,
    String methodKey,
    String awsMessageId,
    String awsPayload,
    UUID deviceId,
    String alias,
    String token,
    String deviceUuid,
    String locale,
    PlatformType platform,
    String awsEndpointArn,
    String model,
    String os,
    String osVersion,
    String appVersion,
    Set<String> tags,
    PushRecordStatusType status,
    ZonedDateTime requestedAt,
    ZonedDateTime submittedAt,
    String failedReason,
    ZonedDateTime failedAt,
    Boolean ableToResend) {

  public RecordUniqueKey getUniqueKey() {
    return entryId != null
        ? new RecordUniqueKey(entryId, collectorId, recordSequence)
        : null;
  }
}
