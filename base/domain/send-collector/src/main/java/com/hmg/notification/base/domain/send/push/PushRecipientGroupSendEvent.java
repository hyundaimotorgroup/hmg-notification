package com.hmg.notification.base.domain.send.push;

import com.hmg.notification.base.common.ticket.event.RecipientGroupSendEvent;
import com.hmg.notification.base.common.ticket.metadata.RecordEntryMetadata;
import com.hmg.notification.base.common.ticket.metadata.push.PushRecordEntryMetadata;
import com.hmg.notification.base.common.ticket.ticket.RecipientGroupSendTicket;
import com.hmg.notification.base.common.ticket.ticket.push.PushRecipientGroupSendTicket;
import com.hmg.notification.base.domain.send.excel.ExcelReceiverType;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PushRecipientGroupSendEvent(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    UUID templateId,
    UUID groupId,
    ZonedDateTime publishedAt,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime scheduledAt
) implements RecipientGroupSendEvent {

  @Override
  public String getReceiverTypeKey() {
    return ExcelReceiverType.PUSH.getKeyName();
  }

  @Override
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
        .build();
  }

  @Override
  public RecipientGroupSendTicket toRecipientGroupSendTicket() {
    return PushRecipientGroupSendTicket.builder()
        .productId(productId)
        .applicationId(applicationId)
        .recordEntryId(recordEntryId)
        .templateId(templateId)
        .groupId(groupId)
        .publishedAt(publishedAt)
        .requestClosedAt(requestClosedAt)
        .submitClosedAt(submitClosedAt)
        .scheduledAt(scheduledAt)
        .retryCount(0L)
        .build();
  }
}
