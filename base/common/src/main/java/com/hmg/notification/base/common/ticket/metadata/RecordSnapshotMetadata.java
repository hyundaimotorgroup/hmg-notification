package com.hmg.notification.base.common.ticket.metadata;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.UUID;

public interface RecordSnapshotMetadata<ENTITY> extends SendMetadata {

  UUID productId();

  UUID applicationId();

  UUID recordEntryId();

  Long collectorId();

  Long recordSequence();

  ENTITY entity();

  String getNotificationType();

  default String slot() {
    return "{" + productId().toString() + "}";
  }

  @JsonIgnore
  default String getEntityKey() {
    // ex) send:sms:{productId}:applicationId:recordEntryId:records:collectorId:recordSequence:entity
    return RecordMetadata.buildParentKeyJoiner(
            getNotificationType(),
            slot(),
            applicationId().toString(),
            recordEntryId().toString(),
            collectorId().toString(),
            recordSequence().toString()
        )
        .add("entity")
        .toString();
  }

  @JsonIgnore
  default String getRetryCountKey() {
    // ex) send:sms:{productId}:applicationId:recordEntryId:records:collectorId:recordSequence:retryCount
    return RecordMetadata.buildParentKeyJoiner(
            getNotificationType(),
            slot(),
            applicationId().toString(),
            recordEntryId().toString(),
            collectorId().toString(),
            recordSequence().toString()
        )
        .add("retryCount")
        .toString();
  }
}
