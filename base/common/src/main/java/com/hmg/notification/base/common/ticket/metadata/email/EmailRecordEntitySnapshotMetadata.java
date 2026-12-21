package com.hmg.notification.base.common.ticket.metadata.email;

import com.hmg.notification.base.common.ticket.metadata.RecordSnapshotMetadata;
import java.util.UUID;
import lombok.Builder;

@Builder
public record EmailRecordEntitySnapshotMetadata<ENTITY>(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    Long collectorId,
    Long recordSequence,
    ENTITY entity) implements RecordSnapshotMetadata<ENTITY> {

  private static final String NOTIFICATION_TYPE = "email";

  @Override
  public String getNotificationType() {
    return NOTIFICATION_TYPE;
  }
}
