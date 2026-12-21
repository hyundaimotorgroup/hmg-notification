package com.hmg.notification.integration.api.webhook.model.communication.infobip.rcs;

import java.time.ZonedDateTime;
import java.util.List;

/*
  Reference by : https://www.infobip.com/docs/api/channels/rcs/rcs-logs-and-status-reports/receive-seen-reports-rcs
 */
public record InfobipRcsSeenEvent(
    List<InfobipRcsSeen> results
) {

  public record InfobipRcsSeen(
      String messageId,
      String from,
      String to,
      ZonedDateTime sentAt,
      ZonedDateTime seenAt,
      String applicationId,
      String entityId,
      String campaignReferenceId
  ) {}

}
