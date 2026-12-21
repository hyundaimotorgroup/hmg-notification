package com.hmg.notification.integration.batch.notification.processor.push;

import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import com.hmg.notification.base.common.dto.push.enumerate.PushScheduledStatusType;
import com.hmg.notification.base.common.ticket.ticket.push.PushScheduleTicket;
import com.hmg.notification.base.common.ticket.topic.RecordTicketTopic;
import com.hmg.notification.base.domain.push.record.PushRecordService;
import com.hmg.notification.base.domain.push.record.model.dto.PushRecordDetailDto;
import com.hmg.notification.base.domain.push.schedule.PushMessageScheduleEntity;
import com.hmg.notification.base.domain.push.schedule.PushScheduleService;
import com.hmg.notification.base.domain.push.schedule.model.dto.PushMessageScheduleDetailDto;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PushScheduledMessageProcessor {

  private final PushRecordService pushRecordService;
  private final PushScheduleService pushScheduleService;
  private final KafkaTemplate<String, Object> kafkaTemplate;

  private static final int ZERO_OFFSET = 0;
  private static final int PAGE_SIZE = 100;

  private static PushMessageScheduleDetailDto toDetailDto(final PushMessageScheduleEntity entity) {
    return PushMessageScheduleDetailDto.builder()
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

  private static PushScheduleTicket toPushScheduledTicket(
      final PushRecordDetailDto recordDetailDto,
      final ZonedDateTime scheduledAt) {
    return PushScheduleTicket.builder()
        .recordId(recordDetailDto.recordId())
        .productId(recordDetailDto.productId())
        .applicationId(recordDetailDto.applicationId())
        .entryId(recordDetailDto.entryId())
        .collectorId(recordDetailDto.collectorId())
        .recordSequence(recordDetailDto.recordSequence())
        .deviceId(recordDetailDto.deviceId())
        .alias(recordDetailDto.alias())
        .requestedAt(recordDetailDto.requestedAt())
        .scheduledAt(scheduledAt)
        .createdAt(recordDetailDto.createdAt())
        .build();
  }

  @Bean
  @StepScope
  public ItemProcessor<PushMessageScheduleEntity, PushMessageScheduleDetailDto> handlePushScheduledMessages() {
    return entity -> {
      try {
        log.info("[PushScheduledMessageProcessor] Processing scheduled PUSH message, entity({})", entity);

        int updateCount = pushScheduleService
            .updatePushScheduledMessageStatus(
                entity.getEntryId(),
                List.of(
                    PushScheduledStatusType.SCHEDULE_WAITING,
                    PushScheduledStatusType.SCHEDULE_CANCELED
                ),
                PushScheduledStatusType.SCHEDULE_PUBLISHING
            );

        if (updateCount == 0) {
          log.warn("[PushScheduledMessageProcessor] Already processed. entity: {}", entity);
          return toDetailDto(entity);
        }

        processRecords(entity);

        pushScheduleService.updatePushScheduledMessageStatus(
            entity.getEntryId(),
            List.of(PushScheduledStatusType.SCHEDULE_PUBLISHING),
            PushScheduledStatusType.SCHEDULE_PUBLISHED);

      } catch (Exception e) {
        log.error(
            "[PushScheduledMessageProcessor] Failed to publish the scheduled entity. entity: {}",
            entity, e
        );
        pushScheduleService.updatePushScheduledMessageStatus(
            entity.getEntryId(),
            List.of(PushScheduledStatusType.SCHEDULE_PUBLISHING),
            PushScheduledStatusType.SCHEDULE_FAILED);
      }

      return toDetailDto(entity);
    };
  }

  /**
   * Iterates over records using zero-offset cursor-based pagination
   * And publishes each record to the Kafka PUSH_SCHEDULE topic.
   * When no more records in REQUEST_ACCEPTED status remain, the loop terminates
   *
   * @param entity the push schedule entity to process
   */
  private void processRecords(final PushMessageScheduleEntity entity) {
    var recordId = new AtomicInteger(0);

    while (true) {
      var records = pushRecordService.getRecordsUsingZeroOffset(
          entity.getEntryId(),
          recordId.get(),
          PushRecordStatusType.REQUEST_ACCEPTED,
          entity.getCreatedAt().minusHours(1),
          entity.getCreatedAt().plusHours(1),
          PageRequest.of(ZERO_OFFSET, PAGE_SIZE)
      );

      if (records.isEmpty()) {
        break;
      }

      records.forEach(pushRecord -> {
        sendScheduledMessage(pushRecord, entity.getScheduledAt());
        recordId.set(pushRecord.recordId());
      });
    }
  }

  private void sendScheduledMessage(
      final PushRecordDetailDto pushRecord,
      final ZonedDateTime scheduledAt) {
    try {
      log.info(
          "[PushScheduledMessageProcessor] Reading scheduled PUSH record. entryId({}), recordId({})",
          pushRecord.entryId(), pushRecord.recordId());

      kafkaTemplate.send(
          RecordTicketTopic.PUSH_SCHEDULE.getTopic(),
          toPushScheduledTicket(pushRecord, scheduledAt)
      );
      log.info(
          "[PushScheduledMessageProcessor] Published scheduled PUSH record. entryId({}), recordId({})",
          pushRecord.entryId(),
          pushRecord.recordId()
      );

    } catch (Exception e) {
      log.error("Failed to enqueue the scheduled ticket to kafka. record: {}", pushRecord, e);
    }
  }

}
