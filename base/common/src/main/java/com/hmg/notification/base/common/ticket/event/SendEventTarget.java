package com.hmg.notification.base.common.ticket.event;

import com.hmg.notification.base.common.ticket.TemplateSendRequest;
import com.hmg.notification.base.common.ticket.metadata.RecordMetadata;
import com.hmg.notification.base.common.ticket.ticket.RecordTicket;
import java.util.UUID;

public interface SendEventTarget extends TemplateSendRequest {

  UUID productId();

  UUID applicationId();

  UUID recordEntryId();

  Long collectorId();

  Long recordSequence();

  RecordTicket toRecordTicket();

  RecordMetadata toRecordMetadata();
}
