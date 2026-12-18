package com.hmg.notification.base.common.dto.sms.model.record;

import com.hmg.notification.base.common.support.Publishable;
import com.hmg.notification.base.common.support.ResendEntryStatus;
import com.hmg.notification.base.common.support.SendCloseable;

public interface SmsRecordEntryResult extends SmsRecordEntry, ResendEntryStatus, Publishable, SendCloseable {

}
