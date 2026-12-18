package com.hmg.notification.integration.api.send.listener;

import com.hmg.notification.base.common.ticket.event.SendEvent;
import com.hmg.notification.base.common.ticket.event.SendEventTarget;
import com.hmg.notification.base.common.ticket.ticket.email.EmailRecipientGroupSendTicket;
import com.hmg.notification.base.common.ticket.ticket.push.PushRecipientGroupSendTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.SmsRecipientGroupSendTicket;
import com.hmg.notification.base.domain.send.email.EmailSendEvent;
import com.hmg.notification.base.domain.send.excel.ExcelReceiverBatch;
import com.hmg.notification.base.domain.send.excel.ExcelReceiverType;
import com.hmg.notification.base.domain.send.push.PushSendEvent;
import com.hmg.notification.base.domain.send.sms.SmsSendEvent;
import com.hmg.notification.integration.api.send.service.BulkSendApiService;
import com.hmg.notification.integration.api.send.service.RecipientApiService;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class BulkSendTicketListener {

  private final RecipientApiService recipientApiService;
  private final BulkSendApiService bulkSendApiService;
  private final Long collectorId;

  public BulkSendTicketListener(
      RecipientApiService recipientApiService,
      BulkSendApiService bulkSendApiService,
      @Qualifier("collectorId") Long collectorId) {
    this.recipientApiService = recipientApiService;
    this.bulkSendApiService = bulkSendApiService;
    this.collectorId = collectorId;
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecipientGroupSendTicketTopic).SMS_RECIPIENT_GROUP_SEND.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecipientGroupSendTicketTopic).SMS_RECIPIENT_GROUP_SEND.getTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.recipient-group.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.recipient-group.enabled}",
      concurrency = /* language=SpEL */ "${notifier.parallelism.listener-concurrency.record}"
  )
  public void listenSmsRecipientGroupSendTicket(SmsRecipientGroupSendTicket sendTicket, Acknowledgment ack) {
    log.debug("Processing SMS recipient group send ticket: {}", sendTicket);
    UUID groupId = sendTicket.groupId();
    UUID productId = sendTicket.productId();
    UUID applicationId = sendTicket.applicationId();
    UUID recordEntryId = sendTicket.recordEntryId();
    String billingKey = sendTicket.billingKey();

    var sendEvent = extractSendEvent(sendTicket);
    bulkSendApiService.initialSend(sendEvent)
        .flatMap(unused ->
            recipientApiService.getReceiverBatch(groupId, ExcelReceiverType.SMS.getKeyName(), productId, applicationId, recordEntryId)
                .flatMap(excelReceiverBatch -> extractSendEventTarget(excelReceiverBatch, productId, applicationId, recordEntryId, billingKey))
                .flatMap(sendEventTargets -> bulkSendApiService.continuousSend(sendEvent, sendEventTargets))
        )
        .flatMap(count ->
            recipientApiService.cleanUpRecipientGroup(groupId, ExcelReceiverType.SMS.getKeyName())
                .thenReturn(count))
        .subscribe(count -> {
              log.info("success record count={}", count);
              ack.acknowledge();
            },
            error -> {
              log.error("Error on processing SMS recipient group send ticket", error);
              ack.acknowledge();  // FIXME DLQ send
            });
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecipientGroupSendTicketTopic).EMAIL_RECIPIENT_GROUP_SEND.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecipientGroupSendTicketTopic).EMAIL_RECIPIENT_GROUP_SEND.getTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.recipient-group.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.recipient-group.enabled}",
      concurrency = /* language=SpEL */ "${notifier.parallelism.listener-concurrency.record}"
  )
  public void listenEmailRecipientGroupSendTicket(EmailRecipientGroupSendTicket sendTicket, Acknowledgment ack) {
    log.debug("Processing email recipient group send ticket: {}", sendTicket);
    UUID groupId = sendTicket.groupId();
    UUID productId = sendTicket.productId();
    UUID applicationId = sendTicket.applicationId();
    UUID recordEntryId = sendTicket.recordEntryId();

    var sendEvent = extractSendEvent(sendTicket);
    bulkSendApiService.initialSend(sendEvent)
        .flatMap(unused ->
            recipientApiService.getReceiverBatch(groupId, ExcelReceiverType.EMAIL.getKeyName(), productId, applicationId, recordEntryId)
                .flatMap(excelReceiverBatch -> extractSendEventTarget(excelReceiverBatch, productId, applicationId, recordEntryId, null))
                .flatMap(sendEventTargets -> bulkSendApiService.continuousSend(sendEvent, sendEventTargets))
        )
        .flatMap(count ->
              recipientApiService.cleanUpRecipientGroup(groupId, ExcelReceiverType.EMAIL.getKeyName())
                  .thenReturn(count)
            )
        .subscribe(count -> {
          log.info("success record count={}", count);
          ack.acknowledge();
        },
            error -> {
          log.error("Error on processing EMAIL recipient group send ticket", error);
          ack.acknowledge();
            });
  }
  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecipientGroupSendTicketTopic).PUSH_RECIPIENT_GROUP_SEND.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecipientGroupSendTicketTopic).PUSH_RECIPIENT_GROUP_SEND.getTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.recipient-group.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.recipient-group.enabled}",
      concurrency = /* language=SpEL */ "${notifier.parallelism.listener-concurrency.record}"
  )
  public void listenPushRecipientGroupSendTicket(PushRecipientGroupSendTicket sendTicket, Acknowledgment ack) {
    log.debug("Processing push recipient group send ticket: {}", sendTicket);
    UUID groupId = sendTicket.groupId();
    UUID productId = sendTicket.productId();
    UUID applicationId = sendTicket.applicationId();
    UUID recordEntryId = sendTicket.recordEntryId();

    var sendEvent = extractSendEvent(sendTicket);
    bulkSendApiService.initialSend(sendEvent)
        .flatMap(unused ->
            recipientApiService.getReceiverBatch(groupId, ExcelReceiverType.PUSH.getKeyName(), productId, applicationId, recordEntryId)
                .flatMap(excelReceiverBatch -> extractSendEventTarget(excelReceiverBatch, productId, applicationId, recordEntryId, null))
                .flatMap(sendEventTargets -> bulkSendApiService.continuousSend(sendEvent, sendEventTargets))
        )
        .flatMap( count ->
            recipientApiService.cleanUpRecipientGroup(groupId, ExcelReceiverType.PUSH.getKeyName())
                .thenReturn(count)
        )
        .subscribe(count -> {
              log.info("success record count={}", count);
              ack.acknowledge();
            },
            error ->  {
              log.error("Error on processing PUSH recipient group send ticket", error);
              ack.acknowledge();
            }
        );
  }

  private SendEvent extractSendEvent(PushRecipientGroupSendTicket sendTicket) {
    return PushSendEvent.builder()
        .productId(sendTicket.productId())
        .applicationId(sendTicket.applicationId())
        .recordEntryId(sendTicket.recordEntryId())
        .templateId(sendTicket.templateId())
        .publishedAt(sendTicket.publishedAt())
        .requestClosedAt(sendTicket.requestClosedAt())
        .submitClosedAt(sendTicket.submitClosedAt())
        .scheduledAt(sendTicket.scheduledAt())
        .dryRun(false)
        .build();
  }

  private SendEvent extractSendEvent(EmailRecipientGroupSendTicket sendTicket) {
    return EmailSendEvent.builder()
        .productId(sendTicket.productId())
        .applicationId(sendTicket.applicationId())
        .recordEntryId(sendTicket.recordEntryId())
        .templateId(sendTicket.templateId())
        .publishedAt(sendTicket.publishedAt())
        .requestClosedAt(sendTicket.requestClosedAt())
        .submitClosedAt(sendTicket.submitClosedAt())
        .scheduledAt(sendTicket.scheduledAt())
        .dryRun(false)
        .build();

  }

  private SendEvent extractSendEvent(SmsRecipientGroupSendTicket sendTicket) {
    return SmsSendEvent.builder()
        .productId(sendTicket.productId())
        .applicationId(sendTicket.applicationId())
        .recordEntryId(sendTicket.recordEntryId())
        .templateId(sendTicket.templateId())
        .publishedAt(sendTicket.publishedAt())
        .requestClosedAt(sendTicket.requestClosedAt())
        .submitClosedAt(sendTicket.submitClosedAt())
        .scheduledAt(sendTicket.scheduledAt())
        .resend(false)
        .dryRun(false)
        .build();
  }

  private Mono<List<SendEventTarget>> extractSendEventTarget(ExcelReceiverBatch excelReceiverBatch, UUID productId, UUID applicationId,
      UUID recordEntryId, String billingKey) {
    var lastSequence = bulkSendApiService.getLastSequenceAndIncrement(recordEntryId, excelReceiverBatch.totalCount());
    var requestedAt = ZonedDateTime.now();
    return excelReceiverBatch.receiverFlux()
        .index()
        .map(tuple -> {
          var index = tuple.getT1();
          var receiver = tuple.getT2();
          return receiver.toSendEventTarget(productId, applicationId, recordEntryId, billingKey, collectorId, lastSequence + index, requestedAt);
        })
        .collectList();
  }
}
