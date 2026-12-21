package com.hmg.notification.integration.consumer.push.listener;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import com.hmg.notification.base.common.dto.push.enumerate.PushScheduledStatusType;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordResult;
import com.hmg.notification.base.common.error.BulkSendException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.ticket.metadata.push.PushRecordMetadata;
import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;
import com.hmg.notification.base.common.ticket.ticket.push.PushRecordEntryResendTicket;
import com.hmg.notification.base.common.ticket.ticket.push.PushRecordEntryScheduleTicket;
import com.hmg.notification.base.common.ticket.ticket.push.PushRecordEntryTicket;
import com.hmg.notification.base.common.ticket.ticket.push.PushRecordResendTicket;
import com.hmg.notification.base.common.ticket.ticket.push.PushRecordTicket;
import com.hmg.notification.base.common.ticket.ticket.push.PushScheduleTicket;
import com.hmg.notification.base.common.ticket.ticket.push.dlq.PushRecordEntryStep1DLQTicket;
import com.hmg.notification.base.common.ticket.ticket.push.dlq.PushRecordStep1DLQTicket;
import com.hmg.notification.base.common.ticket.ticket.push.dlq.PushRecordStep2DLQTicket;
import com.hmg.notification.base.domain.push.record.PushRecordPreEncryptedEntity;
import com.hmg.notification.base.domain.push.record.model.dto.CreatePushRecordDto;
import com.hmg.notification.base.domain.push.record.model.dto.CreatePushRecordEntryDto;
import com.hmg.notification.base.domain.push.record.model.dto.GetPushRecordEntryDto;
import com.hmg.notification.base.domain.push.record.model.dto.GetPushRecordsDto;
import com.hmg.notification.base.domain.push.record.model.dto.UpdateRecordStatusDto;
import com.hmg.notification.base.domain.push.schedule.model.dto.CreatePushMessageScheduleDto;
import com.hmg.notification.integration.consumer.config.DeadLetterQueueService;
import com.hmg.notification.integration.consumer.push.model.SendTicketReferencePair;
import com.hmg.notification.integration.consumer.push.model.enumerate.RecordEntryFetchStatus;
import com.hmg.notification.integration.consumer.push.service.BulkResendService;
import com.hmg.notification.integration.consumer.push.service.PushNotifierService;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.KafkaListeners;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

@Slf4j
@Component
public class PushSendTicketListener {

  private final PushNotifierService pushNotifierService;
  private final DeadLetterQueueService deadLetterQueueService;
  private final BulkResendService bulkResendService;

