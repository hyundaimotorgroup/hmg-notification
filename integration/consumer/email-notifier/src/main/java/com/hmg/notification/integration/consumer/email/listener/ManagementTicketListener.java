package com.hmg.notification.integration.consumer.email.listener;

import com.hmg.notification.backends.notifier.DynamicForkJoinPoolManager;
import com.hmg.notification.backends.notifier.ListenerManagementService;
import com.hmg.notification.base.common.ticket.ticket.ManagementTicket;
import com.hmg.notification.base.common.ticket.ticket.email.management.EmailListenerToggleTicket;
import com.hmg.notification.base.common.ticket.ticket.email.management.EmailParallelismTicket;
import com.hmg.notification.base.common.ticket.ticket.email.management.EmailPollingIntervalTicket;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ManagementTicketListener {

  private final ListenerManagementService listenerManagementService;
  private final DynamicForkJoinPoolManager dynamicForkJoinPoolManager;

  public ManagementTicketListener(
      ListenerManagementService listenerManagementService,
      DynamicForkJoinPoolManager dynamicForkJoinPoolManager) {
    this.listenerManagementService = listenerManagementService;
    this.dynamicForkJoinPoolManager = dynamicForkJoinPoolManager;
  }

  @KafkaListener(
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.ManagementTicketTopic).EMAIL_MANAGEMENT.getTopic()}",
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
    if (managementTicket instanceof EmailListenerToggleTicket listenerToggleTicket) {
      listenerManagementService.toggleStatus(listenerToggleTicket.targetTopic(), listenerToggleTicket.action());
    } else if (managementTicket instanceof EmailPollingIntervalTicket pollingIntervalTicket) {
      listenerManagementService.modifyIdleBetweenPolls(pollingIntervalTicket.targetTopic(), pollingIntervalTicket.intervalMillis());
    } else if (managementTicket instanceof EmailParallelismTicket parallelismTicket) {
      dynamicForkJoinPoolManager.updateParallelism(parallelismTicket.poolSize());
    } else {
      log.error("Unknown management ticket type: {}", managementTicket.getClass());
    }
  }
}
