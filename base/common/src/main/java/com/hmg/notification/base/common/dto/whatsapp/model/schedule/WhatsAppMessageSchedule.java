package com.hmg.notification.base.common.dto.whatsapp.model.schedule;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppScheduledStatusType;
import java.time.ZonedDateTime;
import java.util.UUID;

public interface WhatsAppMessageSchedule {

  UUID entryId();

  UUID productId();

  UUID applicationId();

  UUID templateId();

  ZonedDateTime scheduledAt();

}
