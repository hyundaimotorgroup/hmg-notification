package com.hmg.notification.base.common.dto.push.model.record;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.support.Publishable;
import com.hmg.notification.base.common.support.ResendEntryStatus;
import com.hmg.notification.base.common.support.Schedulable;
import com.hmg.notification.base.common.support.SendCloseable;
import java.util.UUID;

public interface PushRecordEntry extends Publishable, ResendEntryStatus, Schedulable, SendCloseable {

  UUID productId();

  UUID applicationId();

  UUID entryId();

  SendType sendType();

  UUID templateId();

  String templateName();
}
