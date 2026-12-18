package com.hmg.notification.integration.api.send.model.communication;

import com.hmg.notification.base.common.ticket.event.RecipientGroupSendEvent;
import com.hmg.notification.base.common.ticket.event.ScheduleEvent;
import java.time.ZonedDateTime;
import java.util.UUID;

public interface BulkSendRecipientGroupRequest {

  String templateId();

  String groupId();

  String requestClosedAt();

  String submitClosedAt();

  String scheduledAt();

  RecipientGroupSendEvent toEvent(UUID productId, UUID applicationId, UUID recordEntryId, ZonedDateTime publishedAt);

  ScheduleEvent toScheduleEvent(UUID recordEntryId, UUID productId, UUID applicationId, ZonedDateTime scheduledAt);
}