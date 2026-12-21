package com.hmg.notification.base.domain.whatsapp.schedule;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppScheduledStatusType;
import com.hmg.notification.base.common.dto.whatsapp.model.schedule.WhatsAppMessageSchedule;
import com.hmg.notification.base.common.dto.whatsapp.model.schedule.WhatsAppMessageScheduleResult;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.WhatsAppException;
import com.hmg.notification.base.domain.whatsapp.schedule.model.dto.WhatsAppMessageScheduleDetailDto;
import jakarta.persistence.PersistenceException;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class WhatsAppScheduleService {

  private final WhatsAppMessageScheduleRepository repository;

  public WhatsAppScheduleService(final WhatsAppMessageScheduleRepository repository) {
    this.repository = repository;
  }

  public static WhatsAppMessageScheduleResult toWhatsAppMessageScheduleDto(final WhatsAppMessageScheduleEntity entity) {
    return WhatsAppMessageScheduleDetailDto.builder()
        .entryId(entity.getEntryId())
        .productId(entity.getProductId())
        .applicationId(entity.getApplicationId())
        .templateId(entity.getTemplateId())
        .scheduledAt(entity.getScheduledAt())
        .status(entity.getStatus())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .build();
  }

  public static WhatsAppMessageScheduleEntity toWhatsAppMessageScheduleEntity(final WhatsAppMessageSchedule createDto) {
    return WhatsAppMessageScheduleEntity.builder()
        .entryId(createDto.entryId())
        .productId(createDto.productId())
        .applicationId(createDto.applicationId())
        .templateId(createDto.templateId())
        .scheduledAt(createDto.scheduledAt())
        .status(WhatsAppScheduledStatusType.REQUEST_SCHEDULED)
        .build();
  }

  @Transactional(readOnly = true)
  public WhatsAppMessageScheduleResult getWhatsAppScheduleMessage(
      final UUID productId,
      final UUID applicationId,
      final UUID entryId) {
    try {
      return toWhatsAppMessageScheduleDto(repository.findByProductIdAndApplicationIdAndEntryId(
          productId,
          applicationId,
          entryId));
    } catch (final PersistenceException e) {
      log.debug(
          "WhatsApp scheduled message load failed; entryId: {}",
          entryId,
          e);
      throw WhatsAppException.of(
          ErrorType.WHATSAPP_RECORD_ENTRY_SCHEDULES_LOAD_ERROR,
          e);
    }
  }

  @Transactional
  public void createWhatsAppScheduleMessage(final WhatsAppMessageSchedule createDto) {
    try {
      repository.save(toWhatsAppMessageScheduleEntity(createDto));
    } catch (final PersistenceException e) {
      log.debug(
          "WhatsApp scheduled messages creation failed; entries; {}",
          createDto,
          e);
      throw WhatsAppException.of(
          ErrorType.WHATSAPP_RECORD_ENTRY_SCHEDULES_CREATING_ERROR,
          e);
    }
  }

  @Transactional
  public int updateWhatsAppScheduleMessageStatus(
      final UUID entryId,
      final WhatsAppScheduledStatusType beforeStatus,
      final WhatsAppScheduledStatusType afterStatus) {
    return repository.updateStatusByEntryId(
        entryId,
        beforeStatus,
        afterStatus);
  }
}
