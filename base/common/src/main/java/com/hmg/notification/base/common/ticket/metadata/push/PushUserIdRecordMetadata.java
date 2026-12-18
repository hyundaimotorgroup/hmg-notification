package com.hmg.notification.base.common.ticket.metadata.push;

import com.hmg.notification.base.common.ticket.metadata.RecordMetadata;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PushUserIdRecordMetadata(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    Long collectorId,
    Long recordSequence,
    String userId,
    String type,
    Map<String, String> parameters,
    ZonedDateTime requestedAt) implements RecordMetadata {

  private static final String NOTIFICATION_TYPE = "push";

  @Override
  public String getNotificationType() {
    return NOTIFICATION_TYPE;
  }
}
