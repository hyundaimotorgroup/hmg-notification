package com.hmg.notification.base.domain.push.record.model.dto;

import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import com.hmg.notification.base.common.ticket.ticket.push.PushRecordResendTicket;
import com.hmg.notification.base.domain.push.record.RecordUniqueKey;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder(toBuilder = true)
public record CreatePushRecordDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    Long collectorId,
    Long recordSequence,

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

    String awsMessageId,
    Boolean ableToResend,
    Boolean dryRun
) {

  public static CreatePushRecordDto of(final PushRecordResendTicket ticket) {
    return new CreatePushRecordDto(
        ticket.productId(),
        ticket.applicationId(),
        ticket.entryId(),
        ticket.collectorId(),
        ticket.recordSequence(),
        ticket.methodKey(),
        PushRecordStatusType.REQUEST_ACCEPTED,
        null,
        null,
        null,
        null,
        null,
        ticket.deviceId(),
        ticket.alias(),
        ticket.token(),
        ticket.locale(),
        ticket.platform(),
        ticket.deviceUuid(),
        ticket.model(),
        ticket.os(),
        ticket.osVersion(),
        ticket.appVersion(),
        ticket.templateId(),
        ticket.payloadId(),
        ticket.templateName(),
        ticket.payload(),
        ticket.awsMessageId(),
        ticket.ableToResend(),
        ticket.dryRun()
    );
  }

  public RecordUniqueKey getUniqueKey() {
    return entryId != null
        ? new RecordUniqueKey(entryId, collectorId, recordSequence)
        : null;
  }

}
