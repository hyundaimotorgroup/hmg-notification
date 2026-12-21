package com.hmg.notification.base.common.ticket.ticket.kakaotalk;

import com.hmg.notification.base.common.ticket.TemplateSendRequest;
import com.hmg.notification.base.common.ticket.ticket.RecordTicket;
import com.hmg.notification.base.common.ticket.ticket.kakaotalk.dlq.KakaotalkRecordStep1DLQTicket;
import com.hmg.notification.base.common.ticket.ticket.kakaotalk.dlq.KakaotalkRecordStep2DLQTicket;
import com.hmg.notification.base.common.ticket.topic.RecordTicketTopic;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.Builder;

@Builder
public record KakaotalkRecordTicket(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    String billingKey,
    Long collectorId,
    Long recordSequence,
    String receiverNumber,
    Map<String, String> parameters,
    ZonedDateTime requestedAt) implements RecordTicket, TemplateSendRequest, KakaotalkReceiver {

  private static final RecordTicketTopic TOPIC = RecordTicketTopic.KAKAOTALK_RECORD;

  @Override
  public String getTopic() {
    return TOPIC.getTopic();
  }

  public KakaotalkRecordStep1DLQTicket toStep1DLQTicket() {
    return new KakaotalkRecordStep1DLQTicket(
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

  public <ENTITY> KakaotalkRecordStep2DLQTicket<ENTITY> toStep2DLQTicket(ENTITY entity) {
    return new KakaotalkRecordStep2DLQTicket<>(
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
