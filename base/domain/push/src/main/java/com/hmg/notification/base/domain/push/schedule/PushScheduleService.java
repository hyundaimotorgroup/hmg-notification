package com.hmg.notification.base.domain.push.schedule;


import com.hmg.notification.base.common.dto.push.enumerate.PushScheduledStatusType;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.PushException;
import com.hmg.notification.base.domain.push.schedule.model.dto.CreatePushMessageScheduleDto;
import com.hmg.notification.base.domain.push.schedule.model.dto.PushMessageScheduleDetailDto;
import jakarta.persistence.PersistenceException;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PushScheduleService {

  private final PushMessageScheduleRepository pushMessageScheduleRepository;

  public static PushMessageScheduleEntity toPushMessageScheduleEntity(
      final CreatePushMessageScheduleDto createDto
  ) {
    return PushMessageScheduleEntity.builder()
        .entryId(createDto.entryId())
        .productId(createDto.productId())
        .applicationId(createDto.applicationId())
        .templateId(createDto.templateId())
        .scheduledAt(createDto.scheduledAt())
        .status(createDto.status())
        .build();
  }

  public static PushMessageScheduleDetailDto toPushMessageScheduleDetailDto(
      final PushMessageScheduleEntity entity
  ) {
    return PushMessageScheduleDetailDto.builder()
        .entryId(entity.getEntryId())
        .productId(entity.getProductId())
        .applicationId(entity.getApplicationId())
        .templateId(entity.getTemplateId())
        .scheduledAt(entity.getScheduledAt())
        .status(entity.getStatus())
        .build();
  }

  @Transactional
  public int updatePushScheduledMessageStatus(
      final UUID entryId,
      final List<PushScheduledStatusType> beforeStatus,
      final PushScheduledStatusType afterStatus
  ) {
    return pushMessageScheduleRepository.updateStatusByEntryId(entryId, beforeStatus, afterStatus);
  }

  @Transactional
  public List<PushMessageScheduleDetailDto> createPushScheduleMessages(
      final List<CreatePushMessageScheduleDto> createPushMessageSchedules) {
    try {
      var entities = createPushMessageSchedules.stream()
          .map(PushScheduleService::toPushMessageScheduleEntity)
          .toList();

      var insertedEntities = pushMessageScheduleRepository.saveAll(entities);

      return insertedEntities.stream()
          .map(PushScheduleService::toPushMessageScheduleDetailDto)
          .toList();
    } catch (PersistenceException e) {
      log.debug("Push scheduled messages creation failed; entries: {}", createPushMessageSchedules, e);
      throw PushException.of(
          "Failed to create push scheduled messages; " + createPushMessageSchedules,
          ErrorType.PUSH_RECORD_ENTRY_SCHEDULES_CREATING_ERROR,
          e);
    }
  }
}
