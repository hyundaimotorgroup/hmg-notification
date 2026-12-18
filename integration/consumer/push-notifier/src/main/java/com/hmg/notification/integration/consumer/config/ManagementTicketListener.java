package com.hmg.notification.integration.consumer.config;

import com.hmg.notification.backends.notifier.DynamicForkJoinPoolManager;
import com.hmg.notification.backends.notifier.ListenerManagementService;
import com.hmg.notification.base.common.ticket.ticket.ListenerToggleTicket;
import com.hmg.notification.base.common.ticket.ticket.ManagementTicket;
import com.hmg.notification.base.common.ticket.ticket.push.management.PushListenerToggleTicket;
import com.hmg.notification.base.common.ticket.ticket.push.management.PushParallelismTicket;
import com.hmg.notification.base.common.ticket.ticket.push.management.PushPollingIntervalTicket;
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
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.ManagementTicketTopic).PUSH_MANAGEMENT.topic}",
      groupId = /* language=SpEL */ "#{'${notifier.listener.management.consumer-group-prefix}-' + T(java.net.InetAddress).localHost.hostName}",
      autoStartup = "${notifier.listener.management.enabled}",
      properties = {
          "auto.offset.reset: latest"
      },
      errorHandler = "managementTicketErrorHandler",
      containerFactory = "batchListenerFactory"
  )
  public void listenManagementTicket(ManagementTicket managementTicket) {
    log.info("Consumed management ticket: {}", managementTicket);
    switch (managementTicket) {
      case PushListenerToggleTicket(String targetTopic, ListenerToggleTicket.Action action) ->
          listenerManagementService.toggleStatus(targetTopic, action);
      case PushPollingIntervalTicket(String targetTopic, Long intervalMillis) ->
          listenerManagementService.modifyIdleBetweenPolls(targetTopic, intervalMillis);
      case PushParallelismTicket(Integer poolSize) ->
          dynamicForkJoinPoolManager.updateParallelism(poolSize);
      case null, default -> log.error("Unknown management ticket: {}", managementTicket);
    }
  }
}
