package com.hmg.notification.base.domain.send.sms;

import com.hmg.notification.base.common.ticket.event.RecipientGroupSendEvent;
import com.hmg.notification.base.common.ticket.metadata.RecordEntryMetadata;
import com.hmg.notification.base.common.ticket.metadata.sms.SmsRecordEntryMetadata;
import com.hmg.notification.base.common.ticket.ticket.RecipientGroupSendTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.SmsRecipientGroupSendTicket;
import com.hmg.notification.base.domain.send.excel.ExcelReceiverType;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record SmsRecipientGroupSendEvent(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    UUID templateId,
    UUID groupId,
    String billingKey,
    ZonedDateTime publishedAt,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime scheduledAt
) implements RecipientGroupSendEvent {

  @Override
  public String getReceiverTypeKey() {
    return ExcelReceiverType.SMS.getKeyName();
  }

  @Override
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
        .build();
  }

  @Override
  public RecipientGroupSendTicket toRecipientGroupSendTicket() {
    return SmsRecipientGroupSendTicket.builder()
        .recordEntryId(recordEntryId)
        .productId(productId)
        .applicationId(applicationId)
        .templateId(templateId)
        .groupId(groupId)
        .publishedAt(publishedAt)
        .requestClosedAt(requestClosedAt)
        .submitClosedAt(submitClosedAt)
        .scheduledAt(scheduledAt)
        .billingKey(billingKey)
        .retryCount(0L)
        .build();
  }
}
