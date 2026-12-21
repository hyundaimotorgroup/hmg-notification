package com.hmg.notification.base.common.ticket.event;

import com.hmg.notification.base.common.ticket.metadata.RecordEntryMetadata;
import com.hmg.notification.base.common.ticket.ticket.RecipientGroupSendTicket;
import java.time.ZonedDateTime;
import java.util.UUID;

public interface RecipientGroupSendEvent {

  UUID productId();

  UUID applicationId();

  UUID recordEntryId();

  UUID templateId();

  UUID groupId();

  ZonedDateTime publishedAt();

  ZonedDateTime requestClosedAt();

  ZonedDateTime submitClosedAt();

  ZonedDateTime scheduledAt();

  String getReceiverTypeKey();

  RecordEntryMetadata toRecordEntryMetadata();

  RecipientGroupSendTicket toRecipientGroupSendTicket();
}
