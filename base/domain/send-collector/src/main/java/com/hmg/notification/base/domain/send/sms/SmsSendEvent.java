package com.hmg.notification.base.domain.send.sms;

import com.hmg.notification.base.common.ticket.event.SendEvent;
import com.hmg.notification.base.common.ticket.metadata.RecordEntryMetadata;
import com.hmg.notification.base.common.ticket.metadata.sms.SmsRecordEntryMetadata;
import com.hmg.notification.base.common.ticket.ticket.RecordEntryTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.SmsRecordEntryTicket;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record SmsSendEvent(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    UUID templateId,
    ZonedDateTime publishedAt,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime scheduledAt,
    Boolean resend,
    Boolean dryRun
) implements SendEvent {

  public RecordEntryMetadata toRecordEntryMetadata() {
    return SmsRecordEntryMetadata.builder()
        .productId(productId)
        .applicationId(applicationId)
        .recordEntryId(recordEntryId)
        .templateId(templateId)
        .publishedAt(publishedAt)
        .requestClosedAt(requestClosedAt)
        .submitClosedAt(submitClosedAt)
        .scheduledAt(scheduledAt)
        .resend(resend)
        .dryRun(dryRun)
        .build();
  }

  @Override
  public RecordEntryTicket toRecordEntryTicket() {
    return SmsRecordEntryTicket.builder()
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
