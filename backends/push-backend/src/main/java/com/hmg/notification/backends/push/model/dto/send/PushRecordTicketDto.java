package com.hmg.notification.backends.push.model.dto.send;

import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.common.dto.push.enumerate.PushMessageMode;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import com.hmg.notification.base.common.dto.push.enumerate.PushTicketProgress;
import com.hmg.notification.base.common.dto.push.enumerate.SendMode;
import com.hmg.notification.base.common.dto.push.model.record.ticket.PushRecordTicket;
import com.hmg.notification.base.common.dto.push.model.record.ticket.PushRecordTicketBuilder;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;
import lombok.With;

@Builder(toBuilder = true, builderClassName = "PushRecordTicketDtoBuilder")
public record PushRecordTicketDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    @With Long recordId,
    Long collectorId,
    Long recordSequence,
    UUID deviceId,
    String alias,
    Map<String, String> parameters,
    Set<String> sectors,
    SendMode mode,
    PushMessageMode method,

    PushRecordStatusType status,
    ZonedDateTime requestedAt,
    ZonedDateTime submittedAt,
    ZonedDateTime failedAt,
    String failedReason,

    String locale,
    PlatformType platform,
    String token,
    String awsEndpointArn,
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

    PushTicketProgress progress,
    ZonedDateTime recordCreatedAt,
    String recordCreatedBy,
    ZonedDateTime recordUpdatedAt,
    String recordUpdatedBy) implements PushRecordTicket {

  @Override
  public PushRecordTicketDto submitted() {
    return this.toBuilder()
        .status(PushRecordStatusType.REQUEST_SUBMITTED)
        .submittedAt(ZonedDateTime.now())
        .build();
  }

  @Override
  public PushRecordTicketDto failed(String reason) {
    return this.toBuilder()
        .status(PushRecordStatusType.REQUEST_FAILED)
        .progress(PushTicketProgress.FAILED)
        .failedReason(reason)
        .failedAt(ZonedDateTime.now())
        .build();
  }

  public static class PushRecordTicketDtoBuilder implements PushRecordTicketBuilder {

  }

}
