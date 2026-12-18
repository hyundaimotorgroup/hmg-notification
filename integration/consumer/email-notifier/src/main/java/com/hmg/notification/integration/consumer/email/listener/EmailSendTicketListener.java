package com.hmg.notification.integration.consumer.email.listener;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordStatusType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailScheduledStatusType;
import com.hmg.notification.base.common.dto.email.model.record.EmailRecordResult;
import com.hmg.notification.base.common.error.BulkSendException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.ticket.metadata.email.EmailRecordMetadata;
import com.hmg.notification.base.common.ticket.ticket.email.EmailRecordEntryResendTicket;
import com.hmg.notification.base.common.ticket.ticket.email.EmailRecordEntryScheduleTicket;
import com.hmg.notification.base.common.ticket.ticket.email.EmailRecordEntryTicket;
import com.hmg.notification.base.common.ticket.ticket.email.EmailRecordResendTicket;
import com.hmg.notification.base.common.ticket.ticket.email.EmailRecordTicket;
import com.hmg.notification.base.common.ticket.ticket.email.EmailScheduleTicket;
import com.hmg.notification.base.common.ticket.ticket.email.dlq.EmailRecordEntryStep1DLQTicket;
import com.hmg.notification.base.common.ticket.ticket.email.dlq.EmailRecordStep1DLQTicket;
import com.hmg.notification.base.common.ticket.ticket.email.dlq.EmailRecordStep2DLQTicket;
import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;
import com.hmg.notification.base.domain.email.record.EmailRecordPreEncryptedEntity;
import com.hmg.notification.base.domain.email.record.model.dto.CreateEmailRecordEntryDto;
import com.hmg.notification.base.domain.email.record.model.dto.CreateRecordDto;
import com.hmg.notification.base.domain.email.record.model.dto.GetEmailRecordEntryDto;
import com.hmg.notification.base.domain.email.record.model.dto.GetEmailRecordsDto;
import com.hmg.notification.base.domain.email.record.model.dto.UpdateRecordStatusDto;
import com.hmg.notification.base.domain.email.schedule.model.dto.CreateEmailMessageScheduleDto;
import com.hmg.notification.integration.consumer.email.model.SendTicketReferencePair;
import com.hmg.notification.integration.consumer.email.model.enumerate.RecordEntryFetchStatus;
import com.hmg.notification.integration.consumer.email.service.BulkResendService;
import com.hmg.notification.integration.consumer.email.service.DeadLetterQueueService;
import com.hmg.notification.integration.consumer.email.service.EmailNotifierService;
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
public class EmailSendTicketListener {

  private final EmailNotifierService emailNotifierService;
  private final DeadLetterQueueService deadLetterQueueService;
  private final BulkResendService bulkResendService;

