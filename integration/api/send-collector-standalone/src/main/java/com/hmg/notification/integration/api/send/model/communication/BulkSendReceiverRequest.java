package com.hmg.notification.integration.api.send.model.communication;

import com.hmg.notification.base.common.ticket.event.SendEventTarget;
import java.time.ZonedDateTime;
import java.util.UUID;

public interface BulkSendReceiverRequest {

  SendEventTarget toSendEventTarget(
      UUID productId,
      UUID applicationId,
      UUID recordEntryId,
      String billingKey,
      Long collectorId,
      Long recordSequence,
      ZonedDateTime requestedAt);
}
