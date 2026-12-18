package com.hmg.notification.integration.api.send.model.communication;

public interface BulkSendRecordResponse {

  Long bulkRecordNumber();

  static Long buildBulkRecordNumber(Long collectorId, Long recordSequence) {
    return Long.parseLong(collectorId.toString() + recordSequence.toString());
  }
}
