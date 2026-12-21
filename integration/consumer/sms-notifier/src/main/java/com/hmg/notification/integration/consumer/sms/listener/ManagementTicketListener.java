package com.hmg.notification.integration.consumer.sms.listener;

import com.hmg.notification.backends.notifier.DynamicForkJoinPoolManager;
import com.hmg.notification.backends.notifier.ListenerManagementService;
import com.hmg.notification.base.common.ticket.ticket.ListenerConcurrencyTicket;
import com.hmg.notification.base.common.ticket.ticket.ManagementTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.management.SmsListenerToggleTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.management.SmsParallelismTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.management.SmsPollingIntervalTicket;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ManagementTicketListener {

  private final ListenerManagementService listenerManagementService;
  private final DynamicForkJoinPoolManager dynamicForkJoinPoolManager;

  public ManagementTicketListener(ListenerManagementService listenerManagementService, DynamicForkJoinPoolManager dynamicForkJoinPoolManager) {
    this.listenerManagementService = listenerManagementService;
    this.dynamicForkJoinPoolManager = dynamicForkJoinPoolManager;
  }

  @KafkaListener(
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.ManagementTicketTopic).SMS_MANAGEMENT.getTopic()}",
      groupId = /* language=SpEL */ "#{'${notifier.listener.management.consumer-group-prefix}-' + T(java.net.InetAddress).getLocalHost().getHostName()}",
      autoStartup = /* language=SpEL */ "${notifier.listener.management.enabled}",
      properties = {
          "auto.offset.reset: latest"
      },
      errorHandler = "managementTicketErrorHandler",
      containerFactory = "batchListenerFactory"
  )
  public void listenManagementTicket(ManagementTicket managementTicket) {
    log.info("Consumed management ticket. ticket={}", managementTicket);
    if (managementTicket instanceof SmsListenerToggleTicket listenerToggleTicket) {
      listenerManagementService.toggleStatus(listenerToggleTicket.targetTopic(), listenerToggleTicket.action());
    } else if (managementTicket instanceof SmsPollingIntervalTicket pollingIntervalTicket) {
      listenerManagementService.modifyIdleBetweenPolls(pollingIntervalTicket.targetTopic(), pollingIntervalTicket.intervalMillis());
    } else if (managementTicket instanceof SmsParallelismTicket parallelismTicket) {
      dynamicForkJoinPoolManager.updateParallelism(parallelismTicket.poolSize());
    } else if (managementTicket instanceof ListenerConcurrencyTicket listenerConcurrencyTicket) {
      listenerManagementService.modifyConcurrency(listenerConcurrencyTicket.targetTopic(), listenerConcurrencyTicket.concurrency());
    } else {
      log.error("Unknown management ticket type: {}", managementTicket.getClass());
    }
  }
}
