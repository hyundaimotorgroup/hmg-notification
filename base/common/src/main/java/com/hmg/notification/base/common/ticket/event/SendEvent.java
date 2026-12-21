package com.hmg.notification.base.common.ticket.event;

import com.hmg.notification.base.common.ticket.metadata.RecordEntryMetadata;
import com.hmg.notification.base.common.ticket.ticket.RecordEntryTicket;
import java.time.ZonedDateTime;
import java.util.UUID;

public interface SendEvent {

  UUID productId();

  UUID applicationId();

  UUID recordEntryId();

  UUID templateId();

  ZonedDateTime publishedAt();

  ZonedDateTime requestClosedAt();

  ZonedDateTime submitClosedAt();

  Boolean resend();

  Boolean dryRun();

  RecordEntryMetadata toRecordEntryMetadata();

  RecordEntryTicket toRecordEntryTicket();
}
