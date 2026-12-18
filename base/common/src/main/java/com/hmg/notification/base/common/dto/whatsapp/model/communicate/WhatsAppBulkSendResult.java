package com.hmg.notification.base.common.dto.whatsapp.model.communicate;

import java.util.Collection;
import java.util.UUID;

public interface WhatsAppBulkSendResult {

  UUID entryId();

  UUID templateId();

  Collection<? extends WhatsAppSendResult> tickets();

}
