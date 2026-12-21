package com.hmg.notification.base.send.whatsapp;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.admin.model.applications.whatsapp.WhatsAppApplication;
import com.hmg.notification.base.common.dto.admin.model.applications.whatsapp.WhatsAppApplicationResult;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import com.hmg.notification.base.common.dto.whatsapp.model.record.WhatsAppRecordEntryResult;
import com.hmg.notification.base.common.dto.whatsapp.model.record.WhatsAppRecordResult;
import com.hmg.notification.base.common.dto.whatsapp.model.template.WhatsAppTemplatePayload;
import com.hmg.notification.base.common.error.CommonNotificationException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.WhatsAppException;
import com.hmg.notification.base.common.ticket.topic.WhatsAppSendTicketTopic;
import com.hmg.notification.base.common.ticket.topic.WhatsAppTicketTopic;
import com.hmg.notification.base.common.utils.PhoneUtils;
import com.hmg.notification.base.domain.whatsapp.record.WhatsAppRecordService;
import com.hmg.notification.base.domain.whatsapp.schedule.WhatsAppScheduleService;
import com.hmg.notification.base.domain.whatsapp.template.WhatsAppTemplateService;
import com.hmg.notification.base.send.whatsapp.model.communication.CreateWhatsAppRecordDto;
import com.hmg.notification.base.send.whatsapp.model.communication.CreateWhatsAppRecordEntryDto;
import com.hmg.notification.base.send.whatsapp.model.communication.WhatsAppBulkSendMessageResult;
import com.hmg.notification.base.send.whatsapp.model.communication.WhatsAppBulkSendSchedule;
import com.hmg.notification.base.send.whatsapp.model.communication.WhatsAppMessageScheduleDto;
import com.hmg.notification.base.send.whatsapp.model.communication.WhatsAppRecipientDto;
import com.hmg.notification.base.send.whatsapp.model.communication.WhatsAppSendContext;
import com.hmg.notification.base.send.whatsapp.model.communication.WhatsAppSingleSendResult;
import com.hmg.notification.base.send.whatsapp.model.ticket.WhatsAppBulkTicketDto;
import com.hmg.notification.base.send.whatsapp.model.ticket.WhatsAppTicketDto;
import com.hmg.notification.infra.datasource.redis.IdempotencyRepository;
import com.hmg.notification.modules.csp.infobip.InfobipApiClient;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class WhatsAppSendService {

  private final GlobalUniqueIdGeneratorService globalUniqueIdGeneratorService;
  private final WhatsAppRecordService recordService;
  private final WhatsAppScheduleService scheduleService;
  private final WhatsAppTemplateService templateService;
  private final InfobipApiClient infobipApiClient;
  private final KafkaTemplate<String, Object> kafkaTemplate;
  private final IdempotencyRepository idempotencyRepository;

  public WhatsAppSingleSendResult sendSingleMessage(
      final WhatsAppSendContext context,
      final WhatsAppRecipientDto recipient) {
    final var whatsAppTemplate = templateService.getTemplate(context.application().productId(), context.application().applicationId(), context.templateId(), context.language());

    if (!idempotencyRepository.tryAcquire(ApplicationType.WHATSAPP, context.application().productId(), recipient.idempotencyKey())) {
      throw CommonNotificationException.of(ErrorType.IDEMPOTENCY_DUPLICATE_REQUEST);
    }

    final var recordEntry = recordService.createRecordEntry(CreateWhatsAppRecordEntryDto.ofSingle(context.application(), whatsAppTemplate, context.trackingKey()));

    var savedRecord = createRecord(
        CreateWhatsAppRecordDto.of(SendType.SINGLE, context.application(), whatsAppTemplate, recordEntry, recipient.recipientNumber(), recipient.idempotencyKey(), recipient.parameter()));

    if (savedRecord.status() != WhatsAppRecordStatusType.REQUEST_ACCEPTED) {
      return new WhatsAppSingleSendResult(
          recordEntry.entryId(),
          savedRecord.globalUniqueId(),
          savedRecord.status());
    }

    final var ticket = WhatsAppTicketDto.initialize(savedRecord, recipient.parameter());
    final var bulkTicket = WhatsAppBulkTicketDto.initializeSingleSendTicket(
        context.application(), whatsAppTemplate, context.trackingKey(), recordEntry.entryId(), List.of(ticket));

    try {
      sendKafka(bulkTicket);
    } catch (Exception e) {
      log.error("Failed to send Kafka message for single send. entryId:{}", recordEntry.entryId(), e);

      savedRecord = recordService.updateRecordStatusAsRequestFailed(ticket.recordId(), e.getMessage());
    }

    return new WhatsAppSingleSendResult(recordEntry.entryId(), savedRecord.globalUniqueId(), savedRecord.status());
  }

  public WhatsAppBulkSendMessageResult sendBulkInitialMessage(
      final WhatsAppSendContext context,
      final WhatsAppBulkSendSchedule schedule,
      final List<WhatsAppRecipientDto> recipients) {
    final var whatsAppTemplate = templateService.getTemplate(context.application().productId(), context.application().applicationId(), context.templateId(), context.language());

    final var recordEntry = recordService.createRecordEntry(
        CreateWhatsAppRecordEntryDto.ofBulk(context.application(), whatsAppTemplate, context.trackingKey(), schedule.requestClosedAt(), schedule.submitClosedAt(), schedule.scheduledAt()));

    final var tickets = createRecordsForRecipients(context.application(), whatsAppTemplate, recordEntry, recipients);

    if (schedule.scheduledAt() != null) {
      scheduleService.createWhatsAppScheduleMessage(WhatsAppMessageScheduleDto.of(recordEntry));
      return new WhatsAppBulkSendMessageResult(recordEntry.entryId(), whatsAppTemplate.entryId(), tickets);
    }

    return sendKafkaAndBuildResult(context.application(), whatsAppTemplate, recordEntry, tickets);
  }

  public WhatsAppBulkSendMessageResult sendBulkContinuousMessage(
      final WhatsAppApplicationResult application,
      final UUID recordEntryId,
      final List<WhatsAppRecipientDto> recipients) {
    final var recordEntry = recordService.getRecordEntry(recordEntryId);
    final var whatsAppTemplate = templateService.getTemplate(application.productId(), application.applicationId(), recordEntry.templateId(), recordEntry.language());

    final var tickets = createRecordsForRecipients(application, whatsAppTemplate, recordEntry, recipients);

    if (ZonedDateTime.now().isAfter(recordEntry.requestClosedAt())) {
      final var canceledTickets = tickets.stream().map(ticket -> {
        recordService.updateRecordStatusAsRequestCanceled(ticket.recordId());
        return ticket.toBuilder().status(WhatsAppRecordStatusType.REQUEST_CANCELED).build();
      }).toList();

      return new WhatsAppBulkSendMessageResult(recordEntry.entryId(), whatsAppTemplate.entryId(), canceledTickets);
    }

    if (recordEntry.scheduledAt() != null) {
      return new WhatsAppBulkSendMessageResult(recordEntry.entryId(), whatsAppTemplate.entryId(), tickets);
    }

    return sendKafkaAndBuildResult(application, whatsAppTemplate, recordEntry, tickets);
  }

  public void send(final WhatsAppBulkTicketDto bulkTicket) {
    for (final var ticket : bulkTicket.tickets()) {
      final var whatsAppRecord = recordService.updateRecordStatusAsRequestSubmitting(ticket.recordId());

      try {
        final var result = infobipApiClient.sendWhatsAppMessage(
            bulkTicket.credentialKey(),
            bulkTicket.templateName(),
            bulkTicket.senderNumber(),
            ticket.recipientNumber(),
            ticket.parameter(),
            bulkTicket.language()
        );
        log.debug("Send infobip WhatsApp API result: {}", result);

        if (result.status() == WhatsAppRecordStatusType.REQUEST_SUBMITTED) {
          recordService.updateRecordStatusAsRequestSubmitted(
              whatsAppRecord.recordId(),
              result.bulkId(),
              result.vendorMessageId(),
              result.vendorResultCode(),
              result.vendorResultStatus());
        } else {
          final var failedRecord = recordService.updateRecordStatusAsRequestFailed(whatsAppRecord.recordId(), result.description());

          kafkaTemplate.send(WhatsAppTicketTopic.WHATSAPP_DELIVERY_REPORT_WEBHOOK_TOPIC.getTopic(), failedRecord);
        }
      } catch (final Exception e) {
        log.error("Sending WhatsApp message is Failed. ticket: {}", ticket, e);
        recordService.updateRecordStatusAsRequestFailed(whatsAppRecord.recordId(), e.getMessage());
      }
    }
  }

  private List<WhatsAppTicketDto> createRecordsForRecipients(
      final WhatsAppApplication application,
      final WhatsAppTemplatePayload whatsAppTemplate,
      final WhatsAppRecordEntryResult recordEntry,
      final List<WhatsAppRecipientDto> recipients) {
    return recipients.stream()
        .filter(recipient -> {
          if (!idempotencyRepository.tryAcquire(ApplicationType.WHATSAPP, recordEntry.productId(), recipient.idempotencyKey())) {
            log.warn("Skipping duplicate bulk WhatsApp recipient. productId:{}, idempotencyKey:{}", recordEntry.productId(), recipient.idempotencyKey());
            return false;
          }
          return true;
        })
        .map(recipient -> {
          final var savedRecord = createRecord(
              CreateWhatsAppRecordDto.of(
                  SendType.BULK, application, whatsAppTemplate, recordEntry, recipient.recipientNumber(), recipient.idempotencyKey(), recipient.parameter())
          );
          return WhatsAppTicketDto.initialize(savedRecord, recipient.parameter());
        })
        .toList();
  }

  private WhatsAppBulkSendMessageResult sendKafkaAndBuildResult(
      final WhatsAppApplicationResult application,
      final WhatsAppTemplatePayload whatsAppTemplate,
      final WhatsAppRecordEntryResult recordEntry,
      final List<WhatsAppTicketDto> tickets) {
    final var bulkTicket = WhatsAppBulkTicketDto.initializeBulkSendTicket(application, whatsAppTemplate, recordEntry, tickets);
    List<WhatsAppTicketDto> resultTickets = tickets;

    try {
      sendKafka(bulkTicket);
    } catch (Exception e) {
      log.error("Failed to send Kafka WhatsApp message for bulk send. entryId:{}", recordEntry.entryId(), e);
      resultTickets = tickets.stream().map(t -> {
        recordService.updateRecordStatusAsRequestFailed(t.recordId(), e.getMessage());
        return t.toBuilder().status(WhatsAppRecordStatusType.REQUEST_FAILED).build();
      }).toList();
    }

    return new WhatsAppBulkSendMessageResult(recordEntry.entryId(), whatsAppTemplate.entryId(), resultTickets);
  }

  private WhatsAppRecordResult createRecord(final CreateWhatsAppRecordDto createWhatsAppRecord) {
    final var globalUniqueId = createWhatsAppRecord.sendType() == SendType.BULK ?
        globalUniqueIdGeneratorService.getAndIncreaseGlobalUniqueId(NotificationType.WHATSAPP, createWhatsAppRecord.entryId()) : 1L;

    try {
      final var e164 = PhoneUtils.formatToE164(createWhatsAppRecord.recipientNumber());

      return recordService.createRecord(
          createWhatsAppRecord
              .withGlobalUniqueId(globalUniqueId)
              .withCountryCode(e164.getLeft())
      );
    } catch (CommonNotificationException e) {
      final var whatsAppRecord = recordService.createRecord(createWhatsAppRecord.withGlobalUniqueId(globalUniqueId));

      return recordService.updateRecordStatusAsRequestFailed(whatsAppRecord.recordId(), e.getMessage());
    }
  }

  private void sendKafka(final WhatsAppBulkTicketDto bulkTicket) {
    final var future = kafkaTemplate.send(
        WhatsAppSendTicketTopic.WHATSAPP_SEND_REQUEST.getTopic(),
        bulkTicket);

    future.thenAccept(result -> log.debug(
            "Published kafka message. WhatsApp send request. ticket:{}",
            bulkTicket))
        .exceptionally(ex -> {
          log.error(
              "Failed to publish Kafka message. WhatsApp send request ticket; entryId:{}, exception: {}",
              bulkTicket.entryId(),
              ex.getMessage());
          throw WhatsAppException.of(
              ErrorType.WHATSAPP_SEND_REQUEST_TICKET_ERROR,
              ex);
        }).join();
  }
}