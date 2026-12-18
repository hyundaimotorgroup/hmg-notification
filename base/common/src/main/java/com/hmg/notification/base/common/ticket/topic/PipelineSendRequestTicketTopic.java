package com.hmg.notification.base.common.ticket.topic;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PipelineSendRequestTicketTopic {
  SMS_SEND_REQUEST_TOPIC("pipeline-sms-send-request"),
  EMAIL_SEND_REQUEST_TOPIC("pipeline-email-send-request"),
  KAKAOTALK_SEND_REQUEST_TOPIC("pipeline-kakaotalk-send-request"),
  PUSH_SEND_REQUEST_TOPIC("pipeline-push-send-request"),
  WHATSAPP_SEND_REQUEST_TOPIC("pipeline-whatsapp-send-request");

  private final String topic;
}
