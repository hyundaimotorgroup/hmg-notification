package com.hmg.notification.base.domain.email.schedule;

import com.hmg.notification.base.common.dto.email.enumerate.EmailScheduledStatusType;
import com.hmg.notification.base.common.error.EmailException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.domain.email.schedule.model.dto.CreateEmailMessageScheduleDto;
import com.hmg.notification.base.domain.email.schedule.model.dto.EmailMessageScheduleDetailDto;
import jakarta.persistence.PersistenceException;
import java.util.List;
import java.util.UUID;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class EmailScheduleService {

  private final EmailMessageScheduleRepository emailMessageScheduleRepository;

  public EmailScheduleService(
      @NonNull final EmailMessageScheduleRepository emailMessageScheduleRepository) {
    this.emailMessageScheduleRepository = emailMessageScheduleRepository;
  }

  public static EmailMessageScheduleDetailDto toEmailMessageScheduleDetailDto(EmailMessageScheduleEntity entity) {
    return EmailMessageScheduleDetailDto.builder()
        .entryId(entity.getEntryId())
        .productId(entity.getProductId())
        .applicationId(entity.getApplicationId())
        .templateId(entity.getTemplateId())
        .scheduledAt(entity.getScheduledAt())
        .status(entity.getStatus())
        .build();
  }

  public static EmailMessageScheduleEntity toEmailMessageScheduleEntity(CreateEmailMessageScheduleDto createDto) {
    return EmailMessageScheduleEntity.builder()
        .entryId(createDto.entryId())
        .productId(createDto.productId())
        .applicationId(createDto.applicationId())
        .templateId(createDto.templateId())
        .scheduledAt(createDto.scheduledAt())
        .status(createDto.status())
        .build();
  }

  @Transactional
  public List<EmailMessageScheduleDetailDto> createEmailScheduledMessages(final List<CreateEmailMessageScheduleDto> createEmailMessageScheduleDtoList) {
    try {
      var insertedEntities = emailMessageScheduleRepository.saveAll(createEmailMessageScheduleDtoList.stream()
          .map(EmailScheduleService::toEmailMessageScheduleEntity)
          .toList());

      return insertedEntities.stream()
          .map(EmailScheduleService::toEmailMessageScheduleDetailDto)
          .toList();
    } catch (PersistenceException e) {
      log.debug("Email scheduled messages creation failed; entries: {}", createEmailMessageScheduleDtoList, e);
      throw EmailException.of(
          "Failed to create email scheduled messages; " + createEmailMessageScheduleDtoList,
          ErrorType.EMAIL_RECORD_ENTRY_SCHEDULES_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public int updateEmailScheduledMessageStatus(
      final UUID entryId,
      final EmailScheduledStatusType beforeStatus,
      final EmailScheduledStatusType afterStatus
  ) {
    return emailMessageScheduleRepository.updateStatusByEntryId(entryId, beforeStatus, afterStatus);
  }

  @Transactional
  public int updateEmailScheduledMessageStatus(
      final UUID entryId,
      final List<EmailScheduledStatusType> beforeStatus,
      final EmailScheduledStatusType afterStatus
  ) {
    return emailMessageScheduleRepository.updateStatusByEntryId(entryId, beforeStatus, afterStatus);
  }
}
