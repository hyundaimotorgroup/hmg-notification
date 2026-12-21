package com.hmg.notification.integration.batch.notification.processor.email;

import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordStatusType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailScheduledStatusType;
import com.hmg.notification.base.common.ticket.ticket.email.EmailScheduleTicket;
import com.hmg.notification.base.common.ticket.topic.RecordTicketTopic;
import com.hmg.notification.base.domain.email.record.EmailRecordService;
import com.hmg.notification.base.domain.email.record.model.dto.EmailRecordDetailDto;
import com.hmg.notification.base.domain.email.schedule.EmailMessageScheduleEntity;
import com.hmg.notification.base.domain.email.schedule.EmailScheduleService;
import com.hmg.notification.base.domain.email.schedule.model.dto.EmailMessageScheduleDetailDto;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EmailScheduledMessageProcessor {

  private final EmailRecordService emailRecordService;
  private final EmailScheduleService emailScheduleService;
  private final KafkaTemplate<String, Object> kafkaTemplate;

  private static final int ZERO_OFFSET = 0;
  private static final int PAGE_SIZE = 100;

  public EmailScheduledMessageProcessor(
      @NonNull final EmailRecordService emailRecordService,
      @NonNull final EmailScheduleService emailScheduleService,
      @NonNull final KafkaTemplate<String, Object> kafkaTemplate) {
    this.emailRecordService = emailRecordService;
    this.emailScheduleService = emailScheduleService;
    this.kafkaTemplate = kafkaTemplate;
  }

  @Bean
  @StepScope
  public ItemProcessor<EmailMessageScheduleEntity, EmailMessageScheduleDetailDto> handleEmailScheduledMessages() {
    return entity -> {
      try {
        log.info("[EmailScheduledMessageProcessor] Processing scheduled EMAIL message. entity({})",
            entity);

        int updateCount = emailScheduleService
            .updateEmailScheduledMessageStatus(entity.getEntryId(),
                List.of(EmailScheduledStatusType.SCHEDULE_WAITING,
                    EmailScheduledStatusType.SCHEDULE_CANCELED),
                EmailScheduledStatusType.SCHEDULE_PUBLISHING);

        if (updateCount == 0) {
          log.warn("[EmailScheduledMessageProcessor] Already processed. entity: {}", entity);
          return toDetailDto(entity);
        }

        processRecords(entity);

        emailScheduleService.updateEmailScheduledMessageStatus(entity.getEntryId(),
            EmailScheduledStatusType.SCHEDULE_PUBLISHING,
            EmailScheduledStatusType.SCHEDULE_PUBLISHED);

      } catch (Exception e) {
        log.error(
            "[EmailScheduledMessageProcessor] Failed to publish the scheduled entity. entity: {}",
            entity, e);
        emailScheduleService.updateEmailScheduledMessageStatus(entity.getEntryId(),
            EmailScheduledStatusType.SCHEDULE_PUBLISHING, EmailScheduledStatusType.SCHEDULE_FAILED);
      }

      return toDetailDto(entity);
    };
  }

  /**
   * Iterates over records using zero-offset cursor-based pagination
   * And publishes each record to the Kafka EMAIL_SCHEDULE topic.
   * When no more records in REQUEST_ACCEPTED status remain, the loop terminates
   *
   * @param entity the email schedule entity to process
   */
  private void processRecords(EmailMessageScheduleEntity entity) {
    AtomicInteger recordId = new AtomicInteger(0);

    while (true) {
      var records = emailRecordService.getRecordsUsingZeroOffset(
          entity.getEntryId(),
          recordId.get(),
          EmailRecordStatusType.REQUEST_ACCEPTED,
          entity.getCreatedAt().minusHours(1),
          entity.getCreatedAt().plusHours(1),
          PageRequest.of(ZERO_OFFSET, PAGE_SIZE));

      if (records.isEmpty()) {
        break;
      }

      records.forEach(emailRecord -> {
        sendScheduledMessage(emailRecord, entity.getScheduledAt());
        recordId.set(emailRecord.recordId());
      });
    }
  }

  private void sendScheduledMessage(
      final EmailRecordDetailDto emailRecord,
      final ZonedDateTime scheduledAt) {
    try {
      log.info("[EmailScheduledMessageProcessor] Reading scheduled EMAIL record. entryId({}), recordId({})",
          emailRecord.entryId(), emailRecord.recordId());

      kafkaTemplate.send(RecordTicketTopic.EMAIL_SCHEDULE.getTopic(), toEmailScheduleTicket(emailRecord, scheduledAt));

      log.info("[EmailScheduledMessageProcessor] Published scheduled EMAIL record. entryId({}), recordId({})",
          emailRecord.entryId(), emailRecord.recordId());
    } catch (Exception e) {
      log.error("Failed to enqueue the scheduled ticket to Kafka. record: {}", emailRecord, e);
    }
  }

  private EmailMessageScheduleDetailDto toDetailDto(final EmailMessageScheduleEntity entity) {
    return EmailMessageScheduleDetailDto.builder()
        .entryId(entity.getEntryId())
        .productId(entity.getProductId())
        .applicationId(entity.getApplicationId())
        .templateId(entity.getTemplateId())
        .status(entity.getStatus())
        .scheduledAt(entity.getScheduledAt())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .build();
  }

  private EmailScheduleTicket toEmailScheduleTicket(final EmailRecordDetailDto recordDetailDto,
      final ZonedDateTime scheduledAt) {
    return EmailScheduleTicket.builder()
        .recordId(recordDetailDto.recordId())
        .productId(recordDetailDto.productId())
        .applicationId(recordDetailDto.applicationId())
        .recordEntryId(recordDetailDto.entryId())
        .collectorId(recordDetailDto.collectorId())
        .recordSequence(recordDetailDto.recordSequence())
        .email(recordDetailDto.toEmail())
        .name(recordDetailDto.toName())
        .requestedAt(recordDetailDto.requestedAt())
        .scheduledAt(scheduledAt)
        .createdAt(recordDetailDto.createdAt())
        .build();
  }
}