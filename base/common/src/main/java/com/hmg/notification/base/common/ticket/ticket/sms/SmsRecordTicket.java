package com.hmg.notification.base.common.ticket.ticket.sms;

import com.hmg.notification.base.common.ticket.TemplateSendRequest;
import com.hmg.notification.base.common.ticket.ticket.RecordTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.dlq.SmsRecordStep1DLQTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.dlq.SmsRecordStep2DLQTicket;
import com.hmg.notification.base.common.ticket.topic.RecordTicketTopic;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.Builder;

@Builder
public record SmsRecordTicket(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    String billingKey,
    Long collectorId,
    Long recordSequence,
    String receiverNumber,
    Map<String, String> parameters,
    ZonedDateTime requestedAt) implements RecordTicket, TemplateSendRequest, SmsReceiver {

  private static final RecordTicketTopic TOPIC = RecordTicketTopic.SMS_RECORD;

  @Override
  public String getTopic() {
    return TOPIC.getTopic();
  }

  public SmsRecordStep1DLQTicket toStep1DLQTicket() {
    return new SmsRecordStep1DLQTicket(
        productId,
        applicationId,
        recordEntryId,
        billingKey,
        collectorId,
        recordSequence,
        receiverNumber,
        parameters,
        requestedAt,
        0L);
  }

  public <ENTITY> SmsRecordStep2DLQTicket<ENTITY> toStep2DLQTicket(ENTITY entity) {
    return new SmsRecordStep2DLQTicket<>(
        productId(),
        applicationId(),
        recordEntryId(),
        billingKey(),
        collectorId(),
        recordSequence(),
        entity,
        0L);
  }
}
