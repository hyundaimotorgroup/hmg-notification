package com.hmg.notification.base.common.ticket.metadata.email;

import com.hmg.notification.base.common.ticket.metadata.RecordEntryMetadata;
import com.hmg.notification.base.common.ticket.ticket.RecordEntryTicket;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record EmailRecordEntryMetadata(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    UUID templateId,
    ZonedDateTime publishedAt,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime scheduledAt,
    Boolean dryRun
) implements RecordEntryMetadata {

  private static final String NOTIFICATION_TYPE = "email";

  @Override
  public String getNotificationType() {
    return NOTIFICATION_TYPE;
  }

  public static EmailRecordEntryMetadata of(RecordEntryTicket ticket) {
    return EmailRecordEntryMetadata.builder()
        .productId(ticket.productId())
        .applicationId(ticket.applicationId())
        .recordEntryId(ticket.recordEntryId())
        .templateId(ticket.templateId())
        .publishedAt(ticket.publishedAt())
        .requestClosedAt(ticket.requestClosedAt())
        .submitClosedAt(ticket.submitClosedAt())
        .scheduledAt(ticket.scheduledAt())
        .build();
  }
}