  public PushSendTicketListener(PushNotifierService pushNotifierService,
      DeadLetterQueueService deadLetterQueueService, BulkResendService bulkResendService) {
    this.pushNotifierService = pushNotifierService;
    this.deadLetterQueueService = deadLetterQueueService;
    this.bulkResendService = bulkResendService;
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).PUSH_RECORD_ENTRY.topic + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).PUSH_RECORD_ENTRY.topic}",
      groupId = /* language=SpEL */ "${notifier.listener.record-entry.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-entry.enabled}",
      containerFactory = "batchListenerFactory"
  )
  public void listenerRecordEntry(List<PushRecordEntryTicket> recordEntryTickets) {
    log.debug("Consumed record entry tickets. count={}", recordEntryTickets.size());

    // Step1
    var insertedRecordEntries = pushNotifierService.createRecordEntries(recordEntryTickets);

    if (insertedRecordEntries == null) {
      // Step1 DLQ
      log.warn("Cannot insert record entries. Enqueue into dead letter topic.");
      recordEntryTickets.stream()
          .map(PushRecordEntryTicket::toStep1DLQTicket)
          .forEach(deadLetterQueueService::enqueue);
    } else {
      log.debug("Created record entries. count={}", insertedRecordEntries.size());
    }
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).PUSH_RECORD_ENTRY.step1DLQTopic + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).PUSH_RECORD_ENTRY.step1DLQTopic}",
      groupId = /* language=SpEL */ "${notifier.listener.record-entry-dlq-step1.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-entry-dlq-step1.enabled}",
      containerFactory = "batchListenerFactory"
  )
  public void listenRecordEntryDLQ(List<PushRecordEntryStep1DLQTicket> recordEntryDLQTickets) {
    // Step1
    var insertedRecordEntries = pushNotifierService.createRecordEntries(recordEntryDLQTickets);

    if (insertedRecordEntries == null) {
      // Step1 DLQ
      log.warn("[DLQ-Step1] Cannot insert record entries. Enqueue into dead letter topic.");
      recordEntryDLQTickets.stream()
          .map(PushRecordEntryStep1DLQTicket::withIncreasedRetryCount)
          .forEach(deadLetterQueueService::enqueue);
    } else {
      log.debug("[DLQ-Step1] Created record entries. count={}", insertedRecordEntries.size());
    }
  }


  @KafkaListener(
      id= /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).PUSH_RECORD.topic + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).PUSH_RECORD.topic}",
      groupId= /* language=SpEL */ "${notifier.listener.record.consumer-group}",
      autoStartup= /* language=SpEL */ "${notifier.listener.record.enabled}",
      containerFactory = "batchListenerFactory",
      concurrency = "3"
  )
  public void listenRecord(List<PushRecordTicket> recordTickets) {
    log.info("Consumed record tickets. count={}", recordTickets.size());

    // Step1
    var initialRecordParis =
        recordTickets.stream()
            .flatMap(recordTicket ->
                pushNotifierService.buildCreateRecord(
                    recordTicket.productId(),
                    recordTicket.applicationId(),
                    recordTicket.recordEntryId(),
                    recordTicket.collectorId(),
                    recordTicket.recordSequence(),
                    recordTicket.deviceId(),
                    recordTicket.alias(),
                    recordTicket.parameters(),
                    recordTicket.requestedAt()
                    ).stream()
                        .map(record -> SendTicketReferencePair.of(recordTicket, record)))
            .toList();
    var requestedRecordPairs = pushNotifierService.send(initialRecordParis);

    // Step1 DLQ
    requestedRecordPairs.stream()
        .filter(pair -> pair.record().status() == PushRecordStatusType.REQUEST_SUBMITTING)
        .map(SendTicketReferencePair::ticket)
        .map(PushRecordTicket::toStep1DLQTicket)
        .forEach(deadLetterQueueService::enqueue);

    // Step2
    var insertedRecords = pushNotifierService.createRecords(
        requestedRecordPairs.stream()
            .filter(pair -> pair.record().status() != PushRecordStatusType.REQUEST_SUBMITTING)
            .map(SendTicketReferencePair::record)
            .toList()
    );

    if (insertedRecords == null) {
      var encryptedRecordPair = pushNotifierService.encryptRecords(
          requestedRecordPairs.stream()
              .filter(pair -> pair.record().status() != PushRecordStatusType.REQUEST_SUBMITTING)
              .toList()
      );
      pushNotifierService.putRecordSnapshotMetadata(encryptedRecordPair);
      //Step2 DLQ
      encryptedRecordPair.stream()
          .map(pair -> pair.ticket().toStep2DLQTicket(pair.record()))
          .forEach(deadLetterQueueService::enqueue);
    } else {
      pushNotifierService.deleteMetadata(
          requestedRecordPairs.stream()
              .filter(pair -> pair.record().status() != PushRecordStatusType.REQUEST_SUBMITTING)
              .map(SendTicketReferencePair::ticket)
              .toList()
      );
    }
  }

  @KafkaListener(
      id= /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).PUSH_RECORD.step1DLQTopic + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).PUSH_RECORD.step1DLQTopic}",
      groupId= /* language=SpEL */ "${notifier.listener.record-dlq-step1.consumer-group}",
      autoStartup= /* language=SpEL */ "${notifier.listener.record-dlq-step1.enabled}",
      containerFactory = "batchListenerFactory",
      concurrency = "3"
  )
  public void listenRecordStep1DLQ(List<PushRecordStep1DLQTicket> recordDLQTickets) {
    log.debug("Consumed record step1 DLQ tickets. count={}", recordDLQTickets.size());
    // Step1
    var initialRecordParis =
        recordDLQTickets.stream()
            .flatMap(recordTicket ->
                pushNotifierService.buildCreateRecord(
                    recordTicket.productId(),
                    recordTicket.applicationId(),
                    recordTicket.recordEntryId(),
                    recordTicket.collectorId(),
                    recordTicket.recordSequence(),
                    recordTicket.deviceId(),
                    recordTicket.alias(),
                    recordTicket.parameters(),
                    recordTicket.requestedAt()
                    ).stream()
                    .map(record -> SendTicketReferencePair.of(recordTicket, record)))
            .toList();
    var requestedRecordPairs = pushNotifierService.send(initialRecordParis);

    // Step1 DLQ
    requestedRecordPairs.stream()
        .filter(pair -> pair.record().status() == PushRecordStatusType.REQUEST_SUBMITTING)
        .map(SendTicketReferencePair::ticket)
        .map(PushRecordStep1DLQTicket::withIncreasedRetryTicket)
        .forEach(deadLetterQueueService::enqueue);

    // Step2
    var insertedRecords = pushNotifierService.createRecords(
        requestedRecordPairs.stream()
            .filter(pair -> pair.record().status() != PushRecordStatusType.REQUEST_SUBMITTING)
            .map(SendTicketReferencePair::record)
            .toList()
    );

    if (insertedRecords == null) {
      var encryptedRecordPair = pushNotifierService.encryptRecords(
          requestedRecordPairs.stream()
              .filter(pair -> pair.record().status() != PushRecordStatusType.REQUEST_SUBMITTING)
              .toList()
      );
      pushNotifierService.putRecordSnapshotMetadata(encryptedRecordPair);
      //Step2 DLQ
      encryptedRecordPair.stream()
          .map(pair -> pair.ticket().toStep2DLQTicket(pair.record()))
          .forEach(deadLetterQueueService::enqueue);
    } else {
      pushNotifierService.deleteMetadata(
          requestedRecordPairs.stream()
              .filter(pair -> pair.record().status() != PushRecordStatusType.REQUEST_SUBMITTING)
              .map(SendTicketReferencePair::ticket)
              .toList()
      );
    }
  }

  @KafkaListener(
      id= /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).PUSH_RECORD.step2DLQTopic + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).PUSH_RECORD.step2DLQTopic}",
      groupId= /* language=SpEL */ "${notifier.listener.record-dlq-step2.consumer-group}",
      autoStartup= /* language=SpEL */ "${notifier.listener.record-dlq-step2.enabled}",
      containerFactory = "batchListenerFactory",
      concurrency = "3"
  )
  public void listenRecordStep2DLQ(List<PushRecordStep2DLQTicket<PushRecordPreEncryptedEntity>> recordDLQTickets) {
    var insertedRecords = pushNotifierService.createPreEncryptedRecords(
        recordDLQTickets.stream()
            .map(PushRecordStep2DLQTicket::entitySnapshot)
            .toList()
    );
    if (insertedRecords == null) {
      // Step2 DLQ again
      recordDLQTickets.stream()
          .map(PushRecordStep2DLQTicket::withIncreasedRetryTicket)
          .forEach(deadLetterQueueService::enqueue);
    }
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).PUSH_RECORD_ENTRY_SCHEDULE.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).PUSH_RECORD_ENTRY_SCHEDULE.getTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-entry-schedule.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-entry-schedule.enabled}",
      containerFactory = "batchListenerFactory"
  )
  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).PUSH_RECORD_ENTRY_SCHEDULE.getStep1DLQTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).PUSH_RECORD_ENTRY_SCHEDULE.getStep1DLQTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-entry-schedule-dlq-step1.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-entry-schedule-dlq-step1.enabled}",
      containerFactory = "batchListenerFactory"
  )
  public void listenRecordEntrySchedule(List<PushRecordEntryScheduleTicket> recordEntryScheduleTickets) {
    log.debug("Consumed record entry schedule tickets. count={}", recordEntryScheduleTickets.size());

    var ticketUnderRetryLimit = recordEntryScheduleTickets.stream()
        .filter(ticket -> !isRetryCountExceeded(ticket.retryCount()))
        .toList();

    // Step 1
    var createPushMessageSchedules = ticketUnderRetryLimit.stream()
        .map(ticket -> CreatePushMessageScheduleDto.builder()
            .entryId(ticket.recordEntryId())
            .productId(ticket.productId())
            .applicationId(ticket.applicationId())
            .templateId(UUID.fromString(ticket.templateId()))
            .scheduledAt(ticket.scheduledAt())
            .status(PushScheduledStatusType.SCHEDULE_WAITING)
            .build())
        .toList();
    var insertedRecordEntries = pushNotifierService.createPushMessageSchedules(createPushMessageSchedules);

    if (insertedRecordEntries == null) {
      // Step1 DLQ
      log.warn("Can't insert  message schedules. Enqueue into dead letter topic. tickets={}", recordEntryScheduleTickets);

      ticketUnderRetryLimit
          .forEach(ticket ->
              deadLetterQueueService.enqueue(ticket.withIncreasedRetryCount(), DlqStepType.STEP1));
    } else {
      log.debug("Created message schedules. count={}", insertedRecordEntries.size());
    }
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).PUSH_SCHEDULE.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).PUSH_SCHEDULE.getTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-schedule.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-schedule.enabled}",
      containerFactory = "batchListenerFactory"
  )
  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).PUSH_SCHEDULE.getStep1DLQTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).PUSH_SCHEDULE.getStep1DLQTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-schedule-dlq-step1.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-schedule-dlq-step1.enabled}",
      containerFactory = "batchListenerFactory"
  )
  public void listenRecordSchedule(final List<PushScheduleTicket> pushScheduleTickets) {
    log.debug("Consumed schedule tickets. count={}", pushScheduleTickets);

    var results = pushNotifierService.sendScheduleTickets(pushScheduleTickets);

    for (var pair : results) {
      PushScheduleTicket scheduleTicket = pair.getLeft();
      UpdateRecordStatusDto statusDto = pair.getRight();

      if (statusDto == null) {
        continue;
      }

      if (isHandlingByDeadLetter(statusDto.status())) {
        deadLetterQueueService.enqueue(scheduleTicket.withIncreasedRetryCount(), DlqStepType.STEP1);
      }

      pushNotifierService.updateRecordStatus(statusDto); //TODO : if updateRecordStatus will be failed, it might be not retry the status updated and ticket will be missing)
    }

    var recordMetadataList = results.stream()
            .filter(pair -> pair.getRight() != null && isDeletableStatus(pair.getRight().status()))
            .map(Pair::getLeft)
            .map(ticket ->
                new PushRecordMetadata(
                    ticket.productId(),
                    ticket.applicationId(),
                    ticket.entryId(),
                    ticket.collectorId(),
                    ticket.recordSequence(),
                    null,
                    null,
                    null,
                    null
                    ))
            .toList();
    pushNotifierService.deleteMetadataList(recordMetadataList);
  }

  @KafkaListeners({
      @KafkaListener(
          id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).PUSH_RECORD_ENTRY_RESEND.getTopic() + '-listener'}",
          topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).PUSH_RECORD_ENTRY_RESEND.getTopic()}",
          groupId = /* language=SpEL */ "${notifier.listener.record-entry-resend.consumer-group}",
          autoStartup = /* language=SpEL */ "${notifier.listener.record-entry-resend.enabled}",
          containerFactory = "singleListenerFactory"
      ),
      @KafkaListener(
          id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).PUSH_RECORD_ENTRY_RESEND.getStep1DLQTopic() + '-listener'}",
          topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).PUSH_RECORD_ENTRY_RESEND.getStep1DLQTopic()}",
          groupId = /* language=SpEL */ "${notifier.listener.record-entry-resend-dlq-step1.consumer-group}",
          autoStartup = /* language=SpEL */ "${notifier.listener.record-entry-resend-dlq-step1.enabled}",
          containerFactory = "singleDlqListenerFactory"
      )
  })
  public void listenRecordEntryResend(final PushRecordEntryResendTicket ticket) {
    // create a new record entry for resend. get records data and send to message PUSH_RECORD_RESEND ticket
    log.debug("Consumed record entry resend ticket");
    if (isRetryCountExceeded(ticket.retryCount())) {
      throw BulkSendException.of("Retry count exceeded", ErrorType.BULK_SEND_RETRY_EXCEEDED_ERROR);
    }

    // Step1
    final var entry = pushNotifierService.getRecordEntry(
        GetPushRecordEntryDto.builder()
            .productId(ticket.productId())
            .applicationId(ticket.applicationId())
            .entryId(ticket.originalRecordEntryId())
            .sendType(SendType.BULK)
            .build());
    final var createdRecordEntry = CreatePushRecordEntryDto.resendOf(
        ticket,
        SendType.BULK,
        entry.templateId(),
        entry.templateName(),
        entry.recordEntryFetchStatus().name()
    );

    final var newRecordEntry = pushNotifierService.createRecordEntry(createdRecordEntry);
    if (newRecordEntry == null) {
      log.warn("Cannot insert record entry for resend. Enqueue into dead letter topic.");
      deadLetterQueueService.enqueue(ticket.withIncreasedRetryCount(), DlqStepType.STEP1);
      return;
    }
    if (entry.recordEntryFetchStatus() != RecordEntryFetchStatus.SUCCESS) {
      return;
    }

    var getPushRecords = GetPushRecordsDto.init(entry.applicationId(), entry.entryId(), entry.publishedAt(), entry.submitClosedAt().plusDays(7L));
    var hasNext = true;
    int lastRecordId = 0;
    final var includeUndeliveredRecipients = ticket.includeUndeliveredRecipients();
    final var dryRun = ticket.dryRun();

    while (hasNext) {
      final var originalRecords = pushNotifierService.getRecords(getPushRecords);
      final var recordTickets = originalRecords.stream()
          .filter(record -> checkIfResendingTarget(includeUndeliveredRecipients, record))
          .map(record -> PushRecordResendTicket.of(record, newRecordEntry.entryId(), dryRun, ticket.submitClosedAt()))
          .toList();

      for (var recordTicket : recordTickets) {
        try {
          bulkResendService.enqueue(recordTicket, DlqStepType.INITIAL);
        } catch (Exception e) {
          log.warn("Cannot insert record for resend. Enqueue into deal letter topic.");
          deadLetterQueueService.enqueue(recordTicket.withIncreasedRetryCount(), DlqStepType.STEP1);
        }
      }

      List<? extends PushRecordResult> content = originalRecords.getContent();
      if (!CollectionUtils.isEmpty(content)) {
        lastRecordId = content.getLast().recordId();
      }
      hasNext = originalRecords.hasNext();
      getPushRecords = getPushRecords.next(lastRecordId);
    }
  }


  @KafkaListeners({
      @KafkaListener(
          id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).PUSH_RECORD_RESEND.getTopic() + '-listener'}",
          topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).PUSH_RECORD_RESEND.getTopic()}",
          groupId = /* language=SpEL */ "${notifier.listener.record-resend.consumer-group}",
          autoStartup = /* language=SpEL */ "${notifier.listener.record-resend.enabled}",
          containerFactory = "singleListenerFactory"
      ),
      @KafkaListener(
          id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).PUSH_RECORD_RESEND.getStep1DLQTopic() + '-listener'}",
          topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).PUSH_RECORD_RESEND.getStep1DLQTopic()}",
          groupId = /* language=SpEL */ "${notifier.listener.record-resend-dlq-step1.consumer-group}",
          autoStartup = /* language=SpEL */ "${notifier.listener.record-resend-dlq-step1.enabled}",
          containerFactory = "singleDlqListenerFactory"
      ),
  })
  public void listenRecordResendStep1(final PushRecordResendTicket ticket) {
    // Resend step 1 : create a records data
    log.debug("Consumed record resend ticket.");
    if (isRetryCountExceeded(ticket.retryCount())) {
      pushNotifierService.updateRecordStatus(
          ticket.withStatus(PushRecordStatusType.REQUEST_FAILED)
              .withFailedReason(ErrorType.BULK_SEND_RETRY_EXCEEDED_ERROR.getMessage())
              .withAbleToResend(true)
      );
      return;
    }

    final var createRecord = CreatePushRecordDto.of(ticket);
    final var newRecord = pushNotifierService.createRecord(createRecord);
    if (newRecord == null)  {
      log.warn("Cannot insert records for resend. Enqueue into dead letter topic step 1.");
      deadLetterQueueService.enqueue(ticket.withIncreasedRetryCount(), DlqStepType.STEP1);
      return;
    }

    listenRecordResendStep2(ticket.withRecordId(newRecord.recordId()));
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).PUSH_RECORD_RESEND.getStep2DLQTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).PUSH_RECORD_RESEND.getStep2DLQTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-resend-dlq-step2.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-resend-dlq-step2.enabled}",
      containerFactory = "singleDlqListenerFactory"
  )
  public void listenRecordResendStep2(final PushRecordResendTicket ticket) {
    // Resend step 2 : send push notification
    log.debug("Consumed record resend step 2 dlq ticket");
    if (isRetryCountExceeded(ticket.retryCount())) {
      pushNotifierService.updateRecordStatus(
          ticket.withStatus(PushRecordStatusType.REQUEST_FAILED)
              .withFailedReason(ErrorType.BULK_SEND_RETRY_EXCEEDED_ERROR.getMessage())
              .withAbleToResend(true)
      );
      return;
    }

    if (ZonedDateTime.now().isAfter(ticket.submitClosedAt())) {
      pushNotifierService.updateRecordStatus(
          ticket
              .withStatus(PushRecordStatusType.REQUEST_CANCELED)
              .withAbleToResend(true)
              .withFailedReason(ErrorType.BULK_SUBMIT_CLOSED_ERROR.getMessage())
      );
      return;
    }

    final var sendResult = pushNotifierService.resend(ticket);
    if (sendResult == null) {
      log.warn("Cannot send for resend. Enqueue into dead letter topic step 2.");
      deadLetterQueueService.enqueue(ticket.withIncreasedRetryCount(), DlqStepType.STEP2);
      return;
    }

    listenRecordResendStep3(ticket
        .withStatus(sendResult.status())
        .withAbleToResend(sendResult.ableToResend())
        .withAwsMessageId(sendResult.awsMessageId())
    );
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).PUSH_RECORD_RESEND.getStep3DLQTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).PUSH_RECORD_RESEND.getStep3DLQTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-resend-dlq-step3.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-resend-dlq-step3.enabled}",
      containerFactory = "singleDlqListenerFactory"
  )
  public void listenRecordResendStep3(final PushRecordResendTicket ticket) {
    // Resend step 3 : update send push record status
    log.debug("Consumed record resend step 3 dlq ticket.");
    if (isRetryCountExceeded(ticket.retryCount())) {
      pushNotifierService.updateRecordStatus(
          ticket.withStatus(PushRecordStatusType.REQUEST_CANCELED)
              .withFailedReason(ErrorType.BULK_SEND_RETRY_EXCEEDED_ERROR.getMessage())
              .withAbleToResend(true)
      );
      return;
    }

    final var updateRecord = pushNotifierService.updateRecordStatus(ticket);
    if (updateRecord == null) {
      log.warn("Cannot update record for resend. Enqueue into dead letter topic step 3.");
      deadLetterQueueService.enqueue(ticket.withIncreasedRetryCount(), DlqStepType.STEP3);
      return;
    }

    if (updateRecord.status() != PushRecordStatusType.REQUEST_SUBMITTED) {
      log.warn("Still submitting for resend. Enqueue into dea letter topic step 2.");
      deadLetterQueueService.enqueue(ticket.withIncreasedRetryCount(), DlqStepType.STEP2);
    }
  }

  private boolean isRetryCountExceeded(Long retryCount) {
    return retryCount != null && retryCount > 4;
  }

  private boolean isHandlingByDeadLetter(PushRecordStatusType status) {
    return status == PushRecordStatusType.REQUEST_SUBMITTING;
  }

  private boolean isDeletableStatus(PushRecordStatusType status) {
    return status != PushRecordStatusType.REQUEST_SUBMITTING && status != PushRecordStatusType.REQUEST_ACCEPTED;
  }

  private static boolean checkIfResendingTarget(
      final Boolean includeUndeliveredRecipients,
      final PushRecordResult record) {
    final var status = record.status();
    return (includeUndeliveredRecipients && (status == PushRecordStatusType.REQUEST_SUBMITTED || status == PushRecordStatusType.REQUEST_SUBMITTING)) ||
        status == PushRecordStatusType.DELIVERY_FAILED ||
        (status == PushRecordStatusType.REQUEST_FAILED
            && record.ableToResend())
        || status == PushRecordStatusType.REQUEST_CANCELED;
  }
}

