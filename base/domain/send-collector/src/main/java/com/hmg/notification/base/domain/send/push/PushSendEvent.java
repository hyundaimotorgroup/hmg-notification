package com.hmg.notification.base.domain.send.push;

import com.hmg.notification.base.common.ticket.event.SendEvent;
import com.hmg.notification.base.common.ticket.metadata.RecordEntryMetadata;
import com.hmg.notification.base.common.ticket.metadata.push.PushRecordEntryMetadata;
import com.hmg.notification.base.common.ticket.ticket.RecordEntryTicket;
import com.hmg.notification.base.common.ticket.ticket.push.PushRecordEntryTicket;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PushSendEvent(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    UUID templateId,
    ZonedDateTime publishedAt,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime scheduledAt,
    Boolean dryRun
) implements SendEvent {

  public RecordEntryMetadata toRecordEntryMetadata() {
    return PushRecordEntryMetadata.builder()
        .productId(productId)
        .applicationId(applicationId)
        .recordEntryId(recordEntryId)
        .templateId(templateId)
        .publishedAt(publishedAt)
        .requestClosedAt(requestClosedAt)
        .submitClosedAt(submitClosedAt)
        .scheduledAt(scheduledAt)
        .dryRun(dryRun)
        .build();
  }

  // TODO: resend flag must be implemented when developing resend logic
  @Override
  public Boolean resend() {
    return false;
  }

  @Override
  public RecordEntryTicket toRecordEntryTicket() {
    return PushRecordEntryTicket.builder()
        .productId(productId)
        .applicationId(applicationId)
        .recordEntryId(recordEntryId)
        .templateId(templateId)
        .publishedAt(publishedAt)
        .requestClosedAt(requestClosedAt)
        .submitClosedAt(submitClosedAt)
        .scheduledAt(scheduledAt)
        .build();
  }
}
