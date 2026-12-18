package com.hmg.notification.base.common.dto.whatsapp.model.record;

import com.hmg.notification.base.common.support.Publishable;
import java.util.UUID;

public interface WhatsAppRecordEntryResult extends WhatsAppRecordEntry, Publishable {

  UUID entryId();

}
