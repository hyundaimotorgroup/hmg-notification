package com.hmg.notification.base.common.dto.rcs.model.record.crud;

import java.time.ZonedDateTime;

public interface UpdateRcsRecordSeen {

  String vendorMessageId();

  ZonedDateTime seenAt();

}
