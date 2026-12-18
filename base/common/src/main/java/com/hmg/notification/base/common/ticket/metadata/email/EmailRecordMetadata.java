package com.hmg.notification.base.common.ticket.metadata.email;

import com.hmg.notification.base.common.ticket.metadata.RecordMetadata;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.Builder;

@Builder
public record EmailRecordMetadata(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    Long collectorId,
    Long recordSequence,
    String email,
    String name,
    Map<String, String> parameters,
    ZonedDateTime requestedAt) implements RecordMetadata {

  private static final String NOTIFICATION_TYPE = "email";

  public String getNotificationType() {
    return NOTIFICATION_TYPE;
  }
}
