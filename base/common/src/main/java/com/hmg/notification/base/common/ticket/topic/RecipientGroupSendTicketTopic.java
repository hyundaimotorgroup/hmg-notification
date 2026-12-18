package com.hmg.notification.base.common.ticket.topic;


import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RecipientGroupSendTicketTopic {
  SMS_RECIPIENT_GROUP_SEND("sms-recipient-group-send"),
  EMAIL_RECIPIENT_GROUP_SEND("email-recipient-group-send"),
  PUSH_RECIPIENT_GROUP_SEND("push-recipient-group-send");

  private final String topic;

  public String getTopic(final DlqStepType step) {
    return switch (step) {
      case INITIAL, STEP1, STEP2, STEP3 -> topic;
    };
  }
}
