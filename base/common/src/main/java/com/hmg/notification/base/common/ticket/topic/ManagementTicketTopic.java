package com.hmg.notification.base.common.ticket.topic;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ManagementTicketTopic {
  EMAIL_MANAGEMENT("email-management"),
  SMS_MANAGEMENT("sms-management"),
  PUSH_MANAGEMENT("push-management"),
  KAKAOTALK_MANAGEMENT("kakaotalk-management");

  private final String topic;
}
