package com.hmg.notification.base.common.dto.event.model;

import java.util.UUID;

public interface RecordStatusChangedResult {

  UUID recordId();

  Long bulkRecordNumber();

  String failedReason();

}
