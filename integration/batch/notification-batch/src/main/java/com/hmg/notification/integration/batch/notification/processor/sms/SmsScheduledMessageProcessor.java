package com.hmg.notification.integration.batch.notification.processor.sms;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsScheduledStatusType;
import com.hmg.notification.base.common.ticket.ticket.sms.SmsScheduleTicket;
import com.hmg.notification.base.common.ticket.topic.RecordTicketTopic;
import com.hmg.notification.base.domain.sms.record.SmsRecordService;
import com.hmg.notification.base.domain.sms.record.model.dto.SmsRecordDetailDto;
import com.hmg.notification.base.domain.sms.schedule.SmsMessageScheduleEntity;
import com.hmg.notification.base.domain.sms.schedule.SmsScheduleService;
import com.hmg.notification.base.domain.sms.schedule.model.dto.SmsMessageScheduleDetailDto;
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
public class SmsScheduledMessageProcessor {

  private final SmsRecordService smsRecordService;
  private final SmsScheduleService smsScheduleService;
  private final KafkaTemplate<String, Object> kafkaTemplate;

  private static final int ZERO_OFFSET = 0;
  private static final int PAGE_SIZE = 100;

  public SmsScheduledMessageProcessor(
      @NonNull final SmsRecordService smsRecordService,
      @NonNull final SmsScheduleService smsScheduleService,
      @NonNull final KafkaTemplate<String, Object> kafkaTemplate) {
    this.smsRecordService = smsRecordService;
    this.smsScheduleService = smsScheduleService;
    this.kafkaTemplate = kafkaTemplate;
  }

  @Bean
  @StepScope
  public ItemProcessor<SmsMessageScheduleEntity, SmsMessageScheduleDetailDto> handleScheduledMessages() {
    return entity -> {
      try {
        log.info("[SmsScheduledMessageProcessor] Processing scheduled SMS message. entity({})",
            entity);

        int updateCount = smsScheduleService.updateSmsScheduledMessageStatus(
            entity.getEntryId(),
            List.of(SmsScheduledStatusType.SCHEDULE_WAITING,
                SmsScheduledStatusType.SCHEDULE_CANCELED),
            SmsScheduledStatusType.SCHEDULE_PUBLISHING
        );

        if (updateCount == 0) {
          log.warn("[SmsScheduledMessageProcessor] Already processed. entity: {}", entity);
          return toDetailDto(entity);
        }

        processRecords(entity);

        smsScheduleService.updateSmsScheduledMessageStatus(entity.getEntryId(),
            SmsScheduledStatusType.SCHEDULE_PUBLISHING, SmsScheduledStatusType.SCHEDULE_PUBLISHED);

      } catch (Exception e) {
        log.error(
            "[SmsScheduledMessageProcessor] Failed to publish the scheduled entity. entity: {}",
            entity, e);
        smsScheduleService.updateSmsScheduledMessageStatus(entity.getEntryId(),
            SmsScheduledStatusType.SCHEDULE_PUBLISHING, SmsScheduledStatusType.SCHEDULE_FAILED);
      }

      return toDetailDto(entity);
    };
  }

  /**
   * Iterates over records using zero-offset cursor-based pagination
   * And publishes each record to the Kafka SMS_SCHEDULE topic.
   * When no more records in REQUEST_ACCEPTED status remain, the loop terminates
   *
   * @param entity the sms schedule entity to process
   */
  private void processRecords(SmsMessageScheduleEntity entity) {
    AtomicInteger recordId = new AtomicInteger(0);

    while (true) {
      var records = smsRecordService.getRecordsUsingZeroOffset(
          entity.getEntryId(),
          recordId.get(),
          SmsRecordStatusType.REQUEST_ACCEPTED,
          entity.getCreatedAt().minusDays(1),
          entity.getCreatedAt().plusDays(1),
          PageRequest.of(ZERO_OFFSET, PAGE_SIZE));

      if (records.isEmpty()) {
        break;
      }

      records.forEach(smsRecord -> {
        sendScheduledMessage(smsRecord, entity.getScheduledAt());

        recordId.set(smsRecord.recordId());
      });
    }
  }

  private void sendScheduledMessage(
      final SmsRecordDetailDto smsRecord,
      final ZonedDateTime scheduledAt) {
    try {
      log.info("[SmsScheduledMessageProcessor] Reading scheduled SMS record. entryId({}), recordId({})",
          smsRecord.entryId(), smsRecord.recordId());

      kafkaTemplate.send(RecordTicketTopic.SMS_SCHEDULE.getTopic(), toSmsScheduleTicket(smsRecord, scheduledAt));

      log.info("[SmsScheduledMessageProcessor] Published scheduled SMS record. entryId({}), recordId({})",
          smsRecord.entryId(), smsRecord.recordId());
    } catch (Exception e) {
      log.error("Failed to enqueue the scheduled ticket to Kafka. record: {}", smsRecord,
          e);
    }
  }


  private SmsMessageScheduleDetailDto toDetailDto(final SmsMessageScheduleEntity entity) {
    return SmsMessageScheduleDetailDto.builder()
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

  private SmsScheduleTicket toSmsScheduleTicket(final SmsRecordDetailDto recordDetailDto,
      final ZonedDateTime scheduledAt) {
    return SmsScheduleTicket.builder()
        .recordId(recordDetailDto.recordId())
        .productId(recordDetailDto.productId())
        .applicationId(recordDetailDto.applicationId())
        .recordEntryId(recordDetailDto.entryId())
        .recordNumber(recordDetailDto.recordId())
        .billingKey(recordDetailDto.billingKey())
        .collectorId(recordDetailDto.collectorId())
        .recordSequence(recordDetailDto.recordSequence())
        .receiverNumber(recordDetailDto.recipientNumber())
        .requestedAt(recordDetailDto.requestedAt())
        .createdAt(recordDetailDto.createdAt())
        .scheduledAt(scheduledAt)
        .build();
  }
}
