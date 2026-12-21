package com.hmg.notification.integration.api.send.model.communication;

import com.hmg.notification.base.common.ticket.event.ScheduleEvent;
import com.hmg.notification.base.common.ticket.event.SendEvent;
import com.hmg.notification.base.common.ticket.event.SendEventTarget;
import io.micrometer.common.util.StringUtils;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

public interface BulkSendRequest<TARGET extends SendEventTarget> {

  List<? extends BulkSendReceiverRequest> recipients();

  String templateId();

  String recordId();

  String requestClosedAt();

  String submitClosedAt();

  Boolean dryRun();

  SendEvent toSendEvent(UUID productId, UUID applicationId, UUID recordEntryId, ZonedDateTime publishedAt);

  ScheduleEvent toScheduleEvent(UUID recordEntryId, UUID productId, UUID applicationId, String templateId, ZonedDateTime scheduledAt);

  default List<SendEventTarget> toSendEventTargets(UUID productId, UUID applicationId, UUID recordEntryId, String billingKey, Long collectorId, Long lastSequence,
      ZonedDateTime requestedAt) {
    return IntStream.range(0, recipients().size())
        .mapToObj(index -> {
          var sequence = lastSequence + index;
          return recipients().get(index).toSendEventTarget(productId, applicationId, recordEntryId, billingKey, collectorId, sequence, requestedAt);
        })
        .toList();
  }

  BulkSendRecordResponse toBulkSendRecordResponse(TARGET sendEventTarget);

  default boolean isInitialSend() {
    return recordId() == null && StringUtils.isNotBlank(templateId());
  }

  default boolean isContinuousSend() {
    return StringUtils.isNotBlank(recordId());
  }
}
