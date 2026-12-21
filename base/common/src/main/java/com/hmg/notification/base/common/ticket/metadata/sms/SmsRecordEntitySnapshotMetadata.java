package com.hmg.notification.base.common.ticket.metadata.sms;

import com.hmg.notification.base.common.ticket.metadata.RecordSnapshotMetadata;
import java.util.UUID;
import lombok.Builder;

@Builder
public record SmsRecordEntitySnapshotMetadata<ENTITY>(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    Long collectorId,
    Long recordSequence,
    ENTITY entity) implements RecordSnapshotMetadata<ENTITY> {

  private static final String NOTIFICATION_TYPE = "sms";

  @Override
  public String getNotificationType() {
    return NOTIFICATION_TYPE;
  }
}
