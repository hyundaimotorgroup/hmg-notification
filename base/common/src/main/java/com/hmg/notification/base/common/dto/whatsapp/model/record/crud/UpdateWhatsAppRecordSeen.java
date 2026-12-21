package com.hmg.notification.base.common.dto.whatsapp.model.record.crud;

import java.time.ZonedDateTime;

public interface UpdateWhatsAppRecordSeen {

  String vendorMessageId();

  ZonedDateTime seenAt();
}
