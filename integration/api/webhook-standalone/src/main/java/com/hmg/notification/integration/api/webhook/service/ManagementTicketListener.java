package com.hmg.notification.integration.api.webhook.service;

import com.hmg.notification.backends.notifier.DynamicForkJoinPoolManager;
import com.hmg.notification.backends.notifier.ListenerManagementService;
import com.hmg.notification.base.common.ticket.ticket.ManagementTicket;
import com.hmg.notification.base.common.ticket.ticket.email.management.EmailListenerToggleTicket;
import com.hmg.notification.base.common.ticket.ticket.email.management.EmailParallelismTicket;
import com.hmg.notification.base.common.ticket.ticket.email.management.EmailPollingIntervalTicket;
import com.hmg.notification.base.common.ticket.ticket.kakaotalk.management.KakaotalkListenerToggleTicket;
import com.hmg.notification.base.common.ticket.ticket.kakaotalk.management.KakaotalkParallelismTicket;
import com.hmg.notification.base.common.ticket.ticket.kakaotalk.management.KakaotalkPollingIntervalTicket;
import com.hmg.notification.base.common.ticket.ticket.push.management.PushListenerToggleTicket;
import com.hmg.notification.base.common.ticket.ticket.push.management.PushParallelismTicket;
import com.hmg.notification.base.common.ticket.ticket.push.management.PushPollingIntervalTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.management.SmsListenerToggleTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.management.SmsParallelismTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.management.SmsPollingIntervalTicket;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
class ManagementTicketListener {

  private final ListenerManagementService listenerManagementService;
  private final DynamicForkJoinPoolManager dynamicForkJoinPoolManager;

  ManagementTicketListener(
      @NotNull final ListenerManagementService listenerManagementService,
      @NotNull final DynamicForkJoinPoolManager dynamicForkJoinPoolManager) {
    this.listenerManagementService = listenerManagementService;
    this.dynamicForkJoinPoolManager = dynamicForkJoinPoolManager;
  }

  @KafkaListener(
      topics = /* language=SpEL */ {
          "#{T(com.hmg.notification.base.common.ticket.topic.ManagementTicketTopic).EMAIL_MANAGEMENT.getTopic()}",
          "#{T(com.hmg.notification.base.common.ticket.topic.ManagementTicketTopic).PUSH_MANAGEMENT.getTopic()}",
          "#{T(com.hmg.notification.base.common.ticket.topic.ManagementTicketTopic).KAKAOTALK_MANAGEMENT.getTopic()}",
          "#{T(com.hmg.notification.base.common.ticket.topic.ManagementTicketTopic).SMS_MANAGEMENT.getTopic()}",
      },
      groupId = /* language=SpEL */ "#{'feedback-' + T(java.net.InetAddress).getLocalHost().getHostName()}",
      autoStartup = /* language=SpEL */ "true",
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
    } else if (managementTicket instanceof PushListenerToggleTicket listenerToggleTicket) {
      listenerManagementService.toggleStatus(listenerToggleTicket.targetTopic(), listenerToggleTicket.action());
    } else if (managementTicket instanceof PushPollingIntervalTicket pollingIntervalTicket) {
      listenerManagementService.modifyIdleBetweenPolls(pollingIntervalTicket.targetTopic(), pollingIntervalTicket.intervalMillis());
    } else if (managementTicket instanceof PushParallelismTicket parallelismTicket) {
      dynamicForkJoinPoolManager.updateParallelism(parallelismTicket.poolSize());
    } else if (managementTicket instanceof KakaotalkListenerToggleTicket listenerToggleTicket) {
      listenerManagementService.toggleStatus(listenerToggleTicket.targetTopic(), listenerToggleTicket.action());
    } else if (managementTicket instanceof KakaotalkPollingIntervalTicket pollingIntervalTicket) {
      listenerManagementService.modifyIdleBetweenPolls(pollingIntervalTicket.targetTopic(), pollingIntervalTicket.intervalMillis());
    } else if (managementTicket instanceof KakaotalkParallelismTicket parallelismTicket) {
      dynamicForkJoinPoolManager.updateParallelism(parallelismTicket.poolSize());
    } else if (managementTicket instanceof SmsListenerToggleTicket listenerToggleTicket) {
      listenerManagementService.toggleStatus(listenerToggleTicket.targetTopic(), listenerToggleTicket.action());
    } else if (managementTicket instanceof SmsPollingIntervalTicket pollingIntervalTicket) {
      listenerManagementService.modifyIdleBetweenPolls(pollingIntervalTicket.targetTopic(), pollingIntervalTicket.intervalMillis());
    } else if (managementTicket instanceof SmsParallelismTicket parallelismTicket) {
      dynamicForkJoinPoolManager.updateParallelism(parallelismTicket.poolSize());
    } else {
      log.error("Unknown management ticket type: {}", managementTicket.getClass());
    }
  }

}
