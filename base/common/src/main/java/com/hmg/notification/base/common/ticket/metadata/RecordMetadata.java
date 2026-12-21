package com.hmg.notification.base.common.ticket.metadata;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.hmg.notification.base.common.ticket.TemplateSendRequest;
import java.util.StringJoiner;
import java.util.UUID;

public interface RecordMetadata extends TemplateSendRequest, SendMetadata {

  UUID productId();

  UUID applicationId();

  UUID recordEntryId();

  Long collectorId();

  Long recordSequence();

  String getNotificationType();

  default String slot() {
    return "{" + productId().toString() + "}";
  }

  @JsonIgnore
  default String getKey() {
    // ex) send:sms:{productId}:applicationId:recordEntryId:records:collectorId:recordSequence
    return buildParentKeyJoiner(
        getNotificationType(),
        slot(),
        applicationId().toString(),
        recordEntryId().toString(),
        collectorId().toString(),
        recordSequence().toString()
    ).toString();
  }

  static StringJoiner buildParentKeyJoiner(
      String notificationType,
      String slot,
      String applicationId,
      String recordEntryId,
      String collectorId,
      String recordSequence) {
    return new StringJoiner(":")
        .add("send")
        .add(notificationType)
        .add(slot)
        .add(applicationId)
        .add(recordEntryId)
        .add("records")
        .add(collectorId)
        .add(recordSequence);
  }
}
