package com.hmg.notification.base.common.ticket.ticket.push;

import com.hmg.notification.base.common.ticket.TemplateSendRequest;
import com.hmg.notification.base.common.ticket.ticket.RecordTicket;
import com.hmg.notification.base.common.ticket.topic.RecordTicketTopic;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PushUserIdRecordTicket(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    Long collectorId,
    Long recordSequence,
    String userId,
    String type,
    Map<String, String> parameters,
    ZonedDateTime requestedAt) implements RecordTicket, TemplateSendRequest {

  private static final RecordTicketTopic TOPIC = RecordTicketTopic.PUSH_RECORD;

  @Override
  public String getTopic() {
    return TOPIC.getTopic();
  }
}
