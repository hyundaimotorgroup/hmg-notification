package com.hmg.notification.base.common.ticket.ticket.push;

import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import com.hmg.notification.base.common.dto.push.model.record.PushRecord;
import com.hmg.notification.base.common.ticket.ticket.RecordResendTicket;
import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;
import com.hmg.notification.base.common.ticket.topic.RecordTicketTopic;
import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;
import lombok.With;

public record PushRecordResendTicket(
    @With Integer recordId,
    UUID productId,
    UUID applicationId,
    UUID entryId,
    Long collectorId,
    Long recordSequence,
    Integer payloadId,
    UUID templateId,
    String templateName,
    String deviceUuid,

    String methodKey,

    UUID deviceId,
    String alias,

    String model,
    String os,
    String osVersion,
    String appVersion,
    PlatformType platform,
    String locale,
    String token,

    Set<String> tags,

    String payload,
    @With String awsMessageId,

    @With PushRecordStatusType status,
    @With String failedReason,
    Boolean dryRun,

    ZonedDateTime submitClosedAt,
    ZonedDateTime deliveredAt,

    @With Boolean ableToResend,

    @With Long retryCount
    ) implements PushRecord, RecordResendTicket {

  private static final RecordTicketTopic TOPIC = RecordTicketTopic.PUSH_RECORD_RESEND;

  @Override
  public UUID recordEntryId() {
    return entryId;
  }

  @Override
  public String getTopic(DlqStepType step) {
    return TOPIC.getTopic(step);
  }

  public static PushRecordResendTicket of(
      final PushRecord record,
      final UUID newEntryId,
      final Boolean dryRun,
      final ZonedDateTime submitClosedAt) {
    return new PushRecordResendTicket(
        record.recordId(),
        record.productId(),
        record.applicationId(),
        newEntryId,
        record.collectorId(),
        record.recordSequence(),
        record.payloadId(),
        record.templateId(),
        record.templateName(),
        record.deviceUuid(),
        record.methodKey(),
        record.deviceId(),
        record.alias(),
        record.model(),
        record.os(),
        record.osVersion(),
        record.appVersion(),
        record.platform(),
        record.locale(),
        record.token(),
        record.tags(),
        record.payload(),
        null,
        PushRecordStatusType.REQUEST_ACCEPTED,
        null,
        dryRun,
        submitClosedAt,
        null,
        null,
        0L
    );
  }

  public PushRecordResendTicket withIncreasedRetryCount() {
    return this.withRetryCount(retryCount != null ? retryCount + 1L : 1L);
  }
}
