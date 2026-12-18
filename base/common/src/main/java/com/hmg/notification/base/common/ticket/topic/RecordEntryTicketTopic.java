package com.hmg.notification.base.common.ticket.topic;


import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RecordEntryTicketTopic {
  EMAIL_RECORD_ENTRY("email-record-entry", "email-record-entry-dlq-step1"),
  PUSH_RECORD_ENTRY("push-record-entry", "push-record-entry-dlq-step1"),
  SMS_RECORD_ENTRY("sms-record-entry", "sms-record-entry-dlq-step1"),
  KAKAOTALK_RECORD_ENTRY("kakaotalk-record-entry", "kakaotalk-record-entry-dlq-step1"),
  SMS_RECORD_ENTRY_RESEND("sms-record-entry-resend", "sms-record-entry-resend-dlq-step1"),
  SMS_RECORD_ENTRY_SCHEDULE("sms-record-entry-schedule", "sms-record-entry-schedule-dlq-step1"),
  EMAIL_RECORD_ENTRY_SCHEDULE("email-record-entry-schedule", "email-record-entry-schedule-dlq-step1"),
  EMAIL_RECORD_ENTRY_RESEND("email-record-entry-resend", "email-record-entry-resend-dlq-step1"),
  PUSH_RECORD_ENTRY_SCHEDULE("push-record-entry-schedule", "push-record-entry-schedule-dlq-step1"),
  PUSH_RECORD_ENTRY_RESEND("push-record-entry-resend", "push-record-entry-resend-dlq-step1")
  ;

  private final String topic;
  private final String step1DLQTopic;

  public String getTopic(final DlqStepType step) {
    return switch (step) {
      case INITIAL -> topic;
      case STEP1, STEP2, STEP3 -> step1DLQTopic;
    };
  }
}
