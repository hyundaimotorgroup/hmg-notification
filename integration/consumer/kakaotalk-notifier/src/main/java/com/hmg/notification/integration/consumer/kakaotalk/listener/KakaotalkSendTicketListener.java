package com.hmg.notification.integration.consumer.kakaotalk.listener;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkRecordStatusType;
import com.hmg.notification.base.common.ticket.ticket.kakaotalk.KakaotalkRecordEntryTicket;
import com.hmg.notification.base.common.ticket.ticket.kakaotalk.KakaotalkRecordTicket;
import com.hmg.notification.base.common.ticket.ticket.kakaotalk.dlq.KakaotalkRecordEntryStep1DLQTicket;
import com.hmg.notification.base.common.ticket.ticket.kakaotalk.dlq.KakaotalkRecordStep1DLQTicket;
import com.hmg.notification.base.common.ticket.ticket.kakaotalk.dlq.KakaotalkRecordStep2DLQTicket;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.CreateKakaotalkRecordEntryDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecordPreEncryptedEntity;
import com.hmg.notification.integration.consumer.kakaotalk.model.SendTicketReferencePair;
import com.hmg.notification.integration.consumer.kakaotalk.service.DeadLetterQueueService;
import com.hmg.notification.integration.consumer.kakaotalk.service.KakaotalkNotifierService;
import java.time.ZonedDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class KakaotalkSendTicketListener {

  private final KakaotalkNotifierService kakaotalkNotifierService;
  private final DeadLetterQueueService deadLetterQueueService;

  public KakaotalkSendTicketListener(
      KakaotalkNotifierService kakaotalkNotifierService,
      DeadLetterQueueService deadLetterQueueService) {
    this.kakaotalkNotifierService = kakaotalkNotifierService;
    this.deadLetterQueueService = deadLetterQueueService;
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).KAKAOTALK_RECORD_ENTRY.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).KAKAOTALK_RECORD_ENTRY.getTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-entry.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-entry.enabled}",
      containerFactory = "batchListenerFactory"
  )
  public void listenRecordEntry(List<KakaotalkRecordEntryTicket> recordEntryTickets) {
    log.debug("Consumed record entry tickets. count={}", recordEntryTickets.size());

    // Step1
    var insertedRecordEntries = kakaotalkNotifierService.createRecordEntries(
        recordEntryTickets.stream()
            .map(ticket -> CreateKakaotalkRecordEntryDto.builder()
                .entryId(ticket.recordEntryId())
                .applicationId(ticket.applicationId())
                .productId(ticket.productId())
                .sendType(SendType.BULK)
                .publishedAt(ticket.publishedAt())
                .requestClosedAt(ticket.requestClosedAt())
                .submitClosedAt(ticket.submitClosedAt())
                .build())
            .toList()
    );
    if (insertedRecordEntries == null) {
      // Step1 DLQ
      log.warn("Cannot insert record entries. Enqueue into dead letter topic.");
      recordEntryTickets.stream()
          .map(KakaotalkRecordEntryTicket::toStep1DLQTicket)
          .forEach(deadLetterQueueService::enqueue);
    } else {
      log.debug("Created record entries. count={}", insertedRecordEntries.size());
    }
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).KAKAOTALK_RECORD_ENTRY.getStep1DLQTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).KAKAOTALK_RECORD_ENTRY.getStep1DLQTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-entry-dlq-step1.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-entry-dlq-step1.enabled}",
      containerFactory = "batchListenerFactory"
  )
  public void listenRecordEntryDLQ(List<KakaotalkRecordEntryStep1DLQTicket> recordEntryDLQTickets) {
    var insertedRecordEntries = kakaotalkNotifierService.createRecordEntries(
        recordEntryDLQTickets.stream()
            .map(ticket -> CreateKakaotalkRecordEntryDto.builder()
                .productId(ticket.productId())
                .applicationId(ticket.applicationId())
                .entryId(ticket.recordEntryId())
                .sendType(SendType.BULK)
                .publishedAt(ticket.publishedAt())
                .requestClosedAt(ticket.requestClosedAt())
                .submitClosedAt(ticket.submitClosedAt())
                .build())
            .toList()
    );
    if (insertedRecordEntries == null) {
      // Step1 DLQ again
      log.warn("[DLQ-Step1] Cannot insert record entries. Enqueue into dead letter topic.");
      recordEntryDLQTickets.stream()
          .map(KakaotalkRecordEntryStep1DLQTicket::withIncreasedRetryCount)
          .forEach(deadLetterQueueService::enqueue);
    } else {
      log.debug("[DLQ-Step1] Created record entries. count={}", insertedRecordEntries.size());
    }
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).KAKAOTALK_RECORD.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).KAKAOTALK_RECORD.getTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record.enabled}",
      containerFactory = "batchListenerFactory",
      concurrency = "3"
  )
  public void listenRecord(List<KakaotalkRecordTicket> recordTickets) {
    log.debug("Consumed record tickets. count={}", recordTickets.size());

    // Step1
    var initialRecordPairs =
        recordTickets.stream()
            .map(recordTicket ->
                SendTicketReferencePair.of(recordTicket,
                    kakaotalkNotifierService.buildCreateRecord(
                        recordTicket.productId(),
                        recordTicket.applicationId(),
                        recordTicket.recordEntryId(),
                        recordTicket.collectorId(),
                        recordTicket.recordSequence(),
                        recordTicket.receiverNumber(),
                        recordTicket.billingKey(),
                        recordTicket.parameters(),
                        recordTicket.requestedAt())))
            .toList();
    var requestedRecordPairs = kakaotalkNotifierService.send(initialRecordPairs);

    // Step1 DLQ
    requestedRecordPairs.stream()
        .filter(pair -> pair.record().status() == KakaotalkRecordStatusType.REQUEST_SUBMITTING)
        .map(SendTicketReferencePair::ticket)
        .map(KakaotalkRecordTicket::toStep1DLQTicket)
        .forEach(deadLetterQueueService::enqueue);

    // Step2
    var insertedRecords = kakaotalkNotifierService.createRecords(
        requestedRecordPairs.stream()
            .filter(pair -> pair.record().status() != KakaotalkRecordStatusType.REQUEST_SUBMITTING)
            .map(SendTicketReferencePair::record)
            .toList()
    );
    if (insertedRecords == null) {
      var encryptedRecordPairs = kakaotalkNotifierService.encryptRecords(
          requestedRecordPairs.stream()
              .filter(pair -> pair.record().status() != KakaotalkRecordStatusType.REQUEST_SUBMITTING)
              .toList()
      );
      kakaotalkNotifierService.putRecordSnapshotMetadata(encryptedRecordPairs);
      // Step2 DLQ
      encryptedRecordPairs.stream()
          .map(pair -> pair.ticket().toStep2DLQTicket(pair.record()))
          .forEach(deadLetterQueueService::enqueue);
    } else {
      kakaotalkNotifierService.deleteMetadata(
          requestedRecordPairs.stream()
              .filter(pair -> pair.record().status() != KakaotalkRecordStatusType.REQUEST_SUBMITTING)
              .map(SendTicketReferencePair::ticket)
              .toList()
      );
    }
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).KAKAOTALK_RECORD.getStep1DLQTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).KAKAOTALK_RECORD.getStep1DLQTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-dlq-step1.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-dlq-step1.enabled}",
      containerFactory = "batchListenerFactory"
  )
  public void listenRecordStep1DLQ(List<KakaotalkRecordStep1DLQTicket> recordDLQTickets) {
    log.debug("Consumed record step1 DLQ tickets. count={}", recordDLQTickets.size());

    // Step1
    var initialRecordPairs =
        recordDLQTickets.stream()
            .map(recordDLQTicket ->
                SendTicketReferencePair.of(recordDLQTicket,
                    kakaotalkNotifierService.buildCreateRecord(
                        recordDLQTicket.productId(),
                        recordDLQTicket.applicationId(),
                        recordDLQTicket.recordEntryId(),
                        recordDLQTicket.collectorId(),
                        recordDLQTicket.recordSequence(),
                        recordDLQTicket.receiverNumber(),
                        recordDLQTicket.billingKey(),
                        recordDLQTicket.parameters(),
                        recordDLQTicket.requestedAt())))
            .toList();
    var requestedRecordPairs = kakaotalkNotifierService.send(initialRecordPairs);

    // Step1 DLQ again
    requestedRecordPairs.stream()
        .filter(pair -> pair.record().status() == KakaotalkRecordStatusType.REQUEST_SUBMITTING)
        .map(SendTicketReferencePair::ticket)
        .map(KakaotalkRecordStep1DLQTicket::withIncreasedRetryCount)
        .forEach(deadLetterQueueService::enqueue);

    // Step2
    var insertedRecords = kakaotalkNotifierService.createRecords(
        requestedRecordPairs.stream()
            .filter(pair -> pair.record().status() != KakaotalkRecordStatusType.REQUEST_SUBMITTING)
            .map(SendTicketReferencePair::record)
            .toList()
    );
    if (insertedRecords == null) {
      var encryptedRecordPairs = kakaotalkNotifierService.encryptRecords(
          requestedRecordPairs.stream()
              .filter(pair -> pair.record().status() != KakaotalkRecordStatusType.REQUEST_SUBMITTING)
              .toList()
      );
      kakaotalkNotifierService.putRecordSnapshotMetadata(encryptedRecordPairs);
      // Step2 DLQ
      encryptedRecordPairs.stream()
          .map(pair -> pair.ticket().toStep2DLQTicket(pair.record()))
          .forEach(deadLetterQueueService::enqueue);
    } else {
      kakaotalkNotifierService.deleteMetadata(
          requestedRecordPairs.stream()
              .filter(pair -> pair.record().status() != KakaotalkRecordStatusType.REQUEST_SUBMITTING)
              .map(SendTicketReferencePair::ticket)
              .toList()
      );
    }
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).KAKAOTALK_RECORD.getStep2DLQTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).KAKAOTALK_RECORD.getStep2DLQTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-dlq-step2.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-dlq-step2.enabled}",
      containerFactory = "batchListenerFactory"
  )
  public void listenRecordStep2DLQ(List<KakaotalkRecordStep2DLQTicket<KakaotalkRecordPreEncryptedEntity>> recordDLQTickets) {
    var insertedRecords = kakaotalkNotifierService.createPreEncryptedRecords(
        recordDLQTickets.stream()
            .map(KakaotalkRecordStep2DLQTicket::entitySnapshot)
            .toList()
    );
    if (insertedRecords == null) {
      // Step2 DLQ again
      recordDLQTickets.stream()
          .map(KakaotalkRecordStep2DLQTicket::withIncreasedRetryCount)
          .forEach(deadLetterQueueService::enqueue);
    }
  }
}
