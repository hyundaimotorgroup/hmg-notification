package com.hmg.notification.base.domain.send.excel;

import com.hmg.notification.base.common.ticket.event.SendEventTarget;
import java.time.ZonedDateTime;
import java.util.UUID;

public interface ExcelReceiver {

  SendEventTarget toSendEventTarget(
      UUID productId,
      UUID applicationId,
      UUID recordEntryId,
      String billingKey,
      Long collectorId,
      Long recordSequence,
      ZonedDateTime requestedAt);
}
