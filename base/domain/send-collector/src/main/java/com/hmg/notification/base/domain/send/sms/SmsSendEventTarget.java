package com.hmg.notification.base.domain.send.sms;

import com.hmg.notification.base.common.ticket.event.SendEventTarget;
import com.hmg.notification.base.common.ticket.metadata.RecordMetadata;
import com.hmg.notification.base.common.ticket.metadata.sms.SmsRecordMetadata;
import com.hmg.notification.base.common.ticket.ticket.RecordTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.SmsRecordTicket;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.Builder;

@Builder
public record SmsSendEventTarget(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    String billingKey,
    Long collectorId,
    Long recordSequence,
    String receiverNumber,
    Map<String, String> parameters,
    ZonedDateTime requestedAt
) implements SendEventTarget {

  @Override
  public RecordTicket toRecordTicket() {
    return SmsRecordTicket.builder()
        .productId(productId)
        .applicationId(applicationId)
        .recordEntryId(recordEntryId)
        .recordSequence(recordSequence)
        .billingKey(billingKey)
        .collectorId(collectorId)
        .receiverNumber(receiverNumber)
        .parameters(parameters)
        .requestedAt(requestedAt)
        .build();
  }

  @Override
  public RecordMetadata toRecordMetadata() {
    return SmsRecordMetadata.builder()
        .productId(productId)
        .applicationId(applicationId)
        .recordEntryId(recordEntryId)
        .recordSequence(recordSequence)
        .collectorId(collectorId)
        .receiverNumber(receiverNumber)
        .parameters(parameters)
        .requestedAt(requestedAt)
        .build();
  }
}
