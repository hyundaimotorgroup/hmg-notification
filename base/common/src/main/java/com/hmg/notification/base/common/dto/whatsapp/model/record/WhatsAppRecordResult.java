package com.hmg.notification.base.common.dto.whatsapp.model.record;

import com.hmg.notification.base.common.support.Creatable;
import com.hmg.notification.base.common.support.Updatable;

public interface WhatsAppRecordResult extends WhatsAppRecord, Creatable, Updatable {

  Long recordId();

}
