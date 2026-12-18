package com.hmg.notification.base.common.dto.push.model.record;

import com.hmg.notification.base.common.support.Publishable;
import com.hmg.notification.base.common.support.Schedulable;
import com.hmg.notification.base.common.support.SendCloseable;
import java.util.UUID;

public interface PushRecordEntryResult extends PushRecordEntry, Publishable, SendCloseable,
    Schedulable {

  UUID productId();

  UUID applicationId();

}
