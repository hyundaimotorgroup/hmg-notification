package com.hmg.notification.base.common.ticket.metadata.kakaotalk;

import com.hmg.notification.base.common.ticket.metadata.RecordEntryMetadata;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record KakaotalkRecordEntryMetadata(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    UUID templateId,
    ZonedDateTime publishedAt,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime scheduledAt,
    Boolean dryRun
) implements RecordEntryMetadata {

  private static final String NOTIFICATION_TYPE = "kakaotalk";

  @Override
  public String getNotificationType() {
    return NOTIFICATION_TYPE;
  }
}
