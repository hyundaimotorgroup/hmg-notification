package com.hmg.notification.base.common.ticket.metadata.push;

import com.hmg.notification.base.common.ticket.metadata.RecordSnapshotMetadata;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PushRecordEntitySnapshotMetadata<ENTITY>(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    Long collectorId,
    Long recordSequence,
    ENTITY entity) implements RecordSnapshotMetadata<ENTITY> {

  private static final String NOTIFICATION_TYPE = "push";

  @Override
  public String getNotificationType() {
    return NOTIFICATION_TYPE;
  }
}
