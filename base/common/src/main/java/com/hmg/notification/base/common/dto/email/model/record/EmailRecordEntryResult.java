package com.hmg.notification.base.common.dto.email.model.record;

import com.hmg.notification.base.common.support.Creatable;
import com.hmg.notification.base.common.support.Publishable;
import com.hmg.notification.base.common.support.ResendEntryStatus;
import com.hmg.notification.base.common.support.Schedulable;
import com.hmg.notification.base.common.support.SendCloseable;
import com.hmg.notification.base.common.support.Updatable;

public interface EmailRecordEntryResult
    extends EmailRecordEntry, ResendEntryStatus, Publishable, SendCloseable, Schedulable, Creatable, Updatable {

}
