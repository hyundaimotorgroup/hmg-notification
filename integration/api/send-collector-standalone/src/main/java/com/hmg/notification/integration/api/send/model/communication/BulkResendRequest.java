package com.hmg.notification.integration.api.send.model.communication;

import com.hmg.notification.base.common.ticket.event.ResendEvent;
import java.time.ZonedDateTime;
import java.util.UUID;

public interface BulkResendRequest {

  String recordId();

  Boolean dryRun();

  ResendEvent toResendEvent(UUID productId, UUID applicationId, ZonedDateTime publishedAt);

//  BulkSendRecordResponse toBulkSendRecordResponse(UUID newRecordId);

}
