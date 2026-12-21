package com.hmg.notification.base.common.dto.sms.model.record;

import com.hmg.notification.base.common.support.Creatable;
import com.hmg.notification.base.common.support.Submittable;
import java.time.ZonedDateTime;

public interface SmsRecordWithEntryResult
    extends SmsRecordWithEntry, Submittable, Creatable
{
  ZonedDateTime requestedAt();

}
