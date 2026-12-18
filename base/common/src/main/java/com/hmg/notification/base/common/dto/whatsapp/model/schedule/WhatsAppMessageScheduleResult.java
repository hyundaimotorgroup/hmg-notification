package com.hmg.notification.base.common.dto.whatsapp.model.schedule;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppScheduledStatusType;
import com.hmg.notification.base.common.support.Creatable;
import com.hmg.notification.base.common.support.Updatable;

public interface WhatsAppMessageScheduleResult extends WhatsAppMessageSchedule, Creatable,
    Updatable {

  WhatsAppScheduledStatusType status();

}
