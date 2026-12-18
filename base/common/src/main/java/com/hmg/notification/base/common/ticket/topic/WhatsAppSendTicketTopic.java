package com.hmg.notification.base.common.ticket.topic;

import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum WhatsAppSendTicketTopic {
  WHATSAPP_SEND_REQUEST(
      "whatsapp-send-request",
      "whatsapp-send-request-dlq-step1",
      "whatsapp-send-request-dlq-step2"
  );

  private final String topic;
  private final String step1DLQTopic;
  private final String step2DLQTopic;

  public String getTopic(final DlqStepType step) {
    return switch (step) {
      case INITIAL -> topic;
      case STEP1 -> step1DLQTopic;
      case STEP2 -> step2DLQTopic;
      case STEP3 -> throw new IllegalStateException(
          "WHATSAPP_SEND_REQUEST topic does not support DLQ STEP3");
    };
  }
}
