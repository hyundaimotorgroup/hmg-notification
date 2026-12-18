package com.hmg.notification.base.common.ticket.topic;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PipelineSendResultTicketTopic {
  PIPELINE_SEND_RESULT_TOPIC("pipeline-send-result");

  private final String topic;
}