  public EmailSendTicketListener(
      EmailNotifierService emailNotifierService,
      DeadLetterQueueService deadLetterQueueService,
      BulkResendService bulkResendService) {
    this.emailNotifierService = emailNotifierService;
    this.deadLetterQueueService = deadLetterQueueService;
    this.bulkResendService = bulkResendService;
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).EMAIL_RECORD_ENTRY.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).EMAIL_RECORD_ENTRY.getTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-entry.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-entry.enabled}",
      containerFactory = "batchListenerFactory"
  )
  public void listenRecordEntry(List<EmailRecordEntryTicket> recordEntryTickets) {
    log.debug("Consumed record entry tickets. count={}", recordEntryTickets.size());

    // Step1
    var insertedRecordEntries = emailNotifierService.createRecordEntries(recordEntryTickets);
    if (insertedRecordEntries == null) {
      // Step1 DLQ
      log.warn("Cannot insert record entries. Enqueue into dead letter topic.");
      recordEntryTickets.stream()
          .map(EmailRecordEntryTicket::toStep1DLQTicket)
          .forEach(deadLetterQueueService::enqueue);
    } else {
      log.debug("Created record entries. count={}", insertedRecordEntries.size());
    }  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).EMAIL_RECORD_ENTRY.getStep1DLQTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).EMAIL_RECORD_ENTRY.getStep1DLQTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-entry-dlq-step1.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-entry-dlq-step1.enabled}",
      containerFactory = "batchListenerFactory"
  )
  public void listenRecordEntryDLQ(List<EmailRecordEntryStep1DLQTicket> recordEntryDLQTickets) {
    var insertedRecordEntries = emailNotifierService.createRecordEntries(recordEntryDLQTickets);
    if (insertedRecordEntries == null) {
      // Step1 DLQ again
      log.warn("[DLQ-Step1] Cannot insert record entries. Enqueue into dead letter topic.");
      recordEntryDLQTickets.stream()
          .map(EmailRecordEntryStep1DLQTicket::withIncreasedRetryCount)
          .forEach(deadLetterQueueService::enqueue);
    } else {
      log.debug("[DLQ-Step1] Created record entries. count={}", insertedRecordEntries.size());
    }  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).EMAIL_RECORD.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).EMAIL_RECORD.getTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record.enabled}",
      containerFactory = "batchListenerFactory",
      concurrency = "3"
  )
  public void listenRecord(List<EmailRecordTicket> recordTickets) {
    log.info("Consumed record tickets. count={}", recordTickets.size());

    // Step1
    var initialRecordPairs =
        recordTickets.stream()
            .map(recordTicket ->
                SendTicketReferencePair.of(recordTicket,
                    emailNotifierService.buildCreateRecord(
                        recordTicket.productId(),
                        recordTicket.applicationId(),
                        recordTicket.recordEntryId(),
                        recordTicket.collectorId(),
                        recordTicket.recordSequence(),
                        recordTicket.email(),
                        recordTicket.name(),
                        recordTicket.parameters(),
                        recordTicket.requestedAt())))
            .toList();
    var requestedRecordPairs = emailNotifierService.send(initialRecordPairs);

    // Step1 DLQ
    requestedRecordPairs.stream()
        .filter(pair -> pair.record().status() == EmailRecordStatusType.REQUEST_SUBMITTING)
        .map(SendTicketReferencePair::ticket)
        .map(EmailRecordTicket::toStep1DLQTicket)
        .forEach(deadLetterQueueService::enqueue);

    // Step2
    var insertedRecords = emailNotifierService.createRecords(
        requestedRecordPairs.stream()
            .filter(pair -> pair.record().status() != EmailRecordStatusType.REQUEST_SUBMITTING)
            .map(SendTicketReferencePair::record)
            .toList()
    );
    if (insertedRecords == null) {
      var encryptedRecordPairs = emailNotifierService.encryptRecords(
          requestedRecordPairs.stream()
              .filter(pair -> pair.record().status() != EmailRecordStatusType.REQUEST_SUBMITTING)
              .toList()
      );
      emailNotifierService.putRecordSnapshotMetadata(encryptedRecordPairs);
      // Step2 DLQ
      encryptedRecordPairs.stream()
          .map(pair -> pair.ticket().toStep2DLQTicket(pair.record()))
          .forEach(deadLetterQueueService::enqueue);
    } else {
      emailNotifierService.deleteMetadata(
          requestedRecordPairs.stream()
              .filter(pair -> isDeletableStatus(pair.record().status()))
              .map(SendTicketReferencePair::ticket)
              .toList()
      );
    }  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).EMAIL_RECORD.getStep1DLQTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).EMAIL_RECORD.getStep1DLQTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-dlq-step1.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-dlq-step1.enabled}",
      containerFactory = "batchListenerFactory"
  )
  public void listenRecordStep1DLQ(List<EmailRecordStep1DLQTicket> recordDLQTickets) {
    log.debug("Consumed record step1 DLQ tickets. count={}", recordDLQTickets.size());

    // Step1
    var initialRecordPairs =
        recordDLQTickets.stream()
            .map(recordDLQTicket ->
                SendTicketReferencePair.of(recordDLQTicket,
                    emailNotifierService.buildCreateRecord(
                        recordDLQTicket.productId(),
                        recordDLQTicket.applicationId(),
                        recordDLQTicket.recordEntryId(),
                        recordDLQTicket.collectorId(),
                        recordDLQTicket.recordSequence(),
                        recordDLQTicket.email(),
                        recordDLQTicket.name(),
                        recordDLQTicket.parameters(),
                        recordDLQTicket.requestedAt())))
            .toList();
    var requestedRecordPairs = emailNotifierService.send(initialRecordPairs);

    // Step1 DLQ again
    requestedRecordPairs.stream()
        .filter(pair -> pair.record().status() == EmailRecordStatusType.REQUEST_SUBMITTING)
        .map(SendTicketReferencePair::ticket)
        .map(EmailRecordStep1DLQTicket::withIncreasedRetryCount)
        .forEach(deadLetterQueueService::enqueue);

    // Step2
    var insertedRecords = emailNotifierService.createRecords(
        requestedRecordPairs.stream()
            .filter(pair -> pair.record().status() != EmailRecordStatusType.REQUEST_SUBMITTING)
            .map(SendTicketReferencePair::record)
            .toList()
    );
    if (insertedRecords == null) {
      var encryptedRecordPairs = emailNotifierService.encryptRecords(
          requestedRecordPairs.stream()
              .filter(pair -> pair.record().status() != EmailRecordStatusType.REQUEST_SUBMITTING)
              .toList()
      );
      emailNotifierService.putRecordSnapshotMetadata(encryptedRecordPairs);
      // Step2 DLQ
      encryptedRecordPairs.stream()
          .map(pair -> pair.ticket().toStep2DLQTicket(pair.record()))
          .forEach(deadLetterQueueService::enqueue);
    } else {
      emailNotifierService.deleteMetadata(
          requestedRecordPairs.stream()
              .filter(pair -> pair.record().status() != EmailRecordStatusType.REQUEST_SUBMITTING)
              .map(SendTicketReferencePair::ticket)
              .toList()
      );
    }  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).EMAIL_RECORD.getStep2DLQTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).EMAIL_RECORD.getStep2DLQTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-dlq-step2.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-dlq-step2.enabled}",
      containerFactory = "batchListenerFactory"
  )
  public void listenRecordStep2DLQ(List<EmailRecordStep2DLQTicket<EmailRecordPreEncryptedEntity>> recordDLQTickets) {
    var insertedRecords = emailNotifierService.createPreEncryptedRecords(
        recordDLQTickets.stream()
            .map(EmailRecordStep2DLQTicket::entitySnapshot)
            .toList()
    );
    if (insertedRecords == null) {
      // Step2 DLQ again
      recordDLQTickets.stream()
          .map(EmailRecordStep2DLQTicket::withIncreasedRetryCount)
          .forEach(deadLetterQueueService::enqueue);
    }  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).EMAIL_RECORD_ENTRY_SCHEDULE.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).EMAIL_RECORD_ENTRY_SCHEDULE.getTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-entry-schedule.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-entry-schedule.enabled}",
      containerFactory = "batchListenerFactory"
  )
  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).EMAIL_RECORD_ENTRY_SCHEDULE.getStep1DLQTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).EMAIL_RECORD_ENTRY_SCHEDULE.getStep1DLQTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-entry-schedule-dlq-step1.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-entry-schedule-dlq-step1.enabled}",
      containerFactory = "batchListenerFactory"
  )
  public void listenRecordEntrySchedule(List<EmailRecordEntryScheduleTicket> recordEntryScheduleTickets) {
    log.debug("Consumed record entry schedule tickets. count={}", recordEntryScheduleTickets.size());

    var ticketsUnderRetryLimit = recordEntryScheduleTickets.stream()
        .filter(ticket -> !isRetryCountExceeded(ticket.retryCount()))
        .toList();

    // Step1
    var insertedRecordEntries = emailNotifierService.createEmailMessageSchedules(
        ticketsUnderRetryLimit.stream()
            .map(ticket -> CreateEmailMessageScheduleDto.builder()
                .entryId(ticket.recordEntryId())
                .productId(ticket.productId())
                .applicationId(ticket.applicationId())
                .templateId(UUID.fromString(ticket.templateId()))
                .scheduledAt(ticket.scheduledAt())
                .status(EmailScheduledStatusType.SCHEDULE_WAITING)
                .build())
            .toList());
    if (insertedRecordEntries == null) {
      // Step1 DLQ
      log.warn("Cannot insert message schedules. Enqueue into dead letter topic. tickets={}", recordEntryScheduleTickets);
      ticketsUnderRetryLimit
          .forEach(ticket -> deadLetterQueueService.enqueue(ticket.withIncreasedRetryCount(), DlqStepType.STEP1));
    } else {
      log.debug("Created message schedules. count={}", insertedRecordEntries.size());
    }  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).EMAIL_SCHEDULE.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).EMAIL_SCHEDULE.getTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-schedule.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-schedule.enabled}",
      containerFactory = "batchListenerFactory"
  )
  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).EMAIL_SCHEDULE.getStep1DLQTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).EMAIL_SCHEDULE.getStep1DLQTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-schedule-dlq-step1.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-schedule-dlq-step1.enabled}",
      containerFactory = "batchListenerFactory"
  )
  public void listenRecordSchedule(List<EmailScheduleTicket> emailScheduleTickets) {
    log.debug("Consumed schedule tickets. count={}", emailScheduleTickets.size());

    var results = emailNotifierService.sendScheduleTickets(emailScheduleTickets);

    for (var pair : results) {
      EmailScheduleTicket scheduleTicket = pair.getLeft();
      UpdateRecordStatusDto statusDto = pair.getRight();

      if (statusDto == null) {
        continue;
      }

      if (isHandlingByDeadLetter(statusDto.status())) {
        deadLetterQueueService.enqueue(scheduleTicket.withIncreasedRetryCount(), DlqStepType.STEP1);
      }

      emailNotifierService.updateRecordStatus(statusDto);
    }
    emailNotifierService.deleteMetadataList(
        results.stream()
            .filter(pair -> pair.getRight() != null && isDeletableStatus(pair.getRight().status()))
            .map(Pair::getLeft)
            .map(ticket ->
                new EmailRecordMetadata(
                    ticket.productId(),
                    ticket.applicationId(),
                    ticket.recordEntryId(),
                    ticket.collectorId(),
                    ticket.recordSequence(),
                    null,
                    null,
                    null,
                    null))
            .toList()
    );

  }

  @KafkaListeners({
      @KafkaListener(
          id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).EMAIL_RECORD_ENTRY_RESEND.getTopic() + '-listener'}",
          topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).EMAIL_RECORD_ENTRY_RESEND.getTopic()}",
          groupId = /* language=SpEL */ "${notifier.listener.record-entry-resend.consumer-group}",
          autoStartup = /* language=SpEL */ "${notifier.listener.record-entry-resend.enabled}",
          containerFactory = "singleListenerFactory"
      ),
      @KafkaListener(
          id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).EMAIL_RECORD_ENTRY_RESEND.getStep1DLQTopic() + '-listener'}",
          topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordEntryTicketTopic).EMAIL_RECORD_ENTRY_RESEND.getStep1DLQTopic()}",
          groupId = /* language=SpEL */ "${notifier.listener.record-entry-resend-dlq-step1.consumer-group}",
          autoStartup = /* language=SpEL */ "${notifier.listener.record-entry-resend-dlq-step1.enabled}",
      containerFactory = "singleListenerFactory"
      )  })
  public void listenerRecordEntryResend(final EmailRecordEntryResendTicket ticket) {
    log.debug("Consumed record entry resend ticket");
    if (isRetryCountExceeded(ticket.retryCount())) {
      throw BulkSendException.of("Retry count exceeded", ErrorType.BULK_SEND_RETRY_EXCEEDED_ERROR);
    }
    // Step 1
    final var emailRecordEntryDto = GetEmailRecordEntryDto.builder()
        .productId(ticket.productId())
        .applicationId(ticket.applicationId())
        .entryId(ticket.originalRecordEntryId())
        .sendType(SendType.BULK)
        .build();
    final var entry = emailNotifierService.getRecordEntry(emailRecordEntryDto);

    final var createRecordEntry = CreateEmailRecordEntryDto.resendOf(
        ticket,
        SendType.BULK,
        entry.senderEmail(),
        entry.templateId(),
        entry.templateName(),
        entry.recordEntryFetchStatus().name());
    final var newRecordEntry = emailNotifierService.createRecordEntry(createRecordEntry);
    if (newRecordEntry == null) {
      log.warn("Cannot insert record entry for resend, Enqueue into dead letter topic.");
      deadLetterQueueService.enqueue(ticket.withIncreasedRetryCount(), DlqStepType.STEP1);
      return;
    }
    if (entry.recordEntryFetchStatus() != RecordEntryFetchStatus.SUCCESS) {
      return;
    }
    var getEmailRecords = GetEmailRecordsDto.init(entry.applicationId(), entry.entryId(), entry.publishedAt(), entry.submitClosedAt().plusDays(7));
    var hasNext = true;
    final var includeUndeliveredRecipients = ticket.includeUndeliveredRecipients();
    final var dryRun = ticket.dryRun();
    while (hasNext) {
      final var originalRecords = emailNotifierService.getRecords(getEmailRecords);
      final var recordTickets = originalRecords.stream()
          .filter(record -> checkIfResendingTarget(includeUndeliveredRecipients, record))
          .map(record -> EmailRecordResendTicket.of(record, newRecordEntry.entryId(), dryRun, ticket.submitClosedAt()))
          .toList();

      for (var recordTicket : recordTickets) {
        try {
          bulkResendService.enqueue(recordTicket, DlqStepType.INITIAL);
        } catch (Exception e) {
          log.warn("Cannot insert record for resend. Enqueue into dead letter topic", e);
          deadLetterQueueService.enqueue(recordTicket.withIncreasedRetryCount(), DlqStepType.STEP2);
        }
      }

      hasNext = originalRecords.hasNext();
      getEmailRecords = getEmailRecords.next();
    }
  }

  @KafkaListeners({
      @KafkaListener(
          id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).EMAIL_RECORD_RESEND.getTopic() + '-listener'}",
          topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).EMAIL_RECORD_RESEND.getTopic()}",
          groupId = /* language=SpEL */ "${notifier.listener.record-resend.consumer-group}",
          autoStartup = /* language=SpEL */ "${notifier.listener.record-resend.enabled}",
          containerFactory = "singleListenerFactory"
      ),
      @KafkaListener(
          id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).EMAIL_RECORD_RESEND.getStep1DLQTopic() + '-listener'}",
          topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).EMAIL_RECORD_RESEND.getStep1DLQTopic()}",
          groupId = /* language=SpEL */ "${notifier.listener.record-resend-dlq-step1.consumer-group}",
          autoStartup = /* language=SpEL */ "${notifier.listener.record-resend-dlq-step1.enabled}",
          containerFactory = "singleDlqListenerFactory"
      ),
  })
  public void listenRecordResendStep1(final EmailRecordResendTicket ticket) {
    log.debug("Consumed record resend ticket");
    if (isRetryCountExceeded(ticket.retryCount())) {
      emailNotifierService.updateRecordStatus(
          ticket.withStatus(EmailRecordStatusType.REQUEST_FAILED)
              .withFailedReason(ErrorType.BULK_SEND_RETRY_EXCEEDED_ERROR.getMessage())
              .withAbleToResend(true));
      return;
    }

    final var createRecord = CreateRecordDto.of(ticket);
    final var newRecord = emailNotifierService.createRecord(createRecord);
    if (newRecord == null) {
      log.warn("Cannot insert records for resend. Enqueue into dead letter topic step 1");
      deadLetterQueueService.enqueue(ticket.withIncreasedRetryCount(), DlqStepType.STEP1);
      return;
    }
    listenRecordResendStep2(ticket.withRecordId(newRecord.recordId()));
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).EMAIL_RECORD_RESEND.getStep2DLQTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).EMAIL_RECORD_RESEND.getStep2DLQTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-resend-dlq-step2.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-resend-dlq-step2.enabled}",
      containerFactory = "singleDlqListenerFactory"
  )
  public void listenRecordResendStep2(final EmailRecordResendTicket ticket) {
    log.debug("Consumed record resend step 2 dlq ticket");
    if (isRetryCountExceeded(ticket.retryCount())) {
      emailNotifierService.updateRecordStatus(
          ticket.withStatus(EmailRecordStatusType.REQUEST_FAILED)
              .withFailedReason(ErrorType.BULK_SEND_RETRY_EXCEEDED_ERROR.getMessage())
              .withAbleToResend(true));
      return;
    }

    if (ZonedDateTime.now().isAfter(ticket.submitClosedAt())) {
      emailNotifierService.updateRecordStatus(
          ticket.withStatus(EmailRecordStatusType.REQUEST_FAILED)
              .withFailedReason(ErrorType.BULK_SUBMIT_CLOSED_ERROR.getMessage())
              .withAbleToResend(true));
      return;
    }

    final var sendResult = emailNotifierService.resend(ticket);
    if (sendResult == null) {
      log.warn("Cannot send for resend. Enqueue into dead letter topic step 2.");
      deadLetterQueueService.enqueue(ticket.withIncreasedRetryCount(), DlqStepType.STEP2);
      return;
    }

    listenRecordResendStep3(
        ticket.withStatus(sendResult.status())
            .withFailedReason(sendResult.failedReason())
            .withAbleToResend(sendResult.ableToResend())
            .withAwsMessageId(sendResult.awsMessageId())
    );
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).EMAIL_RECORD_RESEND.getStep3DLQTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RecordTicketTopic).EMAIL_RECORD_RESEND.getStep3DLQTopic()}",
      groupId = /* language=SpEL */ "${notifier.listener.record-resend-dlq-step3.consumer-group}",
      autoStartup = /* language=SpEL */ "${notifier.listener.record-resend-dlq-step3.enabled}",
      containerFactory = "singleDlqListenerFactory"
  )
  public void listenRecordResendStep3(final EmailRecordResendTicket ticket) {
    log.debug("Consumed record resend step 3 dlq ticket");
    if (isRetryCountExceeded(ticket.retryCount())) {
      emailNotifierService.updateRecordStatus(
          ticket.withStatus(EmailRecordStatusType.REQUEST_FAILED)
              .withFailedReason(ErrorType.BULK_SEND_RETRY_EXCEEDED_ERROR.getMessage())
              .withAbleToResend(true));
      return;
    }

    final var updateRecord = emailNotifierService.updateRecordStatus(ticket);
    if (updateRecord == null) {
      log.warn("Cannot update record for resend. Enqueue into dead letter topic step 3.");
      deadLetterQueueService.enqueue(ticket.withIncreasedRetryCount(), DlqStepType.STEP3);
      return;
    }

    if (updateRecord.status() != EmailRecordStatusType.REQUEST_SUBMITTED) {
      log.warn("Still submitting for resend. Enqueue into dead letter topic step 2.");
      deadLetterQueueService.enqueue(ticket.withIncreasedRetryCount(), DlqStepType.STEP2);
    }
  }

  /*
  The REQUEST_SUBMITTING state occurs when a RestClientException is thrown.  This state requires reprocessing via the dead letter queue. */
  private boolean isHandlingByDeadLetter(EmailRecordStatusType status) {
    return status == EmailRecordStatusType.REQUEST_SUBMITTING;
  }

  /*
    REQUEST_SUBMITTING status indicates the message failed to send to CSP.    REQUEST_ACCEPTED status means the message has not been sent to CSP yet or is a scheduled message.   */
  private boolean isDeletableStatus(EmailRecordStatusType status) {
    return status != EmailRecordStatusType.REQUEST_SUBMITTING && status != EmailRecordStatusType.REQUEST_ACCEPTED;
  }

  private boolean isRetryCountExceeded(Long retryCount) {
    return retryCount != null && retryCount > 4;
  }

  private static boolean checkIfResendingTarget(
      final Boolean includeUndeliveredRecipients,
      final EmailRecordResult record
  ) {
    final var status = record.status();
    return (includeUndeliveredRecipients &&
        (status == EmailRecordStatusType.REQUEST_SUBMITTED || status == EmailRecordStatusType.REQUEST_SUBMITTING))
        || (status == EmailRecordStatusType.REQUEST_FAILED && record.ableToResend())
        || status == EmailRecordStatusType.REQUEST_CANCELED;
  }
}