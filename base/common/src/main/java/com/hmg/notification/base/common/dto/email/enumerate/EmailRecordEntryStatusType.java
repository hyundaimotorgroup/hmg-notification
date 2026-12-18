package com.hmg.notification.base.common.dto.email.enumerate;

public enum EmailRecordEntryStatusType {
  BULK_SEND_ACCEPTED, // 대량 발송 예정
  BULK_SEND_SUBMITTING, // 대량 발송 진행 중
  BULK_SEND_CANCELED, // 대량 발송 취소
  BULK_SEND_STOPPED, // 대량 발송 중단
  BULK_SEND_FINISHED; // 대량 발송 종료
}
