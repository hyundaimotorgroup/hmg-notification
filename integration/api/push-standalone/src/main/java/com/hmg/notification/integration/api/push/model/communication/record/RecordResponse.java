package com.hmg.notification.integration.api.push.model.communication.record;

import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import com.hmg.notification.base.common.dto.push.model.record.ticket.PushRecordTicket;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record RecordResponse(
    Long recordNumber,
    UUID recordId,
    Long bulkRecordNumber,
    UUID applicationId,
    UUID templateId,
    String templateName,
    UUID deviceId,
    String alias,
    PushRecordStatusType status,
    ZonedDateTime requestedAt,
    ZonedDateTime submittedAt,
    ZonedDateTime failedAt,
    String failedReason) {

  public static final RecordResponse EMPTY = RecordResponse.builder().build();

  public static RecordResponse of(final PushRecordTicket ticket) {
    Long bulkRecordNumber = null;
    if(ticket.collectorId() != null && ticket.recordSequence() != null) {
      bulkRecordNumber = Long.parseLong(ticket.collectorId().toString() + ticket.recordSequence().toString());
    }

    return RecordResponse.builder()
        .recordNumber(ticket.recordId())
        .recordId(ticket.entryId())
        .bulkRecordNumber(bulkRecordNumber)
        .applicationId(ticket.applicationId())
        .templateId(ticket.templateId())
        .templateName(ticket.templateName())
        .status(ticket.status())
        .deviceId(ticket.deviceId())
        .alias(ticket.alias())
        .requestedAt(ticket.requestedAt())
        .submittedAt(ticket.submittedAt())
        .failedReason(ticket.failedReason())
        .failedAt(ticket.failedAt())
        .build();
  }
}
