package com.hmg.notification.integration.consumer.whatsapp;

import com.hmg.notification.base.send.whatsapp.WhatsAppSendService;
import com.hmg.notification.base.send.whatsapp.model.ticket.WhatsAppBulkTicketDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class WhatsAppSendTicketListener {

  private final WhatsAppSendService whatsAppSendService;

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.WhatsAppSendTicketTopic).WHATSAPP_SEND_REQUEST.topic + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.WhatsAppSendTicketTopic).WHATSAPP_SEND_REQUEST.topic}",
      groupId = /* language=SpEL */ "${notifier.listener.record.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record.enabled}",
      concurrency = /* language=SpEL */ "${notifier.parallelism.listener-concurrency.record}",
      containerFactory = "singleListenerFactory"
  )
  public void sendWhatsAppMessage(final WhatsAppBulkTicketDto bulkTicket) {
    log.info("Consumed send WhatsApp ticket. {}", bulkTicket);

    whatsAppSendService.send(bulkTicket);
  }

}
