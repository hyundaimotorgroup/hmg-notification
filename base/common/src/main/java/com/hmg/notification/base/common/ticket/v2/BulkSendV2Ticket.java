package com.hmg.notification.base.common.ticket.v2;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;
import java.time.ZonedDateTime;
import java.util.UUID;

public interface BulkSendV2Ticket extends SendV2Ticket {

  UUID productId();

  UUID applicationId();

  UUID entryId();

  UUID templateId();

  String templateName();

  ZonedDateTime requestClosedAt();

  ZonedDateTime submitClosedAt();

  ZonedDateTime scheduledAt();

  SendType sendType();

  String trackingKey();
  
  String bulkId();

  DlqStepType dlqStepType();

  @Override
  default String getKey() {
    return bulkId();
  }

}
