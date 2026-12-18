package com.hmg.notification.base.common.ticket.topic;


import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RecordTicketTopic {
  EMAIL_RECORD(
      "email-record",
      "email-record-dlq-step1",
      "email-record-dlq-step2",
      null),
  PUSH_RECORD(
      "push-record",
      "push-record-dlq-step1",
      "push-record-dlq-step2",
      null),
  SMS_RECORD(
      "sms-record",
      "sms-record-dlq-step1",
      "sms-record-dlq-step2",
      null),
  KAKAOTALK_RECORD(
      "kakaotalk-record",
      "kakaotalk-record-dlq-step1",
      "kakaotalk-record-dlq-step2",
      null),
  SMS_RECORD_RESEND(
      "sms-record-resend",
      "sms-record-resend-dlq-step1",
      "sms-record-resend-dlq-step2",
      "sms-record-resend-dlq-step3"),
  PUSH_RECORD_RESEND(
      "push-record-resend",
      "push-record-resend-dlq-step1",
      "push-record-resend-dlq-step2",
      "push-record-resend-dlq-step3"),
  SMS_SCHEDULE(
      "sms-record-schedule",
      "sms-record-schedule-dlq-step1",
      null,
      null
  ),
  EMAIL_SCHEDULE(
      "email-record-schedule",
      "email-record-schedule-dlq-step1",
      null,
      null
  ),
  EMAIL_RECORD_RESEND(
      "email-record-resend",
      "email-record-resend-dlq-step1",
      "email-record-resend-dlq-step2",
      "email-record-resend-dlq-step3"
  ),
  WHATSAPP_RECORD(
      "whatsapp-record",
      "whatsapp-record-dlq-step1",
      "whatsapp-record-dlq-step2",
      null
  ),
  PUSH_SCHEDULE(
      "push-record-schedule",
    "push-record-schedule-dlq-step1",
      null,
      null
  ),
  ;

  private final String topic;
  private final String step1DLQTopic;
  private final String step2DLQTopic;
  private final String step3DLQTopic;

  public String getTopic(final DlqStepType step) {
    return switch (step) {
      case INITIAL -> topic;
      case STEP1 -> step1DLQTopic;
      case STEP2 -> step2DLQTopic;
      case STEP3 -> step3DLQTopic;
    };
  }
}
