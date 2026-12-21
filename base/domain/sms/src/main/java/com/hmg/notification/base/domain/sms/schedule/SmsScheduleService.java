package com.hmg.notification.base.domain.sms.schedule;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsScheduledStatusType;
import com.hmg.notification.base.domain.sms.schedule.model.dto.CreateSmsMessageScheduleDto;
import com.hmg.notification.base.domain.sms.schedule.model.dto.SmsMessageScheduleDetailDto;
import jakarta.persistence.PersistenceException;
import java.util.List;
import java.util.UUID;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class SmsScheduleService {

  private final SmsMessageScheduleRepository smsMessageScheduleRepository;

  public SmsScheduleService(
      @NonNull final SmsMessageScheduleRepository smsMessageScheduleRepository) {
    this.smsMessageScheduleRepository = smsMessageScheduleRepository;
  }

  public static SmsMessageScheduleDetailDto toSmsMessageScheduleDetailDto(SmsMessageScheduleEntity entity) {
    return SmsMessageScheduleDetailDto.builder()
        .entryId(entity.getEntryId())
        .productId(entity.getProductId())
        .applicationId(entity.getApplicationId())
        .templateId(entity.getTemplateId())
        .scheduledAt(entity.getScheduledAt())
        .status(entity.getStatus())
        .build();
  }

  public static SmsMessageScheduleEntity toSmsMessageScheduleEntity(CreateSmsMessageScheduleDto createDto) {
    return SmsMessageScheduleEntity.builder()
        .entryId(createDto.entryId())
        .productId(createDto.productId())
        .applicationId(createDto.applicationId())
        .templateId(createDto.templateId())
        .scheduledAt(createDto.scheduledAt())
        .status(createDto.status())
        .build();
  }

  @Transactional
  public List<SmsMessageScheduleDetailDto> createSmsScheduledMessages(final List<CreateSmsMessageScheduleDto> createSmsMessageScheduleDtoList) {
    try {
      var insertedEntities = smsMessageScheduleRepository.saveAll(createSmsMessageScheduleDtoList.stream()
          .map(SmsScheduleService::toSmsMessageScheduleEntity)
          .toList());

      return insertedEntities.stream()
          .map(SmsScheduleService::toSmsMessageScheduleDetailDto)
          .toList();
    } catch (PersistenceException e) {
      log.debug("Sms scheduled messages creation failed; entries: {}", createSmsMessageScheduleDtoList, e);

      return null;
    }
  }

  @Transactional
  public int updateSmsScheduledMessageStatus(
      final UUID entryId,
      final SmsScheduledStatusType beforeStatus,
      final SmsScheduledStatusType afterStatus
  ) {
    return smsMessageScheduleRepository.updateStatusByEntryId(entryId, beforeStatus, afterStatus);
  }

  @Transactional
  public int updateSmsScheduledMessageStatus(
      final UUID entryId,
      final List<SmsScheduledStatusType> beforeStatus,
      final SmsScheduledStatusType afterStatus
  ) {
    return smsMessageScheduleRepository.updateStatusByEntryId(entryId, beforeStatus, afterStatus);
  }
}
