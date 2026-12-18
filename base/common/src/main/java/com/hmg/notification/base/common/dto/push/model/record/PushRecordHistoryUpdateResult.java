package com.hmg.notification.base.common.dto.push.model.record;

import java.util.UUID;

public interface PushRecordHistoryUpdateResult {

  UUID recordEntryId();

  Boolean updated();

}
