package com.hmg.notification.base.common.dto.email.model.record;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import java.util.UUID;

public interface EmailRecordEntry {

  UUID productId();

  UUID applicationId();

  UUID entryId();

  SendType sendType();

  String senderEmail();

  UUID templateId();

  String templateName();
}
