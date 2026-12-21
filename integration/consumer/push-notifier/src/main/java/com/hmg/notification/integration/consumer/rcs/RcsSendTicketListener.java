package com.hmg.notification.integration.consumer.rcs;

import com.hmg.notification.base.send.rcs.RcsSendService;
import com.hmg.notification.base.send.rcs.model.ticket.RcsBulkTicketDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class RcsSendTicketListener {

  private final RcsSendService rcsSendService;

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RcsTicketTopic).RCS_SEND_REQUEST.topic + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RcsTicketTopic).RCS_SEND_REQUEST.topic}",
      groupId = /* language=SpEL */ "${notifier.listener.record.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record.enabled}",
      concurrency = /* language=SpEL */ "${notifier.parallelism.listener-concurrency.record}",
      containerFactory = "singleListenerFactory"
  )
  public void sendRcsMessage(final RcsBulkTicketDto bulkTicket) {
    log.info("Consumed send rcs ticket. {}", bulkTicket);

    rcsSendService.send(bulkTicket);
  }

}
