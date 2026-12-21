package com.hmg.notification.integration.consumer.sms.listener;

import static com.hmg.notification.integration.consumer.sms.service.SmsNotifierService.BULK_SUBMIT_CLOSED_EXCEPTION;

import com.hmg.notification.integration.consumer.sms.model.SendTicketReferencePair;
import com.hmg.notification.integration.consumer.sms.model.enumerate.RecordEntryFetchStatus;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.error.BulkSendException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.ticket.metadata.sms.SmsRecordMetadata;
import com.hmg.notification.base.common.ticket.ticket.ResendTicket;
import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;
import com.hmg.notification.base.common.ticket.ticket.sms.SmsRecordEntryResendTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.SmsRecordEntryScheduleTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.SmsRecordEntryTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.SmsRecordResendTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.SmsRecordTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.SmsScheduleTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.dlq.SmsRecordEntryStep1DLQTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.dlq.SmsRecordStep1DLQTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.dlq.SmsRecordStep2DLQTicket;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsScheduledStatusType;
import com.hmg.notification.base.common.dto.sms.model.record.SmsRecordResult;
import com.hmg.notification.base.domain.sms.record.SmsRecordPreEncryptedEntity;
import com.hmg.notification.base.domain.sms.record.model.dto.CreateSmsRecordDto;
import com.hmg.notification.base.domain.sms.record.model.dto.CreateSmsRecordEntryDto;
import com.hmg.notification.base.domain.sms.record.model.dto.GetSmsRecordEntryDto;
import com.hmg.notification.base.domain.sms.record.model.dto.GetSmsRecordsDto;
import com.hmg.notification.base.domain.sms.record.model.dto.UpdateRecordStatusDto;
import com.hmg.notification.base.domain.sms.schedule.model.dto.CreateSmsMessageScheduleDto;
import com.hmg.notification.integration.consumer.sms.service.BulkResendService;
import com.hmg.notification.integration.consumer.sms.service.DeadLetterQueueService;
import com.hmg.notification.integration.consumer.sms.service.SmsNotifierService;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.KafkaListeners;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SmsSendTicketListener {

  private final SmsNotifierService smsNotifierService;
  private final BulkResendService bulkResendService;
  private final DeadLetterQueueService deadLetterQueueService;

  public SmsSendTicketListener(
      final SmsNotifierService smsNotifierService,
      final BulkResendService bulkResendService,
      final DeadLetterQueueService deadLetterQueueService) {
    this.smsNotifierService = smsNotifierService;
    this.bulkResendService = bulkResendService;
    this.deadLetterQueueService = deadLetterQueueService;
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).SMS_RECORD_ENTRY.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).SMS_RECORD_ENTRY.getTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-entry.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-entry.enabled}",
      containerFactory = "batchListenerFactory"
  )
  public void listenRecordEntry(List<SmsRecordEntryTicket> recordEntryTickets) {
    log.debug("Consumed record entry tickets. count={}", recordEntryTickets.size());

    // Step1
    var insertedRecordEntries = smsNotifierService.createRecordEntries(recordEntryTickets);
    if (insertedRecordEntries == null) {
      // Step1 DLQ
      log.warn("Cannot insert record entries. Enqueue into dead letter topic.");
      recordEntryTickets.stream()
          .map(SmsRecordEntryTicket::toStep1DLQTicket)
          .forEach(deadLetterQueueService::enqueue);
    } else {
      log.debug("Created record entries. count={}", insertedRecordEntries.size());
    }
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).SMS_RECORD_ENTRY.getStep1DLQTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).SMS_RECORD_ENTRY.getStep1DLQTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-entry-dlq-step1.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-entry-dlq-step1.enabled}",
      containerFactory = "batchListenerFactory"
  )
  public void listenRecordEntryDLQ(List<SmsRecordEntryStep1DLQTicket> recordEntryDLQTickets) {
    var insertedRecordEntries = smsNotifierService.createRecordEntries(recordEntryDLQTickets);
    if (insertedRecordEntries == null) {
      // Step1 DLQ again
      log.warn("[DLQ-Step1] Cannot insert record entries. Enqueue into dead letter topic.");
      recordEntryDLQTickets.stream()
          .map(SmsRecordEntryStep1DLQTicket::withIncreasedRetryCount)
          .forEach(deadLetterQueueService::enqueue);
    } else {
      log.debug("[DLQ-Step1] Created record entries. count={}", insertedRecordEntries.size());
    }
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).SMS_RECORD.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).SMS_RECORD.getTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record.enabled}",
      containerFactory = "batchListenerFactory",
      concurrency = /* language=SpEL */ "${notifier.parallelism.listener-concurrency.record}"
  )
  public void listenRecord(List<SmsRecordTicket> recordTickets) {
    log.debug("Consumed record tickets. count={}", recordTickets.size());

    // Step1
    var initialRecordPairs =
        recordTickets.stream()
            .map(recordTicket ->
                SendTicketReferencePair.of(recordTicket,
                    smsNotifierService.buildCreateRecord(
                        recordTicket.productId(),
                        recordTicket.applicationId(),
                        recordTicket.recordEntryId(),
                        recordTicket.billingKey(),
                        recordTicket.collectorId(),
                        recordTicket.recordSequence(),
                        recordTicket.receiverNumber(),
                        recordTicket.parameters(),
                        recordTicket.requestedAt())))
            .toList();
    var requestedRecordPairs = smsNotifierService.send(initialRecordPairs);

    // Step1 DLQ
    requestedRecordPairs.stream()
        .filter(pair -> pair.record().status() == SmsRecordStatusType.REQUEST_SUBMITTING)
        .map(SendTicketReferencePair::ticket)
        .map(SmsRecordTicket::toStep1DLQTicket)
        .forEach(deadLetterQueueService::enqueue);

    // Step2
    var insertedRecords = smsNotifierService.createRecords(
        requestedRecordPairs.stream()
            .filter(pair -> pair.record().status() != SmsRecordStatusType.REQUEST_SUBMITTING)
            .map(SendTicketReferencePair::record)
            .toList()
    );
    if (insertedRecords == null) {
      var encryptedRecordPairs = smsNotifierService.encryptRecords(
          requestedRecordPairs.stream()
              .filter(pair -> pair.record().status() != SmsRecordStatusType.REQUEST_SUBMITTING)
              .toList()
      );
      smsNotifierService.putRecordSnapshotMetadata(encryptedRecordPairs);
      // Step2 DLQ
      encryptedRecordPairs.stream()
          .map(pair -> pair.ticket().toStep2DLQTicket(pair.record()))
          .forEach(deadLetterQueueService::enqueue);
    } else {
      smsNotifierService.deleteMetadata(
          requestedRecordPairs.stream()
              .filter(pair -> isDeletableStatus(pair.record().status()))
              .map(SendTicketReferencePair::ticket)
              .toList()
      );
    }
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).SMS_RECORD.getStep1DLQTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).SMS_RECORD.getStep1DLQTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-dlq-step1.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-dlq-step1.enabled}",
      containerFactory = "batchListenerFactory"
  )
  public void listenRecordStep1DLQ(List<SmsRecordStep1DLQTicket> recordDLQTickets) {
    log.debug("Consumed record step1 DLQ tickets. count={}", recordDLQTickets.size());

    // Step1
    var initialRecordPairs =
        recordDLQTickets.stream()
            .map(recordDLQTicket ->
                SendTicketReferencePair.of(recordDLQTicket,
                    smsNotifierService.buildCreateRecord(
                        recordDLQTicket.productId(),
                        recordDLQTicket.applicationId(),
                        recordDLQTicket.recordEntryId(),
                        recordDLQTicket.billingKey(),
                        recordDLQTicket.collectorId(),
                        recordDLQTicket.recordSequence(),
                        recordDLQTicket.receiverNumber(),
                        recordDLQTicket.parameters(),
                        recordDLQTicket.requestedAt())))
            .toList();
    var requestedRecordPairs = smsNotifierService.send(initialRecordPairs);

    // Step1 DLQ again
    requestedRecordPairs.stream()
        .filter(pair -> pair.record().status() == SmsRecordStatusType.REQUEST_SUBMITTING)
        .map(SendTicketReferencePair::ticket)
        .map(SmsRecordStep1DLQTicket::withIncreasedRetryCount)
        .forEach(deadLetterQueueService::enqueue);

    // Step2
    var insertedRecords = smsNotifierService.createRecords(
        requestedRecordPairs.stream()
            .filter(pair -> pair.record().status() != SmsRecordStatusType.REQUEST_SUBMITTING)
            .map(SendTicketReferencePair::record)
            .toList()
    );
    if (insertedRecords == null) {
      var encryptedRecordPairs = smsNotifierService.encryptRecords(
          requestedRecordPairs.stream()
              .filter(pair -> pair.record().status() != SmsRecordStatusType.REQUEST_SUBMITTING)
              .toList()
      );
      smsNotifierService.putRecordSnapshotMetadata(encryptedRecordPairs);
      // Step2 DLQ
      encryptedRecordPairs.stream()
          .map(pair -> pair.ticket().toStep2DLQTicket(pair.record()))
          .forEach(deadLetterQueueService::enqueue);
    } else {
      smsNotifierService.deleteMetadata(
          requestedRecordPairs.stream()
              .filter(pair -> pair.record().status() != SmsRecordStatusType.REQUEST_SUBMITTING)
              .map(SendTicketReferencePair::ticket)
              .toList()
      );
    }
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).SMS_RECORD.getStep2DLQTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).SMS_RECORD.getStep2DLQTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-dlq-step2.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-dlq-step2.enabled}",
      containerFactory = "batchListenerFactory"
  )
  public void listenRecordStep2DLQ(List<SmsRecordStep2DLQTicket<SmsRecordPreEncryptedEntity>> recordDLQTickets) {
    var insertedRecords = smsNotifierService.createPreEncryptedRecords(
        recordDLQTickets.stream()
            .map(SmsRecordStep2DLQTicket::entitySnapshot)
            .toList()
    );
    if (insertedRecords == null) {
      // Step2 DLQ again
      recordDLQTickets.stream()
          .map(SmsRecordStep2DLQTicket::withIncreasedRetryCount)
          .forEach(deadLetterQueueService::enqueue);
    }
  }

  @KafkaListeners({
      @KafkaListener(
          id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).SMS_RECORD_ENTRY_RESEND.getTopic() + '-listener'}",
          topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).SMS_RECORD_ENTRY_RESEND.getTopic()}",
          groupId = /* language=SpEL */ "${notifier.listener.record-entry-resend.consumer-group}",
          autoStartup = /* language=SpEL */ "${notifier.listener.record-entry-resend.enabled}",
          containerFactory = "singleListenerFactory"
      ),
      @KafkaListener(
          id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).SMS_RECORD_ENTRY_RESEND.getStep1DLQTopic() + '-listener'}",
          topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).SMS_RECORD_ENTRY_RESEND.getStep1DLQTopic()}", groupId = /* language=SpEL */ "${notifier.listener.record-entry-resend-dlq-step1.consumer-group}",
          autoStartup = /* language=SpEL */ "${notifier.listener.record-entry-resend-dlq-step1.enabled}",
          containerFactory = "singleDlqListenerFactory"
      )
  })
  public void listenRecordEntryResend(final SmsRecordEntryResendTicket ticket) {
    log.debug("Consumed record entry resend ticket.");
    if (isRetryCountExceeded(ticket)) {
      throw BulkSendException.of("Retry count exceeded", ErrorType.BULK_SEND_RETRY_EXCEEDED_ERROR);
    }

    // Step1
    final var entry = smsNotifierService.getRecordEntry(
        GetSmsRecordEntryDto.builder()
            .productId(ticket.productId())
            .applicationId(ticket.applicationId())
            .entryId(ticket.originalRecordEntryId())
            .sendType(SendType.BULK)
            .build());
    final var createRecordEntry = CreateSmsRecordEntryDto.of(
        ticket,
        entry.messageSizeLimitPolicy(),
        entry.sendType(),
        entry.templateId(),
        entry.templateName(),
        entry.senderNumber(),
        entry.type(),
        entry.deliveryType(),
        entry.optOutNumber(),
        entry.optOutType(),
        entry.recordEntryFetchStatus().name());
    final var newRecordEntry = smsNotifierService.createRecordEntry(createRecordEntry);
    if (newRecordEntry == null) {
      log.warn("Cannot insert record entry for resend. Enqueue into dead letter topic.");
      deadLetterQueueService.enqueue(ticket.withIncreasedRetryCount(), DlqStepType.STEP1);
      return;
    }
    if (entry.recordEntryFetchStatus() != RecordEntryFetchStatus.SUCCESS) {
      return;
    }

    // TODO: Double check the search period (to)
    var getSmsRecords = GetSmsRecordsDto.init(entry.applicationId(), entry.entryId(), entry.publishedAt(), entry.submitClosedAt().plusDays(7L));
    var hasNext = true;
    final var includeUndeliveredRecipients = ticket.includeUndeliveredRecipients();
    final var dryRun = ticket.dryRun();
    while (hasNext) {
      final var originalRecords = smsNotifierService.getRecords(getSmsRecords);
      final var recordTickets = originalRecords.stream()
          .filter(record -> checkIfResendingTarget(includeUndeliveredRecipients, record))
          .map(record -> SmsRecordResendTicket.of(record, newRecordEntry.entryId(), dryRun, ticket.submitClosedAt(), ticket.billingKey()))
          .toList();

      for (var recordTicket : recordTickets) {
        try {
          bulkResendService.enqueue(recordTicket, DlqStepType.INITIAL);
        } catch (Exception e) {
          log.warn("Cannot insert record for resend. Enqueue into dead letter topic.");
          deadLetterQueueService.enqueue(recordTicket.withIncreasedRetryCount(), DlqStepType.STEP1);
        }
      }

      hasNext = originalRecords.hasNext();
      getSmsRecords = getSmsRecords.next();
    }
  }

  private static boolean checkIfResendingTarget(
      final Boolean includeUndeliveredRecipients,
      final SmsRecordResult record) {
    final var status = record.status();
    return (includeUndeliveredRecipients && (status == SmsRecordStatusType.REQUEST_SUBMITTED || status == SmsRecordStatusType.REQUEST_SUBMITTING)) ||
        status == SmsRecordStatusType.DELIVERY_FAILED ||
        (status == SmsRecordStatusType.REQUEST_FAILED && record.ableToResend()) ||
        status == SmsRecordStatusType.REQUEST_CANCELED;
  }

  @KafkaListeners({
      @KafkaListener(
          id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).SMS_RECORD_RESEND.getTopic() + '-listener'}",
          topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).SMS_RECORD_RESEND.getTopic()}",
          groupId = /* language=SpEL */ "${notifier.listener.record-resend.consumer-group}",
          autoStartup = /* language=SpEL */ "${notifier.listener.record-resend.enabled}",
          containerFactory = "singleListenerFactory"
      ),
      @KafkaListener(
          id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).SMS_RECORD_RESEND.getStep1DLQTopic() + '-listener'}",
          topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).SMS_RECORD_RESEND.getStep1DLQTopic()}",
          groupId = /* language=SpEL */ "${notifier.listener.record-resend-dlq-step1.consumer-group}",
          autoStartup = /* language=SpEL */ "${notifier.listener.record-resend-dlq-step1.enabled}",
          containerFactory = "singleDlqListenerFactory"
      ),
  })
  public void listenRecordResendStep1(final SmsRecordResendTicket ticket) {
    log.debug("Consumed record resend ticket.");
    if (isRetryCountExceeded(ticket)) {
      smsNotifierService.updateRecordStatus(
          ticket.withStatus(SmsRecordStatusType.REQUEST_FAILED)
              .withFailedReason(ErrorType.BULK_SEND_RETRY_EXCEEDED_ERROR.getMessage())
              .withAbleToResend(true));
      return;
    }
    final var createRecord = CreateSmsRecordDto.of(ticket);
    final var newRecord = smsNotifierService.createRecord(createRecord);
    if (newRecord == null) {
      log.warn("Cannot insert records for resend. Enqueue into dead letter topic step 1.");
      deadLetterQueueService.enqueue(ticket.withIncreasedRetryCount(), DlqStepType.STEP1);
      return;
    }

    listenRecordResendStep2(ticket.withRecordId(newRecord.recordId()));
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).SMS_RECORD_RESEND.getStep2DLQTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).SMS_RECORD_RESEND.getStep2DLQTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-resend-dlq-step2.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-resend-dlq-step2.enabled}",
      containerFactory = "singleDlqListenerFactory"
  )
  public void listenRecordResendStep2(final SmsRecordResendTicket ticket) {
    log.debug("Consumed record resend step 2 dlq ticket.");
    if (isRetryCountExceeded(ticket)) {
      smsNotifierService.updateRecordStatus(
          ticket.withStatus(SmsRecordStatusType.REQUEST_FAILED)
              .withFailedReason(ErrorType.BULK_SEND_RETRY_EXCEEDED_ERROR.getMessage())
              .withAbleToResend(true));
      return;
    }
    // record entry 메타데이터 획득 및 검증
    if (ZonedDateTime.now().isAfter(ticket.submitClosedAt())) {
      smsNotifierService.updateRecordStatus(
          ticket.withStatus(SmsRecordStatusType.REQUEST_FAILED)
              .withAbleToResend(true)
              .withFailedReason(BULK_SUBMIT_CLOSED_EXCEPTION.getMessage()));
      return;
    }

    final var sendResult = smsNotifierService.resend(ticket);
    if (sendResult == null) {
      log.warn("Cannot send for resend. Enqueue into dead letter topic step 2.");
      deadLetterQueueService.enqueue(ticket.withIncreasedRetryCount(), DlqStepType.STEP2);
      return;
    }

    final var identifier = sendResult.identifier();
    listenRecordResendStep3(
        ticket.withStatus(sendResult.status())
            .withFailedReason(sendResult.failedReason())
            .withAbleToResend(sendResult.ableToResend())
            .withRequestId(identifier != null ? identifier.requestId() : null)
            .withRecipientSeq(identifier != null ? identifier.recipientSeq() : null));
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).SMS_RECORD_RESEND.getStep3DLQTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).SMS_RECORD_RESEND.getStep3DLQTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-resend-dlq-step3.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-resend-dlq-step3.enabled}",
      containerFactory = "singleDlqListenerFactory"
  )
  public void listenRecordResendStep3(final SmsRecordResendTicket ticket) {
    log.debug("Consumed record resend step 3 dlq ticket.");
    if (isRetryCountExceeded(ticket)) {
      smsNotifierService.updateRecordStatus(
          ticket.withStatus(SmsRecordStatusType.REQUEST_FAILED)
              .withFailedReason(ErrorType.BULK_SEND_RETRY_EXCEEDED_ERROR.getMessage())
              .withAbleToResend(true));
      return;
    }
    final var updatedRecord = smsNotifierService.updateRecordStatus(ticket);
    if (updatedRecord == null) {
      log.warn("Cannot update record for resend. Enqueue into dead letter topic step 3.");
      deadLetterQueueService.enqueue(ticket.withIncreasedRetryCount(), DlqStepType.STEP3);
      return;
    }

    if (updatedRecord.status() != SmsRecordStatusType.REQUEST_SUBMITTED) {
      log.warn("Still submitting for resend. Enqueue into dead letter topic step 2.");
      deadLetterQueueService.enqueue(ticket.withIncreasedRetryCount(), DlqStepType.STEP2);
    }
  }

  private boolean isRetryCountExceeded(final ResendTicket ticket) {
    return ticket.retryCount() != null && ticket.retryCount() > 4;
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).SMS_RECORD_ENTRY_SCHEDULE.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).SMS_RECORD_ENTRY_SCHEDULE.getTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-entry-schedule.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-entry-schedule.enabled}",
      containerFactory = "batchListenerFactory"
  )
  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).SMS_RECORD_ENTRY_SCHEDULE.getStep1DLQTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).SMS_RECORD_ENTRY_SCHEDULE.getStep1DLQTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-entry-schedule-dlq-step1.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-entry-schedule-dlq-step1.enabled}",
      containerFactory = "batchListenerFactory"
  )
  public void listenRecordEntrySchedule(List<SmsRecordEntryScheduleTicket> recordEntryScheduleTickets) {
    log.debug("Consumed record entry schedule tickets. count={}", recordEntryScheduleTickets.size());

    var ticketsUnderRetryLimit = recordEntryScheduleTickets.stream()
        .filter(ticket -> !isRetryCountExceeded(ticket.retryCount()))
        .toList();

    // Step1
    var insertedRecordEntries = smsNotifierService.createSmsMessageSchedules(
        ticketsUnderRetryLimit.stream()
            .map(ticket -> CreateSmsMessageScheduleDto.builder()
                .entryId(ticket.recordEntryId())
                .productId(ticket.productId())
                .applicationId(ticket.applicationId())
                .templateId(UUID.fromString(ticket.templateId()))
                .scheduledAt(ticket.scheduledAt())
                .status(SmsScheduledStatusType.SCHEDULE_WAITING)
                .build())
            .toList());
    if (insertedRecordEntries == null) {
      // Step1 DLQ
      log.warn("Cannot insert message schedules. Enqueue into dead letter topic. tickets={}", ticketsUnderRetryLimit);
      ticketsUnderRetryLimit
          .forEach(ticket -> deadLetterQueueService.enqueue(ticket.withIncreasedRetryCount(), DlqStepType.STEP1));
    } else {
      log.debug("Created message schedules. count={}", insertedRecordEntries.size());
    }
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).SMS_SCHEDULE.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).SMS_SCHEDULE.getTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-schedule.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-schedule.enabled}",
      containerFactory = "batchListenerFactory"
  )
  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).SMS_SCHEDULE.getStep1DLQTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).SMS_SCHEDULE.getStep1DLQTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-schedule-dlq-step1.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-schedule-dlq-step1.enabled}",
      containerFactory = "batchListenerFactory"
  )
  public void listenRecordSchedule(List<SmsScheduleTicket> smsScheduleTickets) {
    log.debug("Consumed schedule tickets. count={}", smsScheduleTickets.size());

    var results = smsNotifierService.sendScheduleTickets(smsScheduleTickets);

    for (var pair : results) {
      SmsScheduleTicket scheduleTicket = pair.getLeft();
      UpdateRecordStatusDto statusDto = pair.getRight();

      if (statusDto == null) {
        continue;
      }

      if (isHandlingByDeadLetter(statusDto.status())) {
        deadLetterQueueService.enqueue(scheduleTicket.withIncreasedRetryCount(), DlqStepType.STEP1);
      }

      smsNotifierService.updateRecordStatus(statusDto);
    }

    smsNotifierService.deleteMetadataList(
        results.stream()
            .filter(pair -> pair.getRight() != null && isDeletableStatus(pair.getRight().status()))
            .map(Pair::getLeft)
            .map(ticket ->
                new SmsRecordMetadata(
                    ticket.productId(),
                    ticket.applicationId(),
                    ticket.recordEntryId(),
                    ticket.collectorId(),
                    ticket.recordSequence(),
                    null,
                    null,
                    null))
            .toList()
    );
  }

  /*
    The REQUEST_SUBMITTING state occurs when a RestClientException is thrown.
    This state requires reprocessing via the dead letter queue.
   */
  private boolean isHandlingByDeadLetter(SmsRecordStatusType status) {
    return status == SmsRecordStatusType.REQUEST_SUBMITTING;
  }

  /*
    REQUEST_SUBMITTING status indicates the message failed to send to CSP.
    REQUEST_ACCEPTED status means the message has not been sent to CSP yet or is a scheduled message.
   */
  private boolean isDeletableStatus(SmsRecordStatusType status) {
    return status != SmsRecordStatusType.REQUEST_SUBMITTING && status != SmsRecordStatusType.REQUEST_ACCEPTED;
  }

  private boolean isRetryCountExceeded(Long retryCount) {
    return retryCount != null && retryCount > 4;
  }

}
