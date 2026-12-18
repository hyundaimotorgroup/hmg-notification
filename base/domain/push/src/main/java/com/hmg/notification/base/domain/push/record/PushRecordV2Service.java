package com.hmg.notification.base.domain.push.record;

import static org.springframework.data.util.StreamUtils.zip;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.event.enumerate.EventSubscriptionType;
import com.hmg.notification.base.common.dto.event.model.EventSendResult;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import com.hmg.notification.base.common.dto.push.enumerate.PushTicketProgress;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordResult;
import com.hmg.notification.base.common.dto.push.model.record.ticket.PushRecordTicket;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.PushException;
import com.hmg.notification.base.domain.event.message.model.dto.EventSendDetailDto;
import com.hmg.notification.base.domain.push.record.model.dto.PushRecordDetailDto;
import com.hmg.notification.base.domain.push.record.model.dto.PushRecordEntryDetailDto;
import jakarta.persistence.PersistenceException;
import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class PushRecordV2Service {

  private static final int RECORD_UPDATED_STATUS_DAY = 1;

  private final PushRecordRepository recordRepository;
  private final PushRecordEntryRepository entryRepository;
  private final PushHistorySearchEngine searchEngine;
  private final ApplicationEventPublisher eventPublisher;

  PushRecordV2Service(
      @NonNull final PushRecordRepository recordRepository,
      @NonNull final PushRecordEntryRepository entryRepository,
      @NonNull final PushHistorySearchEngine searchEngine,
      @NonNull final ApplicationEventPublisher eventPublisher) {
    this.recordRepository = recordRepository;
    this.entryRepository = entryRepository;
    this.searchEngine = searchEngine;
    this.eventPublisher = eventPublisher;
  }

  public static EventSendResult toEvent(PushRecordResult record) {
    var recordDetail = EventSendDetailDto.recordStatusChangedOf(
        record.entryId(),
        record.failedReason(),
        record.collectorId(),
        record.recordSequence());

    return EventSendDetailDto.builder()
        .eventType(EventSubscriptionType.getEventSubscriptionType(record.status()))
        .productId(record.productId())
        .applicationId(record.applicationId())
        .notificationType(NotificationType.PUSH)
        .eventTime(getPushEventTime(record))
        .recordDetail(recordDetail)
        .build();
  }

  private static ZonedDateTime getPushEventTime(PushRecordResult record) {
    return switch (record.status()) {
      case PushRecordStatusType.REQUEST_ACCEPTED -> record.requestedAt();
      case PushRecordStatusType.REQUEST_FAILED -> record.failedAt();
      case PushRecordStatusType.REQUEST_SUBMITTED -> record.submittedAt();
      default -> null;
    };
  }

  public PushRecordEntryDetailDto createEntry(
      final UUID productId,
      final UUID applicationId,
      final SendType sendType) {
    try {
      final var entryEntity = PushRecordEntryEntity.builder()
          .productId(productId)
          .applicationId(applicationId)
          .sendType(sendType)
          .build();
      final var insertedEntity = entryRepository.save(entryEntity);

      return insertedEntity.toDetailDto();
    } catch (PersistenceException e) {
      log.debug(
          "Push record entry creation failed; productId: {} applicationId: {} sendType: {}",
          productId,
          applicationId,
          sendType,
          e);
      throw PushException.of(
          "Failed to create push record entry; productId: " + productId + " applicationId: " +
          applicationId + " sendType: " + sendType, ErrorType.PUSH_RECORD_ENTRY_CREATING_ERROR, e);
    }
  }

  @Transactional
  public PushRecordDetailDto insertRecord(PushRecordTicket ticket) {
    try {
      final var entity = PushRecordEntity.of(ticket);

      final var insertedEntities = recordRepository.save(entity);

      final var result = PushRecordEntity.toDetailDto(insertedEntities);
      eventPublisher.publishEvent(toEvent(result));

      return result;
    } catch (PersistenceException e) {
      log.debug("Push record insertion failed; insertPushRecord: {}", ticket, e);
      throw PushException.of(
          "Failed to insert push record; " + ticket,
          ErrorType.PUSH_RECORD_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public List<PushRecordDetailDto> insertRecord(List<PushRecordTicket> tickets) {
    try {
      final var entities = Streams.of(tickets).map(PushRecordEntity::of).toList();

      final var insertedEntities = recordRepository.saveAll(entities);

      return insertedEntities.stream()
          .map(PushRecordEntity::toDetailDto)
          .peek(record -> eventPublisher.publishEvent(toEvent(record)))
          .toList();
    } catch (PersistenceException e) {
      log.debug("Push record insertion failed; insertPushRecords: {}", tickets, e);
      throw PushException.of(
          "Failed to insert push records; " + tickets,
          ErrorType.PUSH_RECORDS_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public PushRecordDetailDto updateRecord(final PushRecordTicket ticket) {
    try {
      final var recordSearchEntity = PushRecordSearchEntity.of(ticket);

      final var entity = PushRecordEntity.of(ticket);
      if (ticket.progress() == PushTicketProgress.SENT) {
        final var searchEngineResult = searchEngine.insert(recordSearchEntity);

        if (searchEngineResult != null) {
          entity.setFailedReason(searchEngineResult.reason());
          entity.setFailedAt(ZonedDateTime.now());
        }
      }

      final var updatedEntity = recordRepository.save(entity);

      final var result = PushRecordEntity.toDetailDto(updatedEntity);
      eventPublisher.publishEvent(toEvent(result));

      return result;
    } catch (IOException|PersistenceException e) {
      throw PushException.of(
          "Failed to insert history; " + ticket,
          ErrorType.PUSH_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public List<PushRecordDetailDto> updateRecord(final List<PushRecordTicket> tickets) {
    try {
      var entities = Streams.of(tickets).map(PushRecordEntity::of).toList();

      if (Streams.of(tickets).allMatch(ticket -> ticket.progress() == PushTicketProgress.SENT)) {
        final var recordSearchEntities = Streams.of(tickets)
            .map(PushRecordSearchEntity::of)
            .toList();
        final var searchEngineResults = searchEngine.insertAll(recordSearchEntities);

        entities = zip(
            Streams.of(entities), Streams.of(searchEngineResults), (entity, result) -> {
              if (result.error() != null) {
                entity.setFailedReason(result.error().reason());
                entity.setFailedAt(ZonedDateTime.now());
              }
              return entity;
            }).toList();
      }

      final var updatedEntities = recordRepository.saveAll(entities);

      return Streams.of(updatedEntities)
          .map(PushRecordEntity::toDetailDto)
          .peek(record -> eventPublisher.publishEvent(toEvent(record)))
          .toList();
    } catch (IOException|PersistenceException e) {
      throw PushException.of(
          "Failed to insert history; " + tickets,
          ErrorType.PUSH_RECORD_STATUS_UPDATING_ERROR,
          e);
    }
  }

}
