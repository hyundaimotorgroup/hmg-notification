package com.hmg.notification.integration.consumer.push.model.enumerate;

public enum RecordEntryFetchStatus {
  SUCCESS,
  NOT_FOUND,
  DB_ERROR,
  SEND_TYPE_MISMATCH,
  SUBMIT_NOT_CLOSED;
}
