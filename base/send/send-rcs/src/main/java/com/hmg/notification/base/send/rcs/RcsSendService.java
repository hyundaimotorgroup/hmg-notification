package com.hmg.notification.base.send.rcs;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsRecordStatusType;
import com.hmg.notification.base.common.dto.rcs.model.record.RcsRecordEntryResult;
import com.hmg.notification.base.common.dto.rcs.model.record.RcsRecordResult;
import com.hmg.notification.base.common.dto.rcs.model.record.crud.CreateRcsRecordEntry;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent;
import com.hmg.notification.base.common.error.CommonNotificationException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.RcsException;
import com.hmg.notification.base.common.ticket.topic.RcsWebhookTicketTopic;
import com.hmg.notification.base.common.utils.PhoneUtils;
import com.hmg.notification.base.common.utils.TemplateContentRenderUtils;
import com.hmg.notification.base.domain.rcs.record.RcsRecordService;
import com.hmg.notification.base.domain.rcs.template.RcsTemplateService;
import com.hmg.notification.base.domain.rcs.template.model.dto.RcsTemplateDetailDto;
import com.hmg.notification.base.send.rcs.model.CreateRcsRecordDto;
import com.hmg.notification.base.send.rcs.model.CreateRcsRecordEntryDto;
import com.hmg.notification.base.send.rcs.model.communication.RcsRecipientDto;
import com.hmg.notification.base.send.rcs.model.communication.RcsSendContext;
import com.hmg.notification.base.send.rcs.model.communication.RcsSingleSendResult;
import com.hmg.notification.base.send.rcs.model.ticket.RcsBulkTicketDto;
import com.hmg.notification.base.send.rcs.model.ticket.RcsTicketDto;
import com.hmg.notification.infra.datasource.redis.IdempotencyRepository;
import com.hmg.notification.modules.csp.infobip.InfobipApiClient;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class RcsSendService {

  private final RcsRecordService recordService;
  private final RcsTemplateService rcsTemplateService;
  private final InfobipApiClient infobipApiClient;
  private final KafkaTemplate<String, Object> kafkaTemplate;
  private final IdempotencyRepository idempotencyRepository;

  public RcsSingleSendResult sendSingleMessage(
      final RcsSendContext context,
      final RcsRecipientDto recipient) {
    final var rcsTemplate = rcsTemplateService.getTemplate(context.application().productId(), context.templateId());

    if (!idempotencyRepository.tryAcquire(ApplicationType.RCS, context.application().productId(), recipient.idempotencyKey())) {
      throw CommonNotificationException.of(ErrorType.IDEMPOTENCY_DUPLICATE_REQUEST);
    }

    final var recordEntry = createRecordEntry(CreateRcsRecordEntryDto.ofSingle(context.application(), rcsTemplate, context.trackingKey()));

    var savedRecord = createRecord(
        CreateRcsRecordDto.of(
            context.application(), rcsTemplate, recordEntry, 1L, recipient.recipientNumber(),
            context.trackingKey(), recipient.idempotencyKey(), recipient.parameters()));

    if (savedRecord.status() != RcsRecordStatusType.REQUEST_ACCEPTED) {
      return new RcsSingleSendResult(
          recordEntry.entryId(),
          savedRecord.globalUniqueId(),
          savedRecord.status());
    }

    return sendKafkaAndBuildResult(savedRecord, recordEntry, context, rcsTemplate, recipient);
  }

  public void send(final RcsBulkTicketDto bulkTicket) {
    for (final var ticket : bulkTicket.tickets()) {
      try {
        final var rcsRecord = recordService.updateRecordStatusAsRequestSubmitting(ticket.recordId());

        final var content = TemplateContentRenderUtils.render(bulkTicket.rcsContent(), ticket.parameters(), RcsContent.class);

        final var result = infobipApiClient.sendRcsMessage(
            bulkTicket.credentialKey(),
            bulkTicket.sender(),
            content,
            ticket.recipientNumber());

        log.info("Sent RCS message via Infobip API. result: {}", result);

        if (result.status() == RcsRecordStatusType.REQUEST_SUBMITTED) {
          recordService.updateRecordStatusAsRequestSubmitted(
              rcsRecord.recordId(),
              result.bulkId(),
              result.vendorMessageId(),
              result.vendorResultCode(),
              result.vendorResultStatus());
        } else {
          var failedRecord = recordService.updateRecordStatusAsRequestFailed(rcsRecord.recordId(), result.description());

          kafkaTemplate.send(RcsWebhookTicketTopic.RCS_DELIVERY_REPORT_WEBHOOK_TOPIC.getTopic(), failedRecord);
        }
      } catch (final RcsException e) {
        log.error("Failed to send RCS message. RcsException. ticket: {}", ticket, e);
        recordService.updateRecordStatusAsRequestFailed(ticket.recordId(), e.getDescription());
      } catch (final Exception e) {
        log.error("Failed to send RCS message. ticket: {}", ticket, e);
        recordService.updateRecordStatusAsRequestFailed(ticket.recordId(), e.getMessage());
      }
    }
  }

  private RcsSingleSendResult sendKafkaAndBuildResult(
      RcsRecordResult savedRecord,
      final RcsRecordEntryResult recordEntry,
      final RcsSendContext context,
      final RcsTemplateDetailDto rcsTemplate,
      final RcsRecipientDto recipient) {
    final var ticket = RcsTicketDto.initialize(savedRecord, recipient.parameters());
    final var bulkTicket = RcsBulkTicketDto.initializeSingleSendTicket(
        context.application(), rcsTemplate, context.trackingKey(), recordEntry.entryId(), List.of(ticket));

    try {
      sendKafka(bulkTicket);
    } catch (Exception e) {
      log.error("Failed to send RCS message to Kafka for single send. entryId:{}", recordEntry.entryId(), e);
      savedRecord = updateRecordStatusAsRequestFailed(ticket.recordId(), e.getMessage());
    }

    return new RcsSingleSendResult(
        recordEntry.entryId(),
        savedRecord.globalUniqueId(),
        savedRecord.status());
  }

  private RcsRecordEntryResult createRecordEntry(final CreateRcsRecordEntry createRcsRecordEntry) {
    return recordService.createRecordEntry(createRcsRecordEntry);
  }

  private RcsRecordResult createRecord(final CreateRcsRecordDto createRcsRecord) {
    try {
      final var e164 = PhoneUtils.formatToE164(createRcsRecord.recipientNumber());

      return recordService.createRecord(
          createRcsRecord.toBuilder()
              .recipientNumber(e164.getRight())
              .countryCode(e164.getLeft())
              .build());
    } catch (CommonNotificationException e) {
      final var savedRecord = recordService.createRecord(createRcsRecord);
      return recordService.updateRecordStatusAsRequestFailed(savedRecord.recordId(), e.getMessage());
    }
  }

  private RcsRecordResult updateRecordStatusAsRequestFailed(final Long recordId, final String description) {
    return recordService.updateRecordStatusAsRequestFailed(recordId, description);
  }

  private void sendKafka(final RcsBulkTicketDto bulkTicket) {
    final var future = kafkaTemplate.send(bulkTicket.getTopic(), bulkTicket);

    future.thenAccept(result -> log.info(
            "Published RCS send request to Kafka. ticket:{}",
            bulkTicket))
        .exceptionally(ex -> {
          log.error(
              "Failed to publish RCS send request to Kafka. entryId:{}",
              bulkTicket.entryId(),
              ex);
          throw RcsException.of(
              ErrorType.RCS_SEND_REQUEST_TICKET_ERROR,
              ex);
        }).join();
  }
}